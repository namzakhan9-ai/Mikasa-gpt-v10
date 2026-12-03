package com.sirdeku.mikasa.braincore

import com.sirdeku.mikasa.braincore.model.AppMode
import com.sirdeku.mikasa.braincore.model.BrainRequest
import com.sirdeku.mikasa.braincore.model.BrainResponse
import com.sirdeku.mikasa.braincore.model.IntentType
import com.sirdeku.mikasa.braincore.model.ToolResult
import com.sirdeku.mikasa.braincore.model.ToolStatus
import com.sirdeku.mikasa.braincore.model.TraceStep
import com.sirdeku.mikasa.braincore.tools.ToolRegistry
import com.sirdeku.mikasa.data.prefs.MikasaSettings
import com.sirdeku.mikasa.data.repo.ConversationRepository

/**
 * MIKASA BrainCore: the single entry point for every request.
 * Runs the eleven-stage pipeline and records a trace at each stage.
 * Independent of Compose, so it can be unit tested on the JVM.
 */
class BrainCore(
    private val conversations: ConversationRepository,
    private val reasoning: ReasoningEngine,
    private val context: ContextEngine,
    private val memory: MemoryEngine,
    private val planner: TaskPlanner,
    private val router: ModelRouter,
    private val registry: ToolRegistry,
    private val verification: VerificationEngine,
    private val privacy: PrivacyEngine,
    private val recovery: RecoveryEngine,
    private val inference: LocalInferenceEngine
) {
    private val trace = mutableListOf<TraceStep>()

    private fun step(stage: String, detail: String) {
        trace += TraceStep(stage, detail)
    }

    suspend fun handle(request: BrainRequest, settings: MikasaSettings): BrainResponse {
        trace.clear()

        step("input", "Received ${request.text.length} characters in ${request.language}")

        val intent = reasoning.detectIntent(request.text)
        step("intent", "Detected ${intent.name}")

        val built = context.build(request.conversationId)
        step("context", "${built.recentTurns.size} recent turns, ~${built.approxTokens} tokens")

        val retrieved = memory.retrieve(request.text)
        step("memory", "${retrieved.size} approved memories matched")

        val payload = reasoning.payload(intent, request.text)
        val plan = planner.plan(intent, payload, request.text)
        step("plan", if (plan.steps.isEmpty()) "Direct answer, no tools" else
            "Steps: " + plan.steps.joinToString { it.toolName })

        val mode = router.route(settings, inference.isModelLoaded)
        step("model", "Routed to ${mode.name}")

        val results = mutableListOf<ToolResult>()
        var needsConfirmation = false

        for (planStep in plan.steps) {
            val tool = registry.get(planStep.toolName)
            if (tool == null) {
                step("tools", "Rejected unknown tool ${planStep.toolName}")
                results += ToolResult(ToolStatus.FAILED, "Unknown tool ${planStep.toolName}")
                continue
            }
            step("permission", "${planStep.toolName} requires ${tool.permission.name}")

            val executed = registry.execute(planStep.toolName, planStep.args, request.userConfirmed)
            if (executed.status == ToolStatus.NEEDS_PERMISSION) {
                needsConfirmation = true
            }
            step("execute", "${planStep.toolName} -> ${executed.status.name}")

            val verified = verification.verify(executed)
            if (verified.status != executed.status) {
                step("verify", "Verification downgraded ${planStep.toolName}: ${verified.message}")
            }
            results += verified
        }

        if (plan.steps.isEmpty()) {
            step("execute", "No tool execution required")
            step("verify", "Nothing to verify")
        }

        if (intent == IntentType.STATUS || intent == IntentType.UNKNOWN || intent == IntentType.GREETING) {
            val cloudAllowed = privacy.mayUseCloud(settings, retrieved.isNotEmpty())
            step("privacy", "Cloud allowed for this request: $cloudAllowed")
        }

        val text = if (needsConfirmation) {
            if (request.language == "hi")
                "इस काम के लिए आपकी अनुमति चाहिए। पुष्टि करें तो आगे बढ़ूँ?"
            else
                "This action needs your permission. Shall I go ahead?"
        } else {
            reasoning.respond(intent, results, retrieved, request.language, inference.isModelLoaded)
        }

        val finalMode = if (needsConfirmation) AppMode.OFFLINE else mode
        step("response", "Composed ${text.length} characters")

        return BrainResponse(
            text = text,
            trace = trace.toList(),
            toolResults = results,
            mode = finalMode,
            needsUserConfirmation = needsConfirmation,
            intent = intent
        )
    }

    suspend fun pendingRecoveries(): Int = recovery.pendingWorkCount()
}
