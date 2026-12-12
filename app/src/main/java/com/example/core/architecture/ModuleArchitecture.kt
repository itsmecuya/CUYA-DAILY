package com.example.core.architecture

/**
 * Architectural layers for CUYA DAILY's modular growth roadmap.
 * Enforces an acyclic dependency direction so optional expansion features
 * cannot destabilize core persistence, contracts, or offline learning.
 */
enum class CuyaModuleLayer {
    CORE_CONTRACTS,
    DOMAIN,
    DATA_PERSISTENCE,
    CONTENT_KNOWLEDGE,
    INTELLIGENCE,
    INTEGRATIONS,
    RUNTIME_INFRA,
    UI_PRESENTATION,
    OPTIONAL_EXPANSION,
}

enum class DependencyViolationReason {
    SELF_DEPENDENCY,
    FORBIDDEN_DIRECTION,
    CYCLE_DETECTED,
}

data class LayerDependencyRuleViolation(
    val from: CuyaModuleLayer,
    val to: CuyaModuleLayer,
    val reason: DependencyViolationReason,
    val detail: String,
)

data class ExpansionModuleDescriptor(
    val moduleId: String,
    val titleId: String,
    val titleEn: String,
    val ownerLayer: CuyaModuleLayer,
    val minAppVersionCode: Int = 1,
    val dataDrivenUpdatesSupported: Boolean = true,
    val requiresNetwork: Boolean = false,
    val requiresExplicitConsent: Boolean = false,
    val offlineFallbackAvailable: Boolean = true,
    val dependencies: Set<CuyaModuleLayer> = setOf(CuyaModuleLayer.CORE_CONTRACTS, CuyaModuleLayer.DOMAIN),
) {
    init {
        require(moduleId.isNotBlank()) { "Expansion moduleId cannot be blank." }
        require(minAppVersionCode >= 1) { "minAppVersionCode must be >= 1." }
    }
}

data class ExpansionModuleAvailability(
    val module: ExpansionModuleDescriptor,
    val isCompatibleWithApk: Boolean,
    val isEnabledByConfig: Boolean,
    val isAvailableNow: Boolean,
    val unavailableReason: String? = null,
)

object ModuleDependencyPolicy {
    /**
     * Strictly acyclic directed dependency map:
     * CORE_CONTRACTS -> (none)
     * DOMAIN -> CORE_CONTRACTS
     * DATA_PERSISTENCE -> CORE_CONTRACTS, DOMAIN
     * CONTENT_KNOWLEDGE -> CORE_CONTRACTS, DOMAIN
     * INTELLIGENCE -> CORE_CONTRACTS, DOMAIN, CONTENT_KNOWLEDGE
     * INTEGRATIONS -> CORE_CONTRACTS, DOMAIN, DATA_PERSISTENCE
     * RUNTIME_INFRA -> CORE_CONTRACTS, DOMAIN, DATA_PERSISTENCE, CONTENT_KNOWLEDGE, INTELLIGENCE, INTEGRATIONS
     * UI_PRESENTATION -> CORE_CONTRACTS, DOMAIN, DATA_PERSISTENCE, CONTENT_KNOWLEDGE, INTELLIGENCE, INTEGRATIONS, RUNTIME_INFRA, OPTIONAL_EXPANSION
     * OPTIONAL_EXPANSION -> CORE_CONTRACTS, DOMAIN, CONTENT_KNOWLEDGE, INTELLIGENCE, RUNTIME_INFRA
     */
    val ALLOWED_DEPENDENCIES: Map<CuyaModuleLayer, Set<CuyaModuleLayer>> = mapOf(
        CuyaModuleLayer.CORE_CONTRACTS to emptySet(),
        CuyaModuleLayer.DOMAIN to setOf(CuyaModuleLayer.CORE_CONTRACTS),
        CuyaModuleLayer.DATA_PERSISTENCE to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
        ),
        CuyaModuleLayer.CONTENT_KNOWLEDGE to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
        ),
        CuyaModuleLayer.INTELLIGENCE to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
            CuyaModuleLayer.CONTENT_KNOWLEDGE,
        ),
        CuyaModuleLayer.INTEGRATIONS to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
            CuyaModuleLayer.DATA_PERSISTENCE,
        ),
        CuyaModuleLayer.RUNTIME_INFRA to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
            CuyaModuleLayer.DATA_PERSISTENCE,
            CuyaModuleLayer.CONTENT_KNOWLEDGE,
            CuyaModuleLayer.INTELLIGENCE,
            CuyaModuleLayer.INTEGRATIONS,
        ),
        CuyaModuleLayer.OPTIONAL_EXPANSION to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
            CuyaModuleLayer.CONTENT_KNOWLEDGE,
            CuyaModuleLayer.INTELLIGENCE,
            CuyaModuleLayer.RUNTIME_INFRA,
        ),
        CuyaModuleLayer.UI_PRESENTATION to setOf(
            CuyaModuleLayer.CORE_CONTRACTS,
            CuyaModuleLayer.DOMAIN,
            CuyaModuleLayer.DATA_PERSISTENCE,
            CuyaModuleLayer.CONTENT_KNOWLEDGE,
            CuyaModuleLayer.INTELLIGENCE,
            CuyaModuleLayer.INTEGRATIONS,
            CuyaModuleLayer.RUNTIME_INFRA,
            CuyaModuleLayer.OPTIONAL_EXPANSION,
        ),
    )

    fun isAllowed(from: CuyaModuleLayer, to: CuyaModuleLayer): Boolean =
        from != to && ALLOWED_DEPENDENCIES[from]?.contains(to) == true

    fun validateEdges(edges: List<Pair<CuyaModuleLayer, CuyaModuleLayer>>): List<LayerDependencyRuleViolation> {
        val violations = mutableListOf<LayerDependencyRuleViolation>()
        edges.forEach { (from, to) ->
            when {
                from == to -> violations += LayerDependencyRuleViolation(
                    from = from,
                    to = to,
                    reason = DependencyViolationReason.SELF_DEPENDENCY,
                    detail = "$from cannot depend on itself.",
                )
                !isAllowed(from, to) -> violations += LayerDependencyRuleViolation(
                    from = from,
                    to = to,
                    reason = DependencyViolationReason.FORBIDDEN_DIRECTION,
                    detail = "$from is not allowed to depend on $to.",
                )
            }
        }
        // Verify policy itself remains acyclic
        if (hasCycle(ALLOWED_DEPENDENCIES)) {
            violations += LayerDependencyRuleViolation(
                from = CuyaModuleLayer.CORE_CONTRACTS,
                to = CuyaModuleLayer.CORE_CONTRACTS,
                reason = DependencyViolationReason.CYCLE_DETECTED,
                detail = "Dependency policy contains a cycle.",
            )
        }
        return violations
    }

    fun classifyPackage(packageName: String): CuyaModuleLayer? = when {
        packageName == "com.example.model" || packageName.startsWith("com.example.core.contracts") ->
            CuyaModuleLayer.CORE_CONTRACTS
        packageName.startsWith("com.example.core.architecture") ->
            CuyaModuleLayer.CORE_CONTRACTS
        packageName.startsWith("com.example.domain") ->
            CuyaModuleLayer.DOMAIN
        packageName.startsWith("com.example.data") ->
            CuyaModuleLayer.DATA_PERSISTENCE
        packageName.startsWith("com.example.knowledge") || packageName.startsWith("com.example.updates") ->
            CuyaModuleLayer.CONTENT_KNOWLEDGE
        packageName.startsWith("com.example.intelligence") ->
            CuyaModuleLayer.INTELLIGENCE
        packageName.startsWith("com.example.integrations") || packageName.startsWith("com.example.identity") ->
            CuyaModuleLayer.INTEGRATIONS
        packageName.startsWith("com.example.connectivity") || packageName.startsWith("com.example.runtime") ->
            CuyaModuleLayer.RUNTIME_INFRA
        packageName.startsWith("com.example.simulation") ||
            packageName.startsWith("com.example.skills") ||
            packageName.startsWith("com.example.projects") ||
            packageName.startsWith("com.example.expansion") ->
            CuyaModuleLayer.OPTIONAL_EXPANSION
        packageName.startsWith("com.example.ui") || packageName.startsWith("com.example.i18n") ->
            CuyaModuleLayer.UI_PRESENTATION
        else -> null
    }

    private fun hasCycle(graph: Map<CuyaModuleLayer, Set<CuyaModuleLayer>>): Boolean {
        val state = mutableMapOf<CuyaModuleLayer, Int>() // 0=unvisited, 1=visiting, 2=done
        fun dfs(node: CuyaModuleLayer): Boolean {
            when (state[node] ?: 0) {
                1 -> return true
                2 -> return false
            }
            state[node] = 1
            for (next in graph[node].orEmpty()) {
                if (dfs(next)) return true
            }
            state[node] = 2
            return false
        }
        return CuyaModuleLayer.entries.any { dfs(it) }
    }
}

class ExpansionModuleRegistry(
    initialModules: List<ExpansionModuleDescriptor> = emptyList(),
) {
    private val modules = LinkedHashMap<String, ExpansionModuleDescriptor>()

    init {
        initialModules.forEach { register(it) }
    }

    fun register(descriptor: ExpansionModuleDescriptor): Result<Unit> = runCatching {
        require(!modules.containsKey(descriptor.moduleId)) {
            "Duplicate expansion moduleId: ${descriptor.moduleId}"
        }
        descriptor.dependencies.forEach { target ->
            require(ModuleDependencyPolicy.isAllowed(descriptor.ownerLayer, target)) {
                "Module ${descriptor.moduleId} (${descriptor.ownerLayer}) cannot depend on $target."
            }
        }
        modules[descriptor.moduleId] = descriptor
    }

    fun allModules(): List<ExpansionModuleDescriptor> = modules.values.toList()

    fun find(moduleId: String): ExpansionModuleDescriptor? = modules[moduleId]

    fun evaluateAvailability(
        moduleId: String,
        appVersionCode: Int,
        enabledModuleIds: Set<String>,
        isOnline: Boolean,
        grantedConsentModules: Set<String>,
    ): ExpansionModuleAvailability? {
        val module = modules[moduleId] ?: return null
        val compatible = appVersionCode >= module.minAppVersionCode
        val configEnabled = moduleId in enabledModuleIds || module.offlineFallbackAvailable
        val networkOk = !module.requiresNetwork || isOnline || module.offlineFallbackAvailable
        val consentOk = !module.requiresExplicitConsent || moduleId in grantedConsentModules
        val reason = when {
            !compatible -> "Requires APK versionCode >= ${module.minAppVersionCode}"
            !configEnabled -> "Disabled by feature configuration"
            !consentOk -> "Requires explicit user consent"
            !networkOk -> "Requires active internet connection"
            else -> null
        }
        return ExpansionModuleAvailability(
            module = module,
            isCompatibleWithApk = compatible,
            isEnabledByConfig = configEnabled,
            isAvailableNow = reason == null,
            unavailableReason = reason,
        )
    }
}
