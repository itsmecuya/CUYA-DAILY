package com.example.identity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.example.integrations.ConfigFieldStatus
import com.example.integrations.OwnerIntegrationConfig
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

const val DRIVE_APPDATA_OAUTH_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
private const val DRIVE_ACCESS_TOKEN_SAFE_TTL_MS = 50L * 60_000L

fun validateDriveRequestedScopes(scopes: Collection<String>): Boolean =
    scopes.isNotEmpty() && scopes.all { it == DRIVE_APPDATA_OAUTH_SCOPE }

sealed interface DriveAuthorizationGatewayResult {
    data class Authorized(
        val accessToken: String,
        val grantedScopes: Set<String>,
    ) : DriveAuthorizationGatewayResult

    data class ResolutionRequired(val intentSender: IntentSender) : DriveAuthorizationGatewayResult
    data object Cancelled : DriveAuthorizationGatewayResult
    data class UnsupportedOnDevice(val reason: String) : DriveAuthorizationGatewayResult
    data class NetworkUnavailable(val reason: String) : DriveAuthorizationGatewayResult
    data class Failed(val reason: String) : DriveAuthorizationGatewayResult
}

interface GoogleDriveAuthorizationGateway {
    suspend fun requestAuthorization(
        activityContext: Context?,
        requestedScopes: List<String>,
    ): DriveAuthorizationGatewayResult

    fun parseResolutionResult(
        activityContext: Context?,
        resultCode: Int,
        data: Intent?,
    ): DriveAuthorizationGatewayResult
}

/**
 * Official Google Identity Services [AuthorizationClient] integration for Android.
 * Strictly requests ONLY `https://www.googleapis.com/auth/drive.appdata` (never full Drive scopes)
 * and never requests offline server auth codes because CUYA DAILY runs zero backend servers (Rp0).
 */
class AndroidDriveAuthorizationGateway(
    private val appContext: Context,
    private val playServicesChecker: (Context) -> Boolean = ::detectGooglePlayServicesSupport,
) : GoogleDriveAuthorizationGateway {

    override suspend fun requestAuthorization(
        activityContext: Context?,
        requestedScopes: List<String>,
    ): DriveAuthorizationGatewayResult {
        if (!validateDriveRequestedScopes(requestedScopes)) {
            return DriveAuthorizationGatewayResult.Failed(
                "Security boundary rejected non-appDataFolder Drive scopes.",
            )
        }
        if (!playServicesChecker(appContext)) {
            return DriveAuthorizationGatewayResult.UnsupportedOnDevice(
                "Google Play Services is unavailable on this device for Drive authorization.",
            )
        }
        val activity = activityContext?.unwrapActivityContext()
            ?: return DriveAuthorizationGatewayResult.Failed(
                "Active Activity window required for Google Drive authorization.",
            )

        val request = AuthorizationRequest.builder()
            .setRequestedScopes(requestedScopes.map(::Scope))
            .build()

        return suspendCancellableCoroutine { cont ->
            Identity.getAuthorizationClient(activity)
                .authorize(request)
                .addOnSuccessListener { result ->
                    if (!cont.isActive) return@addOnSuccessListener
                    if (result.hasResolution()) {
                        val pendingIntent = result.pendingIntent
                        if (pendingIntent != null) {
                            cont.resume(DriveAuthorizationGatewayResult.ResolutionRequired(pendingIntent.intentSender))
                        } else {
                            cont.resume(
                                DriveAuthorizationGatewayResult.Failed(
                                    "Google Drive authorization requires confirmation but provided no resolution intent.",
                                ),
                            )
                        }
                    } else {
                        val token = result.accessToken?.trim().orEmpty()
                        val granted = result.grantedScopes.toSet()
                        when {
                            token.isEmpty() -> cont.resume(
                                DriveAuthorizationGatewayResult.Failed(
                                    "Google Drive authorization completed without returning an access token.",
                                ),
                            )
                            granted.isNotEmpty() && DRIVE_APPDATA_OAUTH_SCOPE !in granted -> cont.resume(
                                DriveAuthorizationGatewayResult.Failed(
                                    "Google Drive access was granted without the required drive.appdata scope.",
                                ),
                            )
                            else -> cont.resume(
                                DriveAuthorizationGatewayResult.Authorized(
                                    accessToken = token,
                                    grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
                                ),
                            )
                        }
                    }
                }
                .addOnFailureListener { err ->
                    if (!cont.isActive) return@addOnFailureListener
                    cont.resume(mapPlayServicesAuthException(err))
                }
                .addOnCanceledListener {
                    if (cont.isActive) {
                        cont.resume(DriveAuthorizationGatewayResult.Cancelled)
                    }
                }
        }
    }

    override fun parseResolutionResult(
        activityContext: Context?,
        resultCode: Int,
        data: Intent?,
    ): DriveAuthorizationGatewayResult {
        if (resultCode == Activity.RESULT_CANCELED) {
            return DriveAuthorizationGatewayResult.Cancelled
        }
        val contextForClient = activityContext?.unwrapActivityContext() ?: appContext
        if (data == null) {
            return DriveAuthorizationGatewayResult.Failed(
                "Google Drive consent flow returned without authorization data.",
            )
        }
        return try {
            val result = Identity.getAuthorizationClient(contextForClient)
                .getAuthorizationResultFromIntent(data)
            val token = result.accessToken?.trim().orEmpty()
            val granted = result.grantedScopes.toSet()
            when {
                token.isEmpty() -> DriveAuthorizationGatewayResult.Failed(
                    "Google Drive authorization succeeded without an access token.",
                )
                granted.isNotEmpty() && DRIVE_APPDATA_OAUTH_SCOPE !in granted -> DriveAuthorizationGatewayResult.Failed(
                    "Google Drive consent did not include drive.appdata permission.",
                )
                else -> DriveAuthorizationGatewayResult.Authorized(
                    accessToken = token,
                    grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
                )
            }
        } catch (apiEx: ApiException) {
            mapPlayServicesAuthException(apiEx)
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            DriveAuthorizationGatewayResult.Failed(
                t.message ?: "Unable to parse Google Drive authorization response.",
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun mapPlayServicesAuthException(err: Exception): DriveAuthorizationGatewayResult {
        if (err is ApiException) {
            return when (err.statusCode) {
                CommonStatusCodes.CANCELED -> DriveAuthorizationGatewayResult.Cancelled
                CommonStatusCodes.NETWORK_ERROR -> DriveAuthorizationGatewayResult.NetworkUnavailable(
                    "Network error while contacting Google Play Services authorization.",
                )
                CommonStatusCodes.SERVICE_VERSION_UPDATE_REQUIRED,
                CommonStatusCodes.SERVICE_DISABLED,
                CommonStatusCodes.API_NOT_CONNECTED,
                -> DriveAuthorizationGatewayResult.UnsupportedOnDevice(
                    "Google Play Services authorization is unavailable or outdated (code ${err.statusCode}).",
                )
                CommonStatusCodes.DEVELOPER_ERROR -> DriveAuthorizationGatewayResult.Failed(
                    "Google Cloud OAuth configuration mismatch (DEVELOPER_ERROR). Verify package ID and SHA-1/SHA-256 fingerprints.",
                )
                else -> DriveAuthorizationGatewayResult.Failed(
                    "Google Drive authorization failed cleanly (Play Services status ${err.statusCode}).",
                )
            }
        }
        return DriveAuthorizationGatewayResult.Failed(
            err.message ?: "Google Drive authorization failed.",
        )
    }
}

enum class DriveTokenHealth {
    NOT_AUTHORIZED,
    AUTHORIZED_ACTIVE,
    EXPIRED_NEEDS_REFRESH,
    REVOKED,
    ACCOUNT_MISMATCH,
}

sealed interface DriveAuthorizationOutcome {
    data class Authorized(
        val subjectIdHash: String,
        val expiresAtEpochMs: Long,
        val grantedScopes: Set<String>,
    ) : DriveAuthorizationOutcome

    data class ResolutionRequired(
        val intentSender: IntentSender,
        val pendingSubjectIdHash: String,
    ) : DriveAuthorizationOutcome

    data object DuplicateRequestIgnored : DriveAuthorizationOutcome
    data class ConfigurationRequired(val reason: String, val isInvalidConfig: Boolean = false) : DriveAuthorizationOutcome
    data class SignInRequired(val reason: String) : DriveAuthorizationOutcome
    data class ConsentRequired(val reason: String) : DriveAuthorizationOutcome
    data class Offline(val reason: String) : DriveAuthorizationOutcome
    data class UnsupportedOnDevice(val reason: String) : DriveAuthorizationOutcome
    data object CancelledByUser : DriveAuthorizationOutcome
    data class Failed(val reason: String, val isRevokedOrAuthError: Boolean = false) : DriveAuthorizationOutcome
}

class GoogleDriveAuthorizationCoordinator(
    private val webClientId: String,
    private val tokenVault: SecureTokenVault,
    private val gateway: GoogleDriveAuthorizationGateway,
    private val isPlayServicesSupported: () -> Boolean = { true },
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) {
    private val inFlight = AtomicBoolean(false)
    private val clientIdValidation = OwnerIntegrationConfig.validateGoogleWebClientId(webClientId.trim())
    val isOAuthConfiguredInBuild: Boolean = clientIdValidation.status == ConfigFieldStatus.VALID
    val isInvalidOAuthConfigInBuild: Boolean = clientIdValidation.status == ConfigFieldStatus.INVALID_OR_PLACEHOLDER

    fun isAuthorizationInFlight(): Boolean = inFlight.get()

    fun releaseInFlightGuard() {
        inFlight.set(false)
    }

    suspend fun inspectTokenHealth(session: AccountSessionState): DriveTokenHealth {
        val meta = tokenVault.getMetadata(DRIVE_APPDATA_VAULT_PROVIDER_ID)
            ?: return DriveTokenHealth.NOT_AUTHORIZED
        if (meta.revoked) return DriveTokenHealth.REVOKED
        val activeSubject = session.subjectIdHash
        if (!activeSubject.isNullOrBlank() && !meta.subjectIdHash.isNullOrBlank() && meta.subjectIdHash != activeSubject) {
            return DriveTokenHealth.ACCOUNT_MISMATCH
        }
        val now = clockEpochMs()
        if (!meta.isUsableAt(now)) return DriveTokenHealth.EXPIRED_NEEDS_REFRESH
        val tokenPresent = tokenVault.readSecretToken(DRIVE_APPDATA_VAULT_PROVIDER_ID, now) != null
        return if (tokenPresent) DriveTokenHealth.AUTHORIZED_ACTIVE else DriveTokenHealth.EXPIRED_NEEDS_REFRESH
    }

    suspend fun readUsableAccessToken(session: AccountSessionState): String? {
        if (session.mode != AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED || session.subjectIdHash.isNullOrBlank()) {
            return null
        }
        val meta = tokenVault.getMetadata(DRIVE_APPDATA_VAULT_PROVIDER_ID) ?: return null
        if (meta.revoked || meta.subjectIdHash != session.subjectIdHash) return null
        if (!validateDriveRequestedScopes(meta.scopes)) return null
        return tokenVault.readSecretToken(DRIVE_APPDATA_VAULT_PROVIDER_ID, clockEpochMs())
    }

    suspend fun beginAuthorization(
        activityContext: Context?,
        session: AccountSessionState,
        consentLedger: ConsentLedger,
        isOnline: Boolean,
        allowConsentGrantOnSuccess: Boolean = false,
    ): DriveAuthorizationOutcome {
        if (!inFlight.compareAndSet(false, true)) {
            return DriveAuthorizationOutcome.DuplicateRequestIgnored
        }
        var handoffToResolution = false
        try {
            if (!isOAuthConfiguredInBuild) {
                return DriveAuthorizationOutcome.ConfigurationRequired(
                    reason = clientIdValidation.reason,
                    isInvalidConfig = isInvalidOAuthConfigInBuild,
                )
            }
            if (!isPlayServicesSupported()) {
                return DriveAuthorizationOutcome.UnsupportedOnDevice(
                    "Google Play Services is unsupported or disabled on this device.",
                )
            }
            if (session.mode != AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED || session.subjectIdHash.isNullOrBlank()) {
                return DriveAuthorizationOutcome.SignInRequired(
                    "Sign in with Google Identity before authorizing Google Drive backup.",
                )
            }
            if (!allowConsentGrantOnSuccess && !consentLedger.hasActiveConsent(ConsentScope.GOOGLE_DRIVE_APPDATA)) {
                return DriveAuthorizationOutcome.ConsentRequired(
                    "Grant Google Drive appDataFolder backup consent before authorizing Drive access.",
                )
            }
            if (!isOnline) {
                return DriveAuthorizationOutcome.Offline(
                    "Device is offline. Google Drive authorization requires internet access; local backups stay active.",
                )
            }

            return when (
                val res = gateway.requestAuthorization(
                    activityContext = activityContext,
                    requestedScopes = listOf(DRIVE_APPDATA_OAUTH_SCOPE),
                )
            ) {
                is DriveAuthorizationGatewayResult.ResolutionRequired -> {
                    handoffToResolution = true
                    DriveAuthorizationOutcome.ResolutionRequired(
                        intentSender = res.intentSender,
                        pendingSubjectIdHash = session.subjectIdHash,
                    )
                }
                is DriveAuthorizationGatewayResult.Authorized -> {
                    sealAuthorizedToken(
                        subjectIdHash = session.subjectIdHash,
                        accessToken = res.accessToken,
                        grantedScopes = res.grantedScopes,
                    )
                }
                DriveAuthorizationGatewayResult.Cancelled -> DriveAuthorizationOutcome.CancelledByUser
                is DriveAuthorizationGatewayResult.UnsupportedOnDevice -> DriveAuthorizationOutcome.UnsupportedOnDevice(res.reason)
                is DriveAuthorizationGatewayResult.NetworkUnavailable -> DriveAuthorizationOutcome.Offline(res.reason)
                is DriveAuthorizationGatewayResult.Failed -> DriveAuthorizationOutcome.Failed(res.reason)
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } finally {
            if (!handoffToResolution) {
                inFlight.set(false)
            }
        }
    }

    suspend fun completeResolution(
        activityContext: Context?,
        session: AccountSessionState,
        resultCode: Int,
        data: Intent?,
    ): DriveAuthorizationOutcome {
        try {
            if (session.mode != AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED || session.subjectIdHash.isNullOrBlank()) {
                return DriveAuthorizationOutcome.SignInRequired(
                    "Google account session is no longer active.",
                )
            }
            return when (val parsed = gateway.parseResolutionResult(activityContext, resultCode, data)) {
                is DriveAuthorizationGatewayResult.Authorized -> {
                    sealAuthorizedToken(
                        subjectIdHash = session.subjectIdHash,
                        accessToken = parsed.accessToken,
                        grantedScopes = parsed.grantedScopes,
                    )
                }
                is DriveAuthorizationGatewayResult.ResolutionRequired -> DriveAuthorizationOutcome.Failed(
                    "Unexpected nested Drive authorization resolution.",
                )
                DriveAuthorizationGatewayResult.Cancelled -> DriveAuthorizationOutcome.CancelledByUser
                is DriveAuthorizationGatewayResult.UnsupportedOnDevice -> DriveAuthorizationOutcome.UnsupportedOnDevice(parsed.reason)
                is DriveAuthorizationGatewayResult.NetworkUnavailable -> DriveAuthorizationOutcome.Offline(parsed.reason)
                is DriveAuthorizationGatewayResult.Failed -> DriveAuthorizationOutcome.Failed(parsed.reason)
            }
        } finally {
            inFlight.set(false)
        }
    }

    suspend fun revokeDriveAuthorizationOnly() {
        inFlight.set(false)
        tokenVault.revoke(DRIVE_APPDATA_VAULT_PROVIDER_ID, clockEpochMs())
    }

    private suspend fun sealAuthorizedToken(
        subjectIdHash: String,
        accessToken: String,
        grantedScopes: Set<String>,
    ): DriveAuthorizationOutcome {
        if (!validateDriveRequestedScopes(grantedScopes) || accessToken.isBlank()) {
            return DriveAuthorizationOutcome.Failed(
                "Drive authorization response failed scope or token validation.",
            )
        }
        val now = clockEpochMs()
        val expiresAt = now + DRIVE_ACCESS_TOKEN_SAFE_TTL_MS
        val saveRes = tokenVault.saveToken(
            providerId = DRIVE_APPDATA_VAULT_PROVIDER_ID,
            secretToken = accessToken,
            metadata = StoredTokenMetadata(
                providerId = DRIVE_APPDATA_VAULT_PROVIDER_ID,
                authMethodLabel = "AuthorizationClient_DriveAppData",
                scopes = listOf(DRIVE_APPDATA_OAUTH_SCOPE),
                issuedAtEpochMs = now,
                expiresAtEpochMs = expiresAt,
                subjectIdHash = subjectIdHash,
            ),
        )
        return saveRes.fold(
            onSuccess = {
                DriveAuthorizationOutcome.Authorized(
                    subjectIdHash = subjectIdHash,
                    expiresAtEpochMs = expiresAt,
                    grantedScopes = setOf(DRIVE_APPDATA_OAUTH_SCOPE),
                )
            },
            onFailure = { err ->
                DriveAuthorizationOutcome.Failed(
                    err.message ?: "Failed to seal Google Drive token in Keystore vault.",
                )
            },
        )
    }
}
