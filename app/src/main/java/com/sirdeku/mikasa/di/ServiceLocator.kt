package com.sirdeku.mikasa.di

import android.content.Context
import com.sirdeku.mikasa.braincore.BrainCore
import com.sirdeku.mikasa.braincore.ContextEngine
import com.sirdeku.mikasa.braincore.LocalInferenceEngine
import com.sirdeku.mikasa.braincore.MemoryEngine
import com.sirdeku.mikasa.braincore.ModelRouter
import com.sirdeku.mikasa.braincore.PrivacyEngine
import com.sirdeku.mikasa.braincore.ReasoningEngine
import com.sirdeku.mikasa.braincore.RecoveryEngine
import com.sirdeku.mikasa.braincore.TaskPlanner
import com.sirdeku.mikasa.braincore.UnavailableLocalInferenceEngine
import com.sirdeku.mikasa.braincore.VerificationEngine
import com.sirdeku.mikasa.braincore.tools.CreateNoteTool
import com.sirdeku.mikasa.braincore.tools.CreateTaskTool
import com.sirdeku.mikasa.braincore.tools.ProposeMemoryTool
import com.sirdeku.mikasa.braincore.tools.SearchTool
import com.sirdeku.mikasa.braincore.tools.TimeTool
import com.sirdeku.mikasa.braincore.tools.ToolRegistry
import com.sirdeku.mikasa.data.db.MikasaDatabase
import com.sirdeku.mikasa.data.prefs.SettingsStore
import com.sirdeku.mikasa.data.repo.AuditRepository
import com.sirdeku.mikasa.data.repo.ConversationRepository
import com.sirdeku.mikasa.data.repo.MemoryRepository
import com.sirdeku.mikasa.data.repo.ModelRepository
import com.sirdeku.mikasa.data.repo.NoteRepository
import com.sirdeku.mikasa.data.repo.TaskRepository

/** Manual dependency graph: small, explicit, no annotation processor. */
object ServiceLocator {

    lateinit var database: MikasaDatabase
        private set
    lateinit var conversations: ConversationRepository
        private set
    lateinit var memories: MemoryRepository
        private set
    lateinit var tasks: TaskRepository
        private set
    lateinit var notes: NoteRepository
        private set
    lateinit var audit: AuditRepository
        private set
    lateinit var models: ModelRepository
        private set
    lateinit var settings: SettingsStore
        private set
    lateinit var registry: ToolRegistry
        private set
    lateinit var brain: BrainCore
        private set
    lateinit var inference: LocalInferenceEngine
        private set

    fun init(context: Context) {
        if (::database.isInitialized) return
        database = MikasaDatabase.get(context)
        conversations = ConversationRepository(database.conversationDao(), database.messageDao())
        memories = MemoryRepository(database.memoryDao())
        tasks = TaskRepository(database.taskDao(), database.projectDao())
        notes = NoteRepository(database.noteDao())
        audit = AuditRepository(database.toolAuditDao())
        models = ModelRepository(database.modelDao())
        settings = SettingsStore(context)
        inference = UnavailableLocalInferenceEngine()

        registry = ToolRegistry { toolName, args, outcome, permission ->
            audit.record(toolName, args.take(200), outcome, permission)
        }
        registry.registerAll(
            CreateNoteTool(notes),
            CreateTaskTool(tasks),
            ProposeMemoryTool(memories),
            SearchTool(notes, memories),
            TimeTool()
        )

        brain = BrainCore(
            conversations = conversations,
            reasoning = ReasoningEngine(),
            context = ContextEngine(conversations),
            memory = MemoryEngine(memories),
            planner = TaskPlanner(),
            router = ModelRouter(),
            registry = registry,
            verification = VerificationEngine(),
            privacy = PrivacyEngine(),
            recovery = RecoveryEngine(conversations),
            inference = inference
        )
    }
}
