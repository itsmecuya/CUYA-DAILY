package com.example.core.contracts

import kotlinx.serialization.Serializable

const val CUYA_CONTRACTS_SCHEMA_VERSION = 1

@Serializable
enum class PersistenceClass {
    PERSISTENT_USER_DATA,
    TRANSIENT_SESSION_STATE,
    CACHED_DERIVED_DATA,
}

data class ContractValidationResult(
    val isValid: Boolean,
    val issues: List<String> = emptyList(),
)

interface VersionedContract {
    val schemaVersion: Int
    fun validate(): ContractValidationResult
}

object ContractSchemaRegistry {
    fun isSchemaSupported(
        version: Int,
        minSupported: Int = 1,
        maxSupported: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    ): Boolean = version in minSupported..maxSupported
}

/**
 * Opt-in, sanitized context snapshot shared with intelligence providers.
 * Sensitive notes and identifiers remain excluded unless explicitly approved.
 */
@Serializable
data class UserApprovedProfileContext(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val persistenceClass: PersistenceClass = PersistenceClass.TRANSIENT_SESSION_STATE,
    val languageCode: String = "id",
    val learnerAlias: String = "",
    val focusDomainIds: List<String> = emptyList(),
    val dailyGoalMinutes: Int = 5,
    val completedTopicIds: List<String> = emptyList(),
    val weakTopicIds: List<String> = emptyList(),
    val activeSkillIds: List<String> = emptyList(),
    val approvedPersonalNotesIncluded: Boolean = false,
    val redactedSummaryNote: String = "",
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (!ContractSchemaRegistry.isSchemaSupported(schemaVersion)) {
            issues += "Unsupported UserApprovedProfileContext schemaVersion=$schemaVersion"
        }
        if (languageCode !in setOf("id", "en")) {
            issues += "Unsupported languageCode=$languageCode"
        }
        if (dailyGoalMinutes <= 0 || dailyGoalMinutes > 240) {
            issues += "Invalid dailyGoalMinutes=$dailyGoalMinutes"
        }
        if (!approvedPersonalNotesIncluded && redactedSummaryNote.isNotBlank()) {
            issues += "redactedSummaryNote must stay empty when approvedPersonalNotesIncluded is false"
        }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }

    fun sanitized(): UserApprovedProfileContext = copy(
        languageCode = if (languageCode == "en") "en" else "id",
        learnerAlias = learnerAlias.trim().take(28),
        focusDomainIds = focusDomainIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6),
        dailyGoalMinutes = dailyGoalMinutes.coerceIn(1, 240),
        completedTopicIds = completedTopicIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        weakTopicIds = weakTopicIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        activeSkillIds = activeSkillIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        redactedSummaryNote = if (approvedPersonalNotesIncluded) redactedSummaryNote.trim().take(280) else "",
    )
}

@Serializable
enum class DomainEventCategory {
    LEARNING,
    KNOWLEDGE_GRAPH,
    SIMULATION,
    EXPERIMENT,
    SKILL_ASSESSMENT,
    PROJECT_ACTION,
    CONTENT_UPDATE,
    PRIVACY_CONSENT,
}

/**
 * Versionable cross-module event contract with explicit persistence classification
 * so transient telemetry never leaks into durable backups or remote uploads.
 */
@Serializable
data class DomainEventEnvelope(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val eventId: String,
    val category: DomainEventCategory,
    val eventType: String,
    val sourceModule: String,
    val persistenceClass: PersistenceClass = PersistenceClass.PERSISTENT_USER_DATA,
    val timestampEpochMs: Long,
    val relatedEntityIds: List<String> = emptyList(),
    val summary: String = "",
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (!ContractSchemaRegistry.isSchemaSupported(schemaVersion)) {
            issues += "Unsupported DomainEventEnvelope schemaVersion=$schemaVersion"
        }
        if (eventId.isBlank()) issues += "eventId must not be blank"
        if (eventType.isBlank()) issues += "eventType must not be blank"
        if (sourceModule.isBlank()) issues += "sourceModule must not be blank"
        if (timestampEpochMs < 0L) issues += "timestampEpochMs must be non-negative"
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

@Serializable
enum class CompatibleConfigValueType {
    BOOLEAN,
    INTEGER,
    STRING,
}

@Serializable
data class FeatureConfigEntry(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val key: String,
    val valueType: CompatibleConfigValueType,
    val rawValue: String,
    val minAppVersionCode: Int = 1,
    val maxAppVersionCode: Int? = null,
    val requiresUserOptIn: Boolean = false,
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (!ContractSchemaRegistry.isSchemaSupported(schemaVersion)) {
            issues += "Unsupported FeatureConfigEntry schemaVersion=$schemaVersion"
        }
        if (key.isBlank()) issues += "Config key must not be blank"
        if (minAppVersionCode < 1) issues += "minAppVersionCode must be >= 1"
        if (maxAppVersionCode != null && maxAppVersionCode < minAppVersionCode) {
            issues += "maxAppVersionCode cannot be < minAppVersionCode"
        }
        when (valueType) {
            CompatibleConfigValueType.BOOLEAN ->
                if (rawValue != "true" && rawValue != "false") issues += "Invalid boolean rawValue=$rawValue"
            CompatibleConfigValueType.INTEGER ->
                if (rawValue.toIntOrNull() == null) issues += "Invalid integer rawValue=$rawValue"
            CompatibleConfigValueType.STRING ->
                if (rawValue.length > 256) issues += "String config exceeds 256 chars"
        }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }

    fun isCompatibleWithApp(appVersionCode: Int): Boolean =
        appVersionCode >= minAppVersionCode && (maxAppVersionCode == null || appVersionCode <= maxAppVersionCode)
}

private val IPV4_LITERAL_REGEX = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$")

/**
 * Validates that a remote URL uses strict HTTPS against a public hostname (no userinfo,
 * no localhost/.local/.internal/single-label names, and no loopback, link-local, or private IPs)
 * without performing synchronous DNS lookups.
 */
fun isValidSafeHttpsUrl(rawUrl: String): Boolean {
    val clean = rawUrl.trim()
    if (clean.length <= 8 || clean.length > 2048) return false
    if (clean.any { it.isWhitespace() || it.isISOControl() }) return false
    val uri = runCatching { java.net.URI(clean) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    if (uri.rawUserInfo != null || uri.rawAuthority?.contains('@') == true) return false
    if (uri.port != -1 && uri.port !in 1..65535) return false
    val rawHost = uri.host?.trim()?.lowercase()?.trimEnd('.') ?: return false
    if (rawHost.isEmpty()) return false
    if (rawHost == "localhost" ||
        rawHost.endsWith(".localhost") ||
        rawHost.endsWith(".local") ||
        rawHost.endsWith(".internal")
    ) {
        return false
    }
    if (rawHost.startsWith("[") || rawHost.contains(':')) {
        val ipv6 = rawHost.removePrefix("[").removeSuffix("]").substringBefore('%')
        if (ipv6 == "::1" ||
            ipv6 == "::" ||
            ipv6.startsWith("fe80") ||
            ipv6.startsWith("fc") ||
            ipv6.startsWith("fd") ||
            ipv6.startsWith("::ffff:")
        ) {
            return false
        }
        return false // Literal IPv6 endpoints are disallowed for public static CDN endpoints
    }
    val v4Match = IPV4_LITERAL_REGEX.matchEntire(rawHost)
    if (v4Match != null) {
        val octets = v4Match.groupValues.drop(1).map { it.toIntOrNull() ?: return false }
        if (octets.any { it !in 0..255 }) return false
        val (a, b, _, _) = octets
        if (a == 0 || a == 10 || a == 127 || a >= 224) return false
        if (a == 169 && b == 254) return false
        if (a == 172 && b in 16..31) return false
        if (a == 192 && b == 168) return false
        if (a == 100 && b in 64..127) return false
        return true
    }
    return rawHost.contains('.')
}

/**
 * Checks whether a DNS-resolved IP address points to a loopback, link-local,
 * site-local, CGNAT, multicast, ULA IPv6, or IPv4-mapped non-public range.
 */
fun isNonPublicResolvedIp(addr: java.net.InetAddress): Boolean {
    if (addr.isAnyLocalAddress ||
        addr.isLoopbackAddress ||
        addr.isLinkLocalAddress ||
        addr.isSiteLocalAddress ||
        addr.isMulticastAddress
    ) {
        return true
    }
    val b = addr.address
    if (b.size == 4) {
        val a0 = b[0].toInt() and 0xFF
        val a1 = b[1].toInt() and 0xFF
        if (a0 == 0 || a0 == 10 || a0 == 127 || a0 >= 224) return true
        if (a0 == 169 && a1 == 254) return true
        if (a0 == 172 && a1 in 16..31) return true
        if (a0 == 192 && a1 == 168) return true
        if (a0 == 100 && a1 in 64..127) return true
    } else if (b.size == 16) {
        val f = b[0].toInt() and 0xFF
        val s = b[1].toInt() and 0xFF
        if ((f and 0xFE) == 0xFC) return true // ULA fc00::/7
        if (f == 0xFE && (s and 0xC0) == 0x80) return true // Link-local fe80::/10
    }
    return false
}

/**
 * Validates both static URL safety and live DNS-resolved public IP safety prior to opening an HTTPS socket.
 */
fun verifyPublicHttpsHost(
    urlString: String,
    hostAddressResolver: (String) -> List<java.net.InetAddress> = {
        java.net.InetAddress.getAllByName(it).toList()
    },
) {
    val cleanUrl = urlString.trim()
    require(isValidSafeHttpsUrl(cleanUrl)) {
        "Only public HTTPS URLs are permitted."
    }
    val host = java.net.URI(cleanUrl).host?.trim()?.lowercase()?.trimEnd('.')
        ?: error("Missing host in HTTPS URL.")
    val addresses = hostAddressResolver(host)
    require(addresses.isNotEmpty()) { "Unable to resolve remote host: $host" }
    addresses.forEach { addr ->
        require(!isNonPublicResolvedIp(addr)) {
            "Resolved non-public address rejected for SSRF protection ($host)."
        }
    }
}


