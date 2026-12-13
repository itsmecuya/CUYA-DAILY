package com.example.identity

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.MutableContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.integrations.ConfigFieldStatus
import com.example.integrations.OwnerIntegrationConfig
import com.example.knowledge.sha256Hex
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.CancellationException
import java.security.SecureRandom

const val GOOGLE_OAUTH_VAULT_PROVIDER_ID = "google_identity_siwg"
const val DRIVE_APPDATA_VAULT_PROVIDER_ID = "google_drive_appdata"
private const val PLAY_SERVICES_PACKAGE = "com.google.android.gms"

data class GoogleIdTokenSummary(
    val idToken: String,
    val subjectId: String,
    val displayName: String,
    val email: String? = null,
    val expiresAtEpochMs: Long? = null,
)

sealed interface IdentitySignInOutcome {
    data class Authenticated(val session: AccountSessionState) : IdentitySignInOutcome
    data class OwnerConfigurationRequired(val message: String) : IdentitySignInOutcome
    data class ConsentRequired(val message: String) : IdentitySignInOutcome
    data class UnsupportedOnDevice(val reason: String) : IdentitySignInOutcome
    data object CancelledByUser : IdentitySignInOutcome
    data class Failed(val reason: String) : IdentitySignInOutcome
}

interface GoogleCredentialGateway {
    suspend fun signInWithGoogle(
        activityContext: Context?,
        webClientId: String,
        useSignInButtonFlow: Boolean,
    ): Result<GoogleIdTokenSummary>

    suspend fun clearCredentialState(): Result<Unit>
}

internal tailrec fun Context.unwrapActivityContext(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext?.unwrapActivityContext()
    else -> null
}

/**
 * Checks whether Google Play Services is installed and enabled without invoking any network or paid APIs.
 */
@Suppress("DEPRECATION")
fun detectGooglePlayServicesSupport(context: Context): Boolean = runCatching {
    val pm = context.applicationContext.packageManager
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageInfo(PLAY_SERVICES_PACKAGE, PackageManager.PackageInfoFlags.of(0))
    } else {
        pm.getPackageInfo(PLAY_SERVICES_PACKAGE, 0)
    }
    info.applicationInfo?.enabled != false
}.getOrDefault(false)

class AndroidCredentialManagerGateway(
    private val appContext: Context,
    private val jwkProvider: GoogleJwkProvider = HttpsGoogleJwkProvider(),
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) : GoogleCredentialGateway {
    private val credentialManager by lazy { CredentialManager.create(appContext) }

    override suspend fun signInWithGoogle(
        activityContext: Context?,
        webClientId: String,
        useSignInButtonFlow: Boolean,
    ): Result<GoogleIdTokenSummary> = runCatching {
        val rawUiContext = activityContext
            ?: throw IllegalStateException("Foreground Activity context required for Credential Manager.")
        val resolvedActivity = rawUiContext.unwrapActivityContext()
            ?: throw IllegalStateException("Active Activity window required for Credential Manager sign-in.")
        require(webClientId.isNotBlank()) { "Google OAuth Web Client ID is not configured." }
        val mutableContext = MutableContextWrapper(resolvedActivity)
        val nonce = generateSecureRandomNonce()

        val option = if (useSignInButtonFlow) {
            GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
                .setNonce(nonce)
                .build()
        } else {
            GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .setNonce(nonce)
                .build()
        }

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        val response = credentialManager.getCredential(
            request = request,
            context = mutableContext,
        )
        val cred = response.credential
        if (cred !is CustomCredential || cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            throw GoogleIdTokenVerificationException("Unexpected credential type returned.")
        }
        val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
        val claims = verifyGoogleIdToken(
            idToken = googleCred.idToken,
            expectedNonce = nonce,
            expectedWebClientId = webClientId,
            jwkProvider = jwkProvider,
            nowEpochMs = clockEpochMs(),
        ).getOrThrow()
        val subject = claims.subject.ifBlank { googleCred.id }
        val display = googleCred.displayName?.takeIf { it.isNotBlank() }
            ?: claims.name.ifBlank { googleCred.id }
        val verifiedEmail = claims.email?.takeIf { it.isNotBlank() && claims.emailVerified != false }
            ?: googleCred.id.takeIf { '@' in it && claims.emailVerified != false }
        GoogleIdTokenSummary(
            idToken = googleCred.idToken,
            subjectId = subject,
            displayName = display,
            email = verifiedEmail,
            expiresAtEpochMs = claims.expiresAtEpochMs,
        )
    }

    override suspend fun clearCredentialState(): Result<Unit> = runCatching {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    private fun generateSecureRandomNonce(byteLength: Int = 32): String {
        val randomBytes = ByteArray(byteLength)
        SecureRandom().nextBytes(randomBytes)
        return encodeBase64UrlNoPad(randomBytes)
    }
}

/**
 * Coordinates user-controlled Google Identity sign-in, session refresh/expiry check,
 * account-switch protection, and disconnect/revocation via [SecureTokenVault].
 *
 * Guarantees:
 * - Default mode is [AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT] (Rp0 offline).
 * - Never collects user passwords and never unlocks Gemini Developer API access.
 * - Fails honestly with [IdentitySignInOutcome.OwnerConfigurationRequired] if
 *   OAuth Web Client ID is empty in the build.
 */
class GoogleIdentityCoordinator(
    private val webClientId: String,
    private val tokenVault: SecureTokenVault,
    private val gateway: GoogleCredentialGateway,
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) {
    private val trimmedClientId = webClientId.trim()
    private val clientIdValidation = OwnerIntegrationConfig.validateGoogleWebClientId(trimmedClientId)
    val isConfiguredInBuild: Boolean = clientIdValidation.status == ConfigFieldStatus.VALID
    val isInvalidConfigInBuild: Boolean = clientIdValidation.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER

    fun configurationStatus(): IdentityConfigurationStatus = when (clientIdValidation.status) {
        ConfigFieldStatus.VALID -> IdentityConfigurationStatus(
            isConfigured = true,
            webClientIdPreview = clientIdValidation.sanitizedPreview,
            statusReason = clientIdValidation.reason,
        )
        ConfigFieldStatus.INVALID_OR_PLACEHOLDER -> IdentityConfigurationStatus(
            isConfigured = false,
            webClientIdPreview = clientIdValidation.sanitizedPreview,
            statusReason = clientIdValidation.reason,
        )
        ConfigFieldStatus.UNCONFIGURED -> IdentityConfigurationStatus(
            isConfigured = false,
            webClientIdPreview = "",
            statusReason = "OWNER_ACTION_REQUIRED: Set CUYA_GOOGLE_WEB_CLIENT_ID when building with owner Google Cloud OAuth project.",
        )
    }

    fun boundarySpec(activeScopes: Set<String> = emptySet()): GoogleOAuthBoundarySpec =
        GoogleOAuthBoundarySpec(
            isOAuthClientConfiguredInBuild = isConfiguredInBuild,
            grantedScopes = activeScopes,
            grantsGeminiDeveloperApiAccess = false,
            grantsConsumerAiSubscriptionAccess = false,
            requestsPasswordCredential = false,
        )

    suspend fun inspectCurrentSession(
        savedMode: AccountIdentityMode,
        savedDisplayAlias: String,
        consentLedger: ConsentLedger,
    ): AccountSessionState {
        val config = configurationStatus()
        val now = clockEpochMs()
        val hasIdentityConsent = consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
        val meta = tokenVault.getMetadata(GOOGLE_OAUTH_VAULT_PROVIDER_ID)

        if (!isConfiguredInBuild) {
            return AccountSessionState(
                mode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
                authStatus = ProviderAuthStatus.OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD,
                displayAlias = savedDisplayAlias,
                configurationStatus = config,
                lastAuthMessage = if (isInvalidConfigInBuild) {
                    clientIdValidation.reason
                } else {
                    "Owner OAuth client not provisioned; running in private local-only mode."
                },
            )
        }

        if (savedMode == AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT || !hasIdentityConsent) {
            return AccountSessionState(
                mode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
                authStatus = ProviderAuthStatus.DISCONNECTED,
                displayAlias = savedDisplayAlias,
                configurationStatus = config,
                lastAuthMessage = if (!hasIdentityConsent) {
                    "Google Identity consent is off (Local-Only mode active)."
                } else {
                    "Local-Only mode active."
                },
            )
        }

        if (meta == null) {
            return AccountSessionState(
                mode = savedMode,
                authStatus = ProviderAuthStatus.DISCONNECTED,
                displayAlias = savedDisplayAlias,
                configurationStatus = config,
                lastAuthMessage = "No active Google credential stored in Keystore vault.",
            )
        }

        val storedToken = if (meta.isUsableAt(now)) {
            tokenVault.readSecretToken(GOOGLE_OAUTH_VAULT_PROVIDER_ID, now)
        } else {
            null
        }
        val tokenUsable = storedToken != null && validateGoogleIdTokenClaims(
            idToken = storedToken,
            expectedNonce = null,
            expectedWebClientId = trimmedClientId,
            nowEpochMs = now,
        ).isSuccess
        val restoredSubjectHash = meta.subjectIdHash?.takeIf { it.isNotBlank() }
            ?: sha256Hex("${meta.providerId}:${savedDisplayAlias}".toByteArray(Charsets.UTF_8)).take(16)

        return if (tokenUsable) {
            AccountSessionState(
                mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
                authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
                subjectIdHash = restoredSubjectHash,
                displayAlias = savedDisplayAlias.ifBlank { "Google Account" },
                issuedAtEpochMs = meta.issuedAtEpochMs,
                expiresAtEpochMs = meta.expiresAtEpochMs,
                grantedScopes = meta.scopes.toSet(),
                configurationStatus = config,
                lastAuthMessage = "Connected via Jetpack Credential Manager (profile identity only).",
            )
        } else {
            AccountSessionState(
                mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
                authStatus = ProviderAuthStatus.REVOKED_OR_EXPIRED,
                subjectIdHash = meta.subjectIdHash,
                displayAlias = savedDisplayAlias,
                issuedAtEpochMs = meta.issuedAtEpochMs,
                expiresAtEpochMs = meta.expiresAtEpochMs,
                grantedScopes = meta.scopes.toSet(),
                configurationStatus = config,
                lastAuthMessage = "Credential expired or revoked; sign in again to refresh.",
            )
        }
    }

    suspend fun signIn(
        activityContext: Context?,
        consentLedger: ConsentLedger,
        useSignInButtonFlow: Boolean = true,
    ): IdentitySignInOutcome {
        if (!isConfiguredInBuild) {
            return IdentitySignInOutcome.OwnerConfigurationRequired(
                "OWNER_ACTION_REQUIRED: Google OAuth Web Client ID is not configured in this build.",
            )
        }
        val migration = AccountPrivacyCoordinator.buildMigrationPlan(
            fromMode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
            toMode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
            consentLedger = consentLedger,
        )
        if (migration.status == AccountMigrationStatus.BLOCKED_MISSING_CONSENT) {
            return IdentitySignInOutcome.ConsentRequired(
                "Grant GOOGLE_IDENTITY_PROFILE consent before signing in with Google.",
            )
        }

        val result = gateway.signInWithGoogle(
            activityContext = activityContext,
            webClientId = trimmedClientId,
            useSignInButtonFlow = useSignInButtonFlow,
        )
        return result.fold(
            onSuccess = { summary ->
                val now = clockEpochMs()
                val claimsCheck = validateGoogleIdTokenClaims(
                    idToken = summary.idToken,
                    expectedNonce = null,
                    expectedWebClientId = trimmedClientId,
                    nowEpochMs = now,
                )
                if (claimsCheck.isFailure) {
                    return IdentitySignInOutcome.Failed(
                        claimsCheck.exceptionOrNull()?.message ?: "Google ID token claims verification failed.",
                    )
                }
                val parsedClaims = claimsCheck.getOrThrow()
                val effectiveExpiresAt = summary.expiresAtEpochMs ?: parsedClaims.expiresAtEpochMs ?: (now + 3_600_000L)
                val subjectHash = sha256Hex(summary.subjectId.toByteArray(Charsets.UTF_8)).take(24)
                val previousSubjectHash = tokenVault.getMetadata(GOOGLE_OAUTH_VAULT_PROVIDER_ID)?.subjectIdHash
                if (!previousSubjectHash.isNullOrBlank() && previousSubjectHash != subjectHash) {
                    tokenVault.revoke(GOOGLE_OAUTH_VAULT_PROVIDER_ID, now)
                    tokenVault.revoke(DRIVE_APPDATA_VAULT_PROVIDER_ID, now)
                }
                val maskedEmail = summary.email?.let(::maskEmailForUi)
                val scopes = listOf("openid", "profile") + if (summary.email != null) listOf("email") else emptyList()
                val saveRes = tokenVault.saveToken(
                    providerId = GOOGLE_OAUTH_VAULT_PROVIDER_ID,
                    secretToken = summary.idToken,
                    metadata = StoredTokenMetadata(
                        providerId = GOOGLE_OAUTH_VAULT_PROVIDER_ID,
                        authMethodLabel = "CredentialManager_SIWG",
                        scopes = scopes,
                        issuedAtEpochMs = now,
                        expiresAtEpochMs = effectiveExpiresAt,
                        subjectIdHash = subjectHash,
                    ),
                )
                if (saveRes.isFailure) {
                    return IdentitySignInOutcome.Failed(
                        saveRes.exceptionOrNull()?.message ?: "Failed to seal credential in Keystore vault.",
                    )
                }
                val switchedMessage = if (!previousSubjectHash.isNullOrBlank() && previousSubjectHash != subjectHash) {
                    "Switched Google account safely (local learning progress stays isolated and intact)."
                } else {
                    "Signed in via Google Identity (local progress preserved; Gemini API stays separate)."
                }
                IdentitySignInOutcome.Authenticated(
                    AccountSessionState(
                        mode = AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED,
                        authStatus = ProviderAuthStatus.CONNECTED_USER_AUTHORIZED,
                        subjectIdHash = subjectHash,
                        displayAlias = summary.displayName.trim().take(48),
                        emailHint = maskedEmail,
                        issuedAtEpochMs = now,
                        expiresAtEpochMs = effectiveExpiresAt,
                        grantedScopes = scopes.toSet(),
                        configurationStatus = configurationStatus(),
                        lastAuthMessage = switchedMessage,
                    ),
                )
            },
            onFailure = { err ->
                if (err is CancellationException) throw err
                when (err) {
                    is GetCredentialCancellationException -> IdentitySignInOutcome.CancelledByUser
                    is GetCredentialInterruptedException -> IdentitySignInOutcome.Failed(
                        "Google sign-in dialog was interrupted; tap again when ready.",
                    )
                    is NoCredentialException -> IdentitySignInOutcome.Failed(
                        "No eligible Google credential found on device.",
                    )
                    is GetCredentialUnsupportedException -> IdentitySignInOutcome.UnsupportedOnDevice(
                        "Credential Manager is unsupported on this device or Play Services build.",
                    )
                    is GetCredentialProviderConfigurationException -> IdentitySignInOutcome.Failed(
                        "Credential provider configuration unavailable; check Google Play Services.",
                    )
                    is GoogleIdTokenParsingException -> IdentitySignInOutcome.Failed(
                        "Invalid Google ID token payload received.",
                    )
                    is GoogleIdTokenVerificationException -> IdentitySignInOutcome.Failed(
                        err.message ?: "Google ID token verification failed.",
                    )
                    is GetCredentialException -> IdentitySignInOutcome.Failed(
                        err.errorMessage?.toString() ?: err.message ?: "Credential Manager sign-in failed.",
                    )
                    else -> IdentitySignInOutcome.Failed(
                        err.message ?: "Google sign-in could not be completed.",
                    )
                }
            },
        )
    }

    suspend fun disconnectAndDowngrade(): AccountSessionState {
        val now = clockEpochMs()
        runCatching { gateway.clearCredentialState() }
        tokenVault.revoke(GOOGLE_OAUTH_VAULT_PROVIDER_ID, now)
        tokenVault.revoke(DRIVE_APPDATA_VAULT_PROVIDER_ID, now)
        return AccountSessionState(
            mode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
            authStatus = if (isConfiguredInBuild) {
                ProviderAuthStatus.DISCONNECTED
            } else {
                ProviderAuthStatus.OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD
            },
            configurationStatus = configurationStatus(),
            lastAuthMessage = "Disconnected Google Identity and revoked Keystore tokens; local learning records remain intact.",
        )
    }

    internal fun maskEmailForUi(email: String): String {
        val clean = email.trim()
        val atIdx = clean.indexOf('@')
        if (atIdx <= 1) return clean.take(2) + "***"
        val local = clean.substring(0, atIdx)
        val domain = clean.substring(atIdx)
        val prefix = local.take(2)
        return "$prefix***$domain"
    }
}
