package com.example.projects

import com.example.core.contracts.CUYA_CONTRACTS_SCHEMA_VERSION
import com.example.core.contracts.ContractValidationResult
import com.example.core.contracts.VersionedContract
import kotlinx.serialization.Serializable

@Serializable
enum class ProjectTaskStatus {
    TODO,
    IN_PROGRESS,
    BLOCKED,
    DONE,
    DEFERRED,
}

@Serializable
enum class ExternalActionChannel {
    NONE,
    CALENDAR_INTENT,
    EMAIL_DRAFT_INTENT,
    CSV_EXPORT_SAF,
}

@Serializable
data class ProjectTask(
    val taskId: String,
    val milestoneId: String,
    val title: String,
    val dependsOnTaskIds: List<String> = emptyList(),
    val dueAtEpochMs: Long? = null,
    val status: ProjectTaskStatus = ProjectTaskStatus.TODO,
    val obstacleNote: String = "",
    val outcomeNote: String = "",
    val externalActionChannel: ExternalActionChannel = ExternalActionChannel.NONE,
    val requiresExplicitUserConfirmation: Boolean = true,
)

@Serializable
data class ProjectMilestone(
    val milestoneId: String,
    val title: String,
    val targetSkillIds: List<String> = emptyList(),
)

@Serializable
data class ProjectPlan(
    override val schemaVersion: Int = CUYA_CONTRACTS_SCHEMA_VERSION,
    val projectId: String,
    val goalTitle: String,
    val domainId: String,
    val linkedTopicIds: List<String> = emptyList(),
    val deadlineEpochMs: Long? = null,
    val milestones: List<ProjectMilestone> = emptyList(),
    val tasks: List<ProjectTask> = emptyList(),
    val reflectionNote: String = "",
    val createdAtEpochMs: Long,
) : VersionedContract {
    override fun validate(): ContractValidationResult {
        val issues = mutableListOf<String>()
        if (projectId.isBlank()) issues += "projectId must not be blank"
        if (goalTitle.isBlank()) issues += "goalTitle must not be blank"
        issues += ProjectActionEngine.validateTaskGraph(tasks)
        return ContractValidationResult(isValid = issues.isEmpty(), issues = issues)
    }
}

enum class ExternalActionApprovalState {
    NOT_EXTERNAL,
    REQUIRES_EXPLICIT_USER_CONFIRMATION,
    APPROVED_FOR_USER_HANDOFF,
}

data class ProjectProgressSnapshot(
    val totalTasks: Int,
    val completedTasks: Int,
    val blockedTasks: Int,
    val overdueTasks: Int,
    val completionPercent: Int,
    val readyTaskIds: List<String>,
)

object ProjectActionEngine {
    fun validateTaskGraph(tasks: List<ProjectTask>): List<String> {
        val issues = mutableListOf<String>()
        val ids = tasks.map { it.taskId }.toSet()
        if (ids.size != tasks.size) {
            issues += "Duplicate taskId found in project tasks"
        }
        tasks.forEach { task ->
            if (task.taskId.isBlank()) issues += "Blank taskId"
            if (task.taskId in task.dependsOnTaskIds) {
                issues += "Task ${task.taskId} cannot depend on itself"
            }
            val missing = task.dependsOnTaskIds.filter { it !in ids }
            if (missing.isNotEmpty()) {
                issues += "Task ${task.taskId} references missing dependencies: $missing"
            }
        }
        if (hasDependencyCycle(tasks)) {
            issues += "Circular dependency detected among project tasks"
        }
        return issues
    }

    fun canStartTask(task: ProjectTask, allTasks: List<ProjectTask>): Boolean {
        if (task.status == ProjectTaskStatus.DONE || task.status == ProjectTaskStatus.DEFERRED) return false
        val byId = allTasks.associateBy { it.taskId }
        return task.dependsOnTaskIds.all { depId -> byId[depId]?.status == ProjectTaskStatus.DONE }
    }

    fun evaluateExternalActionGate(
        task: ProjectTask,
        explicitUserConfirmed: Boolean,
    ): ExternalActionApprovalState = when {
        task.externalActionChannel == ExternalActionChannel.NONE -> ExternalActionApprovalState.NOT_EXTERNAL
        !explicitUserConfirmed -> ExternalActionApprovalState.REQUIRES_EXPLICIT_USER_CONFIRMATION
        else -> ExternalActionApprovalState.APPROVED_FOR_USER_HANDOFF
    }

    fun computeProgress(plan: ProjectPlan, nowEpochMs: Long = System.currentTimeMillis()): ProjectProgressSnapshot {
        val total = plan.tasks.size
        val done = plan.tasks.count { it.status == ProjectTaskStatus.DONE }
        val blocked = plan.tasks.count { it.status == ProjectTaskStatus.BLOCKED }
        val overdue = plan.tasks.count {
            it.status != ProjectTaskStatus.DONE &&
                it.status != ProjectTaskStatus.DEFERRED &&
                it.dueAtEpochMs != null &&
                nowEpochMs > it.dueAtEpochMs
        }
        val ready = plan.tasks
            .filter { it.status == ProjectTaskStatus.TODO && canStartTask(it, plan.tasks) }
            .map { it.taskId }
        val percent = if (total == 0) 0 else ((done * 100f) / total).toInt().coerceIn(0, 100)
        return ProjectProgressSnapshot(
            totalTasks = total,
            completedTasks = done,
            blockedTasks = blocked,
            overdueTasks = overdue,
            completionPercent = percent,
            readyTaskIds = ready,
        )
    }

    private fun hasDependencyCycle(tasks: List<ProjectTask>): Boolean {
        val byId = tasks.associateBy { it.taskId }
        val state = HashMap<String, Int>()
        fun dfs(id: String): Boolean {
            when (state[id] ?: 0) {
                1 -> return true
                2 -> return false
            }
            state[id] = 1
            for (dep in byId[id]?.dependsOnTaskIds.orEmpty()) {
                if (dfs(dep)) return true
            }
            state[id] = 2
            return false
        }
        return tasks.any { dfs(it.taskId) }
    }
}
