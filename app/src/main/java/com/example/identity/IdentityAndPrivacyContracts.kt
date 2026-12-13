package com.example.identity

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractSchemaRegistry
import com.example.core.contracts.ContractValidationResult
import com.example.core.contracts.PersistenceClass
import com.example.core.contracts.VersionedContract
import kotlinx.serialization.Serializable

const val CUYA_KEYSTORE_ALIAS = "cuya_daily_oauth_vault_v1"

@Serializable
enum class AccountIdentityMode {
    LOCAL_ONLY_NO_ACCOUNT,
    GOOGLE_OAUTH_USER_CONTROLLED,
}

@Serializable
enum class ProviderAuthStatus {
    DISCONNECTED,
    OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD,
    SEPARATE_PROVIDER_AUTH_REQUIRED,
    CONNECTED_USER_AUTHORIZED,
    REVOKED_OR_EXPIRED,
    UNSUPPORTED_ON_DEVICE,
}

@Serializable
enum class ConsentScope {
    LOCAL_LEARNING_STORAGE,
    OPEN_KNOWLEDGE_NETWORK,
    GOOGLE_IDENTITY_PROFILE,
    GOOGLE_DRIVE_APPDATA,
    EXTERNAL_AI_PROVIDER,
    REMOTE_CONTENT_UPDATES,
    MULTI_DEVICE_SYNC,
    PERSONAL_NOTES_IN_AI_CONTEXT,
}

@Serializable
data class ConsentRecord(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val scope: ConsentScope,
    val granted: Boolean,
    val purposeSummary: String,
    val updatedAtEpochMs: Long,
    val policyVersion: Int = 1,
    val persistenceClass: PersistenceClass = PersistenceClass.PERSISTENT_USER_DATA,
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (!ContractSchemaRegistry.isSchemaSupported(schemaVersion)) {
            issues += "Unsupported ConsentRecord schemaVersion=$schemaVersion"
        }
        if (purposeSummary.isBlank()) issues += "Consent purposeSummary must not be blank"
        if (updatedAtEpochMs < 0L) issues += "updatedAtEpochMs must be non-negative"
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

@Serializable
data class ConsentLedger(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val records: Map<ConsentScope, ConsentRecord> = emptyMap(),
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = records.values.flatMap { it.validate().issues }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }

    fun hasActiveConsent(scope: ConsentScope): Boolean = records[scope]?.granted == true

    fun grant(
        scope: ConsentScope,
        purposeSummary: String,
        nowEpochMs: Long,
        policyVersion: Int = 1,
    ): ConsentLedger {
        val next = ConsentRecord(
            scope = scope,
            granted = true,
            purposeSummary = purposeSummary.trim().ifBlank { scope.name },
            updatedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
            policyVersion = policyVersion,
        )
        return copy(records = records + (scope to next))
    }

    fun revoke(
        scope: ConsentScope,
        reasonSummary: String = "User revoked consent",
        nowEpochMs: Long,
    ): ConsentLedger {
        val existing = records[scope]
        val next = ConsentRecord(
            scope = scope,
            granted = false,
            purposeSummary = reasonSummary.trim().ifBlank { existing?.purposeSummary ?: scope.name },
            updatedAtEpochMs = nowEpochMs.coerceAtLeast(0L),
            policyVersion = existing?.policyVersion ?: 1,
        )
        return copy(records = records + (scope to next))
    }
}

/**
 * Explicit boundary specification for Google OAuth account identity.
 * Ensures consumer Google Sign-In never pretends to unlock Gemini API quota,
 * consumer AI subscriptions, or silent Google Workspace access.
 */
@Serializable
data class GoogleOAuthBoundarySpec(
    val isOAuthClientConfiguredInBuild: Boolean = false,
    val grantedScopes: Set<String> = emptySet(),
    val grantsGeminiDeveloperApiAccess: Boolean = false,
    val grantsConsumerAiSubscriptionAccess: Boolean = false,
    val requestsPasswordCredential: Boolean = false,
) {
    fun evaluateProviderStatus(providerId: String): ProviderAuthStatus = when {
        providerId == "cuya_local_rules" -> ProviderAuthStatus.CONNECTED_USER_AUTHORIZED
        providerId.contains("gemini", ignoreCase = true) || providerId.contains("external", ignoreCase = true) ->
            ProviderAuthStatus.SEPARATE_PROVIDER_AUTH_REQUIRED
        !isOAuthClientConfiguredInBuild -> ProviderAuthStatus.OAUTH_CLIENT_NOT_CONFIGURED_IN_BUILD
        grantedScopes.isEmpty() -> ProviderAuthStatus.DISCONNECTED
        else -> ProviderAuthStatus.CONNECTED_USER_AUTHORIZED
    }

    fun validateSafety(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (requestsPasswordCredential) {
            issues += "Google OAuth integration must never request raw user passwords"
        }
        if (grantsGeminiDeveloperApiAccess) {
            issues += "Google OAuth login alone does not grant Gemini developer API access"
        }
        if (grantsConsumerAiSubscriptionAccess) {
            issues += "Google OAuth login does not unlock consumer AI subscriptions via API"
        }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

@Serializable
data class StoredTokenMetadata(
    val providerId: String,
    val authMethodLabel: String,
    val scopes: List<String> = emptyList(),
    val issuedAtEpochMs: Long,
    val expiresAtEpochMs: Long?,
    val revoked: Boolean = false,
    val subjectIdHash: String? = null,
) {
    fun isUsableAt(nowEpochMs: Long): Boolean =
        !revoked && (expiresAtEpochMs == null || nowEpochMs < expiresAtEpochMs)
}

/**
 * Abstraction over Android Keystore / Encrypted storage for future OAuth or provider tokens.
 * Never logs or exports raw tokens in plaintext DataStore backups.
 */
interface SecureTokenVault {
    val keystoreAlias: String
    suspend fun saveToken(providerId: String, secretToken: String, metadata: StoredTokenMetadata): Result<Unit>
    suspend fun getMetadata(providerId: String): StoredTokenMetadata?
    suspend fun readSecretToken(providerId: String, nowEpochMs: Long): String?
    suspend fun revoke(providerId: String, nowEpochMs: Long): Result<Unit>
    suspend fun clearAll(): Result<Unit>
}

class InMemoryTokenVault(
    override val keystoreAlias: String = CUYA_KEYSTORE_ALIAS,
) : SecureTokenVault {
    private val secrets = LinkedHashMap<String, String>()
    private val metadataMap = LinkedHashMap<String, StoredTokenMetadata>()

    override suspend fun saveToken(
        providerId: String,
        secretToken: String,
        metadata: StoredTokenMetadata,
    ): Result<Unit> = runCatching {
        require(providerId.isNotBlank()) { "providerId must not be blank" }
        require(secretToken.isNotBlank()) { "secretToken must not be blank" }
        secrets[providerId] = secretToken
        metadataMap[providerId] = metadata.copy(revoked = false)
    }

    override suspend fun getMetadata(providerId: String): StoredTokenMetadata? = metadataMap[providerId]

    override suspend fun readSecretToken(providerId: String, nowEpochMs: Long): String? {
        val meta = metadataMap[providerId] ?: return null
        if (!meta.isUsableAt(nowEpochMs)) return null
        return secrets[providerId]
    }

    override suspend fun revoke(providerId: String, nowEpochMs: Long): Result<Unit> = runCatching {
        secrets.remove(providerId)
        val existing = metadataMap[providerId]
        if (existing != null) {
            metadataMap[providerId] = existing.copy(revoked = true, expiresAtEpochMs = nowEpochMs)
        }
    }

    override suspend fun clearAll(): Result<Unit> = runCatching {
        secrets.clear()
        metadataMap.clear()
    }
}

@Serializable
enum class AccountMigrationStatus {
    PLANNED,
    LOCAL_SNAPSHOT_VERIFIED,
    READY_WITHOUT_DATA_LOSS,
    BLOCKED_MISSING_CONSENT,
}

@Serializable
data class AccountMigrationPlan(
    val fromMode: AccountIdentityMode,
    val toMode: AccountIdentityMode,
    val preservesLocalProgress: Boolean = true,
    val preservesBackupCompatibility: Boolean = true,
    val clearsRemoteTokensOnDowngrade: Boolean = true,
    val status: AccountMigrationStatus,
)

@Serializable
enum class SyncReadinessState {
    OFFLINE_LOCAL_ONLY,
    MISSING_USER_CONSENT,
    SYNC_BACKEND_NOT_CONFIGURED,
    READY_FOR_SYNC,
}

@Serializable
data class MultiDeviceSyncDescriptor(
    val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val readinessState: SyncReadinessState,
    val localRevisionEpochMs: Long,
    val remoteBackendConfigured: Boolean = false,
)

object AccountPrivacyCoordinator {
    fun buildMigrationPlan(
        fromMode: AccountIdentityMode,
        toMode: AccountIdentityMode,
        consentLedger: ConsentLedger,
    ): AccountMigrationPlan {
        val needsOAuthConsent = toMode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED &&
            !consentLedger.hasActiveConsent(ConsentScope.GOOGLE_IDENTITY_PROFILE)
        return AccountMigrationPlan(
            fromMode = fromMode,
            toMode = toMode,
            preservesLocalProgress = true,
            preservesBackupCompatibility = true,
            clearsRemoteTokensOnDowngrade = toMode == AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
            status = if (needsOAuthConsent) {
                AccountMigrationStatus.BLOCKED_MISSING_CONSENT
            } else {
                AccountMigrationStatus.READY_WITHOUT_DATA_LOSS
            },
        )
    }

    fun evaluateSyncReadiness(
        isOnline: Boolean,
        consentLedger: ConsentLedger,
        remoteBackendConfigured: Boolean,
        localRevisionEpochMs: Long,
    ): MultiDeviceSyncDescriptor {
        val state = when {
            !consentLedger.hasActiveConsent(ConsentScope.MULTI_DEVICE_SYNC) ->
                SyncReadinessState.MISSING_USER_CONSENT
            !remoteBackendConfigured ->
                SyncReadinessState.SYNC_BACKEND_NOT_CONFIGURED
            !isOnline ->
                SyncReadinessState.OFFLINE_LOCAL_ONLY
            else ->
                SyncReadinessState.READY_FOR_SYNC
        }
        return MultiDeviceSyncDescriptor(
            readinessState = state,
            localRevisionEpochMs = localRevisionEpochMs.coerceAtLeast(0L),
            remoteBackendConfigured = remoteBackendConfigured,
        )
    }
}

@Serializable
data class IdentityConfigurationStatus(
    val isConfigured: Boolean,
    val webClientIdPreview: String = "",
    val statusReason: String = "",
)

@Serializable
data class AccountSessionState(
    val mode: AccountIdentityMode = AccountIdentityMode.LOCAL_ONLY_NO_ACCOUNT,
    val authStatus: ProviderAuthStatus = ProviderAuthStatus.DISCONNECTED,
    val subjectIdHash: String? = null,
    val displayAlias: String = "",
    val emailHint: String? = null,
    val issuedAtEpochMs: Long? = null,
    val expiresAtEpochMs: Long? = null,
    val grantedScopes: Set<String> = emptySet(),
    val configurationStatus: IdentityConfigurationStatus = IdentityConfigurationStatus(
        isConfigured = false,
        statusReason = "OAuth Web Client ID not provisioned in build.",
    ),
    val lastAuthMessage: String = "",
) {
    fun isSessionActiveAt(nowEpochMs: Long): Boolean =
        mode == AccountIdentityMode.GOOGLE_OAUTH_USER_CONTROLLED &&
            authStatus == ProviderAuthStatus.CONNECTED_USER_AUTHORIZED &&
            !subjectIdHash.isNullOrBlank() &&
            (expiresAtEpochMs == null || nowEpochMs < expiresAtEpochMs)
}

