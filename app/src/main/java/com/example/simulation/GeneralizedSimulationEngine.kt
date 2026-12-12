package com.example.simulation

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractValidationResult
import com.example.core.contracts.PersistenceClass
import com.example.core.contracts.VersionedContract
import kotlinx.serialization.Serializable

@Serializable
enum class SimulationDomainType {
    FINANCIAL,
    BUSINESS,
    CAREER,
    NEGOTIATION,
    CONFLICT_RESOLUTION,
    CRISIS_EDUCATION,
    SCIENTIFIC_EXPERIMENT,
    SYSTEMS_THINKING,
    STRATEGIC_FORESIGHT,
}

@Serializable
data class SimulationVariable(
    val key: String,
    val label: String,
    val initialValue: Double,
    val minAllowed: Double? = null,
    val maxAllowed: Double? = null,
    val unit: String = "",
)

@Serializable
data class SimulationBranchOption(
    val optionId: String,
    val label: String,
    val variableDeltas: Map<String, Double> = emptyMap(),
    val consequenceSummary: String,
    val uncertaintyNote: String,
    val reversible: Boolean = true,
    val nextNodeId: String? = null,
)

@Serializable
data class SimulationNode(
    val nodeId: String,
    val prompt: String,
    val options: List<SimulationBranchOption>,
)

@Serializable
data class SimulationDefinition(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val simulationId: String,
    val domainType: SimulationDomainType,
    val title: String,
    val startNodeId: String,
    val variables: List<SimulationVariable>,
    val assumptions: List<String>,
    val constraintsDescription: List<String>,
    val nodes: List<SimulationNode>,
    val educationalNonAdvisoryNotice: String =
        "Educational simulation only — not financial, medical, legal, or career advice.",
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (simulationId.isBlank()) issues += "simulationId must not be blank"
        if (nodes.none { it.nodeId == startNodeId }) issues += "startNodeId '$startNodeId' not found in nodes"
        if (assumptions.isEmpty()) issues += "Simulation must state explicit assumptions"
        if (educationalNonAdvisoryNotice.isBlank()) issues += "Non-advisory disclaimer is required"
        nodes.forEach { node ->
            if (node.options.isEmpty()) issues += "Node ${node.nodeId} has no options"
        }
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

@Serializable
data class SimulationStepHistoryItem(
    val nodeId: String,
    val chosenOptionId: String,
    val consequenceSummary: String,
    val timestampEpochMs: Long,
)

@Serializable
data class SimulationRunState(
    val simulationId: String,
    val currentNodeId: String?,
    val variables: Map<String, Double>,
    val constraintViolations: List<String> = emptyList(),
    val steps: List<SimulationStepHistoryItem> = emptyList(),
    val isCompleted: Boolean = false,
    val reflectionNote: String = "",
    val persistenceClass: PersistenceClass = PersistenceClass.TRANSIENT_SESSION_STATE,
)

data class SimulationOutcomeReport(
    val simulationId: String,
    val domainType: SimulationDomainType,
    val finalVariables: Map<String, Double>,
    val constraintViolations: List<String>,
    val assumptions: List<String>,
    val stepsTaken: Int,
    val educationalDisclaimer: String,
)

object GeneralizedSimulationEngine {
    fun start(definition: SimulationDefinition): Result<SimulationRunState> = runCatching {
        val check = definition.validate()
        require(check.isValid) { check.issues.joinToString("; ") }
        SimulationRunState(
            simulationId = definition.simulationId,
            currentNodeId = definition.startNodeId,
            variables = definition.variables.associate { it.key to it.initialValue },
            isCompleted = false,
            persistenceClass = PersistenceClass.TRANSIENT_SESSION_STATE,
        )
    }

    fun applyDecision(
        definition: SimulationDefinition,
        state: SimulationRunState,
        optionId: String,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Result<SimulationRunState> = runCatching {
        require(!state.isCompleted && state.currentNodeId != null) { "Simulation already completed." }
        val node = definition.nodes.find { it.nodeId == state.currentNodeId }
            ?: error("Unknown simulation node: ${state.currentNodeId}")
        val option = node.options.find { it.optionId == optionId }
            ?: error("Unknown optionId '$optionId' for node '${node.nodeId}'")

        val nextVars = LinkedHashMap(state.variables)
        option.variableDeltas.forEach { (key, delta) ->
            nextVars[key] = (nextVars[key] ?: 0.0) + delta
        }

        val violations = mutableListOf<String>()
        definition.variables.forEach { spec ->
            val current = nextVars[spec.key] ?: return@forEach
            if (spec.minAllowed != null && current < spec.minAllowed) {
                violations += "${spec.label} fell below minimum (${spec.minAllowed}${spec.unit})"
            }
            if (spec.maxAllowed != null && current > spec.maxAllowed) {
                violations += "${spec.label} exceeded maximum (${spec.maxAllowed}${spec.unit})"
            }
        }

        val nextNodeId = option.nextNodeId
        val finished = nextNodeId == null || definition.nodes.none { it.nodeId == nextNodeId }
        val step = SimulationStepHistoryItem(
            nodeId = node.nodeId,
            chosenOptionId = option.optionId,
            consequenceSummary = option.consequenceSummary,
            timestampEpochMs = nowEpochMs.coerceAtLeast(0L),
        )

        state.copy(
            currentNodeId = if (finished) null else nextNodeId,
            variables = nextVars,
            constraintViolations = violations,
            steps = state.steps + step,
            isCompleted = finished,
            persistenceClass = if (finished) PersistenceClass.PERSISTENT_USER_DATA else PersistenceClass.TRANSIENT_SESSION_STATE,
        )
    }

    fun attachReflection(state: SimulationRunState, note: String): SimulationRunState =
        state.copy(
            reflectionNote = note.trim().take(280),
            persistenceClass = PersistenceClass.PERSISTENT_USER_DATA,
        )

    fun summarizeOutcome(definition: SimulationDefinition, state: SimulationRunState): SimulationOutcomeReport =
        SimulationOutcomeReport(
            simulationId = definition.simulationId,
            domainType = definition.domainType,
            finalVariables = state.variables,
            constraintViolations = state.constraintViolations,
            assumptions = definition.assumptions,
            stepsTaken = state.steps.size,
            educationalDisclaimer = definition.educationalNonAdvisoryNotice,
        )
}
