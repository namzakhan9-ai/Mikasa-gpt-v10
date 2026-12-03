package com.sirdeku.mikasa.data.repo

import com.sirdeku.mikasa.data.db.Conversation
import com.sirdeku.mikasa.data.db.ConversationDao
import com.sirdeku.mikasa.data.db.MemoryDao
import com.sirdeku.mikasa.data.db.MemoryItem
import com.sirdeku.mikasa.data.db.Message
import com.sirdeku.mikasa.data.db.MessageDao
import com.sirdeku.mikasa.data.db.ModelDao
import com.sirdeku.mikasa.data.db.ModelRecord
import com.sirdeku.mikasa.data.db.NoteDao
import com.sirdeku.mikasa.data.db.NoteItem
import com.sirdeku.mikasa.data.db.ProjectDao
import com.sirdeku.mikasa.data.db.TaskDao
import com.sirdeku.mikasa.data.db.TaskItem
import com.sirdeku.mikasa.data.db.ToolAudit
import com.sirdeku.mikasa.data.db.ToolAuditDao
import kotlinx.coroutines.flow.Flow

class ConversationRepository(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao
) {
    fun conversations(): Flow<List<Conversation>> = conversationDao.observeAll()

    fun messages(conversationId: Long): Flow<List<Message>> = messageDao.observeFor(conversationId)

    suspend fun ensureConversation(id: Long, title: String): Long =
        if (id > 0L) id else conversationDao.insert(Conversation(title = title.take(60)))

    suspend fun addMessage(message: Message): Long = messageDao.insert(message)

    suspend fun history(conversationId: Long): List<Message> = messageDao.forConversation(conversationId)

    suspend fun recent(limit: Int): List<Message> = messageDao.recent(limit)
}

class MemoryRepository(private val dao: MemoryDao) {
    fun memories(): Flow<List<MemoryItem>> = dao.observeAll()

    suspend fun approved(): List<MemoryItem> = dao.approved()

    suspend fun search(query: String): List<MemoryItem> = dao.search(query)

    suspend fun propose(text: String, type: String = "FACT"): Long =
        dao.insert(MemoryItem(text = text, type = type, approved = false))

    suspend fun approve(id: Long) {
        dao.byId(id)?.let { dao.update(it.copy(approved = true, updatedAt = System.currentTimeMillis())) }
    }

    suspend fun edit(id: Long, text: String) {
        dao.byId(id)?.let {
            dao.update(it.copy(text = text, version = it.version + 1, updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun delete(item: MemoryItem) = dao.delete(item)

    suspend fun deleteAll() = dao.deleteAll()
}

class TaskRepository(private val dao: TaskDao, private val projectDao: ProjectDao) {
    fun tasks(): Flow<List<TaskItem>> = dao.observeAll()
    fun projects(): Flow<List<com.sirdeku.mikasa.data.db.Project>> = projectDao.observeAll()
    suspend fun add(title: String, projectId: Long = 0): Long = dao.insert(TaskItem(title = title, projectId = projectId))
    suspend fun complete(id: Long) {
        dao.byId(id)?.let { dao.update(it.copy(state = "DONE")) }
    }
    suspend fun openTasks(): List<TaskItem> = dao.open()
    suspend fun addProject(name: String, goal: String = ""): Long =
        projectDao.insert(com.sirdeku.mikasa.data.db.Project(name = name, goal = goal))
}

class NoteRepository(private val dao: NoteDao) {
    fun notes(): Flow<List<NoteItem>> = dao.observeAll()
    suspend fun add(title: String, body: String = "", tags: String = ""): Long =
        dao.insert(NoteItem(title = title, body = body, tags = tags))
    suspend fun search(query: String): List<NoteItem> = dao.search(query)
    suspend fun delete(note: NoteItem) = dao.delete(note)
}

class AuditRepository(private val dao: ToolAuditDao) {
    fun recent(): Flow<List<ToolAudit>> = dao.observeRecent()
    suspend fun record(toolName: String, argsRedacted: String, outcome: String, permission: String) =
        dao.insert(ToolAudit(toolName = toolName, argumentsRedacted = argsRedacted, outcome = outcome, permission = permission))
}

class ModelRepository(private val dao: ModelDao) {
    fun models(): Flow<List<ModelRecord>> = dao.observeAll()
    suspend fun installed(): ModelRecord? = dao.installedModel()
}
