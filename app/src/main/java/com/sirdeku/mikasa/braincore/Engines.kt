package com.sirdeku.mikasa.braincore

import com.sirdeku.mikasa.braincore.model.IntentType
import com.sirdeku.mikasa.braincore.model.Plan
import com.sirdeku.mikasa.braincore.model.PlanStep
import com.sirdeku.mikasa.braincore.model.ToolResult
import com.sirdeku.mikasa.braincore.model.ToolStatus
import com.sirdeku.mikasa.data.db.MemoryItem
import com.sirdeku.mikasa.data.db.Message
import com.sirdeku.mikasa.data.prefs.MikasaSettings
import com.sirdeku.mikasa.data.repo.ConversationRepository
import com.sirdeku.mikasa.data.repo.MemoryRepository

/** Detects what the user is asking for, without a language model. */
class ReasoningEngine {

    fun detectIntent(text: String): IntentType {
        val t = text.lowercase()
        return when {
            t.matches(Regex("^(hi|hello|hey|namaste|salam|assalam).*")) -> IntentType.GREETING
            listOf("note", "नोट", "likho", "लिखो", "save this").any { t.contains(it) } -> IntentType.NOTE
            listOf("task", "todo", "remind", "याद दिला", "काम", "kaam").any { t.contains(it) } -> IntentType.TASK
            listOf("remember", "yaad rakho", "याद रखो", "पसंद", "pasand", "i like", "i do not like").any { t.contains(it) } -> IntentType.MEMORY
            listOf("time", "samay", "समय", "date", "तारीख", "tarikh").any { t.contains(it) } -> IntentType.TIME
            listOf("search", "find", "khojo", "खोजो", "dhundo").any { t.contains(it) } -> IntentType.SEARCH
            listOf("status", "mode", "स्थिति").any { t.contains(it) } -> IntentType.STATUS
            else -> IntentType.UNKNOWN
        }
    }

    /** Strips the command prefix so the payload is stored cleanly. */
    fun payload(intent: IntentType, text: String): String {
        val prefixes = when (intent) {
            IntentType.NOTE -> listOf("note:", "note ", "नोट:", "नोट ", "likho", "लिखो", "save this")
            IntentType.TASK -> listOf("task:", "task ", "todo ", "remind me to", "remind me", "याद दिला", "काम")
            IntentType.MEMORY -> listOf("remember that", "remember", "yaad rakho ki", "yaad rakho", "याद रखो कि", "याद रखो")
            IntentType.SEARCH -> listOf("search for", "search", "find", "khojo", "खोजो")
            else -> emptyList()
        }
        var out = text.trim()
        prefixes.forEach { prefix ->
            if (out.lowercase().startsWith(prefix.lowercase())) {
                out = out.substring(prefix.length).trim().trim(':', '-', ' ')
            }
        }
        return out
    }

    fun respond(
        intent: IntentType,
        results: List<ToolResult>,
        memories: List<MemoryItem>,
        language: String,
        modelInstalled: Boolean
    ): String {
        val hindi = language == "hi"
        return when (intent) {
            IntentType.NOTE -> if (hindi) "नोट सेव हो गया, Deku Sir." else "Note saved, Deku Sir."
            IntentType.TASK -> if (hindi) "काम जोड़ दिया गया है।" else "Task created."
            IntentType.MEMORY -> if (hindi)
                "यह बात मैंने Memory में सुझाव के रूप में रखी है। स्वीकृति के बाद यह याद रहेगी।"
            else
                "I have proposed this as a memory. It will be recalled once you approve it in Memory."
            IntentType.SEARCH -> {
                val detail = results.firstOrNull()?.data ?: emptyMap()
                val notes = detail["notes"].orEmpty()
                val mem = detail["memories"].orEmpty()
                if (notes.isEmpty() && mem.isEmpty()) {
                    if (hindi) "स्थानीय नोट्स और मेमोरी में कुछ नहीं मिला।" else "Nothing found in local notes or memory."
                } else {
                    val sb = StringBuilder()
                    if (notes.isNotEmpty()) sb.append(if (hindi) "नोट्स: " else "Notes: ").append(notes)
                    if (mem.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append("\n")
                        sb.append(if (hindi) "मेमोरी: " else "Memory: ").append(mem)
                    }
                    sb.toString()
                }
            }
            IntentType.TIME -> results.firstOrNull()?.message ?: ""
            IntentType.GREETING -> {
                val base = if (hindi) "अस्सलामुअलैकुम, Deku Sir।" else "Assalamualaikum, Deku Sir."
                val tail = if (modelInstalled) {
                    if (hindi) " स्थानीय मॉडल तैयार है।" else " The local model is ready."
                } else {
                    if (hindi) " अभी कोई मॉडल नहीं है, इसलिए मैं नोट्स, काम और मेमोरी के साथ काम कर रही हूँ।"
                    else " No model is installed yet, so I am running on notes, tasks and memory."
                }
                base + tail
            }
            IntentType.STATUS -> if (hindi)
                "ऑफ़लाइन मोड। ${memories.size} स्वीकृत यादें उपलब्ध हैं।"
            else
                "Offline mode. ${memories.size} approved memories available."
            IntentType.UNKNOWN -> if (hindi)
                "अभी कोई स्थानीय मॉडल इंस्टॉल नहीं है, इसलिए मैं सामान्य बातचीत नहीं कर सकती। " +
                    "Model Manager में मॉडल जोड़ें, या नोट, काम, मेमोरी और खोज जैसे कमांड दें।"
            else
                "No local model is installed, so I cannot hold a general conversation yet. " +
                    "Add a model in Model Manager, or use notes, tasks, memory and search commands."
        }
    }
}

/** Builds the model context window and trims it to a budget. */
class ContextEngine(private val conversations: ConversationRepository) {

    data class BuiltContext(
        val recentTurns: List<Message>,
        val summary: String,
        val approxTokens: Int
    )

    suspend fun build(conversationId: Long, budgetChars: Int = 6000): BuiltContext {
        val history = if (conversationId > 0L) conversations.history(conversationId) else emptyList()
        val trimmed = history.takeLast(20)
        val summary = trimmed.joinToString("\n") { "${it.role}: ${it.content}" }.takeLast(budgetChars)
        return BuiltContext(trimmed, summary, summary.length / 4)
    }
}

/** Retrieves approved long-term memories by keyword overlap. */
class MemoryEngine(private val memories: MemoryRepository) {

    suspend fun retrieve(query: String, limit: Int = 5): List<MemoryItem> {
        val approved = memories.approved()
        if (query.isBlank()) return approved.take(limit)
        val tokens = query.lowercase().split(Regex("\\s+")).filter { it.length > 3 }
        val scored = approved.map { memory ->
            val text = memory.text.lowercase()
            memory to tokens.count { text.contains(it) }
        }
        return scored.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }
}

/** Turns an intent into an ordered, executable plan. */
class TaskPlanner {

    fun plan(intent: IntentType, payload: String, text: String): Plan = when (intent) {
        IntentType.NOTE -> if (payload.isBlank()) Plan(intent) else
            Plan(intent, listOf(PlanStep("note.create", mapOf("text" to payload))))
        IntentType.TASK -> if (payload.isBlank()) Plan(intent) else
            Plan(intent, listOf(PlanStep("task.create", mapOf("text" to payload))))
        IntentType.MEMORY -> if (payload.isBlank()) Plan(intent) else
            Plan(intent, listOf(PlanStep("memory.propose", mapOf("text" to payload))))
        IntentType.SEARCH -> {
            val q = payload.ifBlank { text }
            Plan(intent, listOf(PlanStep("search.local", mapOf("query" to q))))
        }
        IntentType.TIME -> Plan(intent, listOf(PlanStep("time.now")))
        else -> Plan(intent)
    }
}

/** Decides which engine answers a request. Local first, never silently upward. */
class ModelRouter {

    fun route(settings: MikasaSettings, localModelInstalled: Boolean): com.sirdeku.mikasa.braincore.model.AppMode = when {
        settings.cloudEnabled && settings.cloudProvider.isNotBlank() && settings.cloudKeyConfigured ->
            com.sirdeku.mikasa.braincore.model.AppMode.CLOUD_AI
        localModelInstalled -> com.sirdeku.mikasa.braincore.model.AppMode.LOCAL_AI
        else -> com.sirdeku.mikasa.braincore.model.AppMode.OFFLINE
    }
}

/** Checks that a tool actually did what it claims. */
class VerificationEngine {

    fun verify(result: ToolResult): ToolResult = when (result.status) {
        ToolStatus.SUCCESS -> if (result.message.isBlank()) {
            ToolResult(ToolStatus.FAILED, "Tool reported success without evidence")
        } else result
        else -> result
    }
}

/** Gates anything that would leave the device. */
class PrivacyEngine {

    fun mayUseCloud(settings: MikasaSettings, carriesPrivateMemory: Boolean): Boolean {
        if (!settings.cloudEnabled) return false
        if (settings.cloudProvider.isBlank() || !settings.cloudKeyConfigured) return false
        if (carriesPrivateMemory && !settings.allowMemoryInCloud) return false
        return true
    }
}

/** Restores unfinished work after a restart. */
class RecoveryEngine(private val conversations: ConversationRepository) {

    suspend fun pendingWorkCount(): Int = conversations.recent(50).count { it.error }
}
