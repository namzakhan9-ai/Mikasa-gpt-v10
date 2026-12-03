package com.sirdeku.mikasa.braincore.model

enum class AppMode { OFFLINE, LOCAL_AI, CLOUD_AI }

enum class CoreActivity { IDLE, LISTENING, THINKING, SPEAKING }

enum class IntentType { GREETING, NOTE, TASK, MEMORY, TIME, SEARCH, STATUS, UNKNOWN }

enum class ToolPermission { NONE, USER_CONFIRMATION, STORAGE, NETWORK, INTEGRATION }

enum class ToolStatus { SUCCESS, FAILED, NEEDS_PERMISSION, SKIPPED }

data class TraceStep(
    val stage: String,
    val detail: String,
    val at: Long = System.currentTimeMillis()
)

data class ToolResult(
    val status: ToolStatus,
    val message: String,
    val data: Map<String, String> = emptyMap()
)

data class PlanStep(
    val toolName: String,
    val args: Map<String, String> = emptyMap()
)

data class Plan(
    val intent: IntentType,
    val steps: List<PlanStep> = emptyList(),
    val directAnswer: String? = null
)

data class BrainRequest(
    val text: String,
    val conversationId: Long = 0L,
    val language: String = "hi",
    val userConfirmed: Boolean = false
)

data class BrainResponse(
    val text: String,
    val trace: List<TraceStep>,
    val toolResults: List<ToolResult> = emptyList(),
    val mode: AppMode = AppMode.OFFLINE,
    val needsUserConfirmation: Boolean = false,
    val intent: IntentType = IntentType.UNKNOWN
)
