package com.sirdeku.mikasa.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirdeku.mikasa.braincore.model.AppMode
import com.sirdeku.mikasa.braincore.model.BrainRequest
import com.sirdeku.mikasa.braincore.model.CoreActivity
import com.sirdeku.mikasa.braincore.model.TraceStep
import com.sirdeku.mikasa.data.db.MemoryItem
import com.sirdeku.mikasa.data.db.Message
import com.sirdeku.mikasa.data.db.NoteItem
import com.sirdeku.mikasa.data.db.TaskItem
import com.sirdeku.mikasa.data.db.ToolAudit
import com.sirdeku.mikasa.data.prefs.MikasaSettings
import com.sirdeku.mikasa.di.ServiceLocator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val brain = ServiceLocator.brain
    private val repo = ServiceLocator.conversations
    private val settingsStore = ServiceLocator.settings

    private val _conversationId = MutableStateFlow(0L)
    private val _input = MutableStateFlow("")
    private val _sending = MutableStateFlow(false)
    private val _activity = MutableStateFlow(CoreActivity.IDLE)
    private val _mode = MutableStateFlow(AppMode.OFFLINE)
    private val _lastTrace = MutableStateFlow<List<TraceStep>>(emptyList())
    private val _error = MutableStateFlow<String?>(null)

    val conversationId: StateFlow<Long> = _conversationId.asStateFlow()
    val input: StateFlow<String> = _input.asStateFlow()
    val sending: StateFlow<Boolean> = _sending.asStateFlow()
    val activity: StateFlow<CoreActivity> = _activity.asStateFlow()
    val mode: StateFlow<AppMode> = _mode.asStateFlow()
    val lastTrace: StateFlow<List<TraceStep>> = _lastTrace.asStateFlow()
    val error: StateFlow<String?> = _error.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<Message>> = _conversationId
        .flatMapLatest { id -> if (id == 0L) flowOf(emptyList()) else repo.messages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val settings: StateFlow<MikasaSettings> = settingsStore.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MikasaSettings())

    fun onInputChange(value: String) {
        _input.value = value
    }

    fun send(text: String = _input.value, userConfirmed: Boolean = false) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _sending.value) return
        viewModelScope.launch {
            _sending.value = true
            _activity.value = CoreActivity.THINKING
            _error.value = null
            try {
                val id = repo.ensureConversation(_conversationId.value, trimmed)
                _conversationId.value = id
                repo.addMessage(Message(conversationId = id, role = "user", content = trimmed))

                val response = brain.handle(
                    BrainRequest(
                        text = trimmed,
                        conversationId = id,
                        language = settings.value.language,
                        userConfirmed = userConfirmed
                    ),
                    settings.value
                )
                _mode.value = response.mode
                _lastTrace.value = response.trace
                repo.addMessage(
                    Message(
                        conversationId = id,
                        role = "assistant",
                        content = response.text,
                        modelUsed = if (response.mode == AppMode.LOCAL_AI) "local" else "deterministic",
                        error = false
                    )
                )
                _input.value = ""
                _activity.value = CoreActivity.SPEAKING
            } catch (t: Throwable) {
                _error.value = t.message ?: "Request failed"
                _activity.value = CoreActivity.IDLE
            } finally {
                _sending.value = false
            }
        }
    }

    fun idle() {
        _activity.value = CoreActivity.IDLE
    }
}

class MemoryViewModel : ViewModel() {
    private val repo = ServiceLocator.memories
    private val _draft = MutableStateFlow("")
    val draft: StateFlow<String> = _draft.asStateFlow()

    val memories: StateFlow<List<MemoryItem>> = repo.memories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onDraftChange(value: String) { _draft.value = value }

    fun add() {
        val text = _draft.value.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            repo.propose(text)
            _draft.value = ""
        }
    }

    fun approve(id: Long) = viewModelScope.launch { repo.approve(id) }

    fun delete(item: MemoryItem) = viewModelScope.launch { repo.delete(item) }

    fun wipeAll() = viewModelScope.launch { repo.deleteAll() }
}

class HomeViewModel : ViewModel() {
    val tasks: StateFlow<List<TaskItem>> = ServiceLocator.tasks.tasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val notes: StateFlow<List<NoteItem>> = ServiceLocator.notes.notes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val memories: StateFlow<List<MemoryItem>> = ServiceLocator.memories.memories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val settings: StateFlow<MikasaSettings> = ServiceLocator.settings.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MikasaSettings())

    private val _recoveries = MutableStateFlow(0)
    val recoveries: StateFlow<Int> = _recoveries.asStateFlow()

    init {
        viewModelScope.launch { _recoveries.value = ServiceLocator.brain.pendingRecoveries() }
    }
}

class ToolsViewModel : ViewModel() {
    val tools = ServiceLocator.registry.all()
    val audit: StateFlow<List<ToolAudit>> = ServiceLocator.audit.recent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

class ProjectsViewModel : ViewModel() {
    val tasks: StateFlow<List<TaskItem>> = ServiceLocator.tasks.tasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val projects = ServiceLocator.tasks.projects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _draft = MutableStateFlow("")
    val draft: StateFlow<String> = _draft.asStateFlow()

    fun onDraftChange(value: String) { _draft.value = value }

    fun addTask() {
        val text = _draft.value.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            ServiceLocator.tasks.add(text)
            _draft.value = ""
        }
    }

    fun complete(id: Long) = viewModelScope.launch { ServiceLocator.tasks.complete(id) }
}

class SettingsViewModel : ViewModel() {
    private val store = ServiceLocator.settings
    val settings: StateFlow<MikasaSettings> = store.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MikasaSettings())

    fun setLanguage(value: String) = viewModelScope.launch { store.setLanguage(value) }
    fun setCloudEnabled(value: Boolean) = viewModelScope.launch { store.setCloudEnabled(value) }
    fun setCloudProvider(value: String) = viewModelScope.launch { store.setCloudProvider(value) }
    fun setCloudKeyConfigured(value: Boolean) = viewModelScope.launch { store.setCloudKeyConfigured(value) }
    fun setAllowMemoryInCloud(value: Boolean) = viewModelScope.launch { store.setAllowMemoryInCloud(value) }
}
