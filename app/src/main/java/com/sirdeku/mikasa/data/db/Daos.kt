package com.sirdeku.mikasa.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Insert suspend fun insert(conversation: Conversation): Long
    @Update suspend fun update(conversation: Conversation)
    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC") fun observeAll(): Flow<List<Conversation>>
    @Query("SELECT * FROM conversations WHERE id = :id") suspend fun byId(id: Long): Conversation?
}

@Dao
interface MessageDao {
    @Insert suspend fun insert(message: Message): Long
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY id ASC")
    fun observeFor(conversationId: Long): Flow<List<Message>>
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY id ASC")
    suspend fun forConversation(conversationId: Long): List<Message>
    @Query("SELECT * FROM messages ORDER BY id DESC LIMIT :limit") suspend fun recent(limit: Int): List<Message>
}

@Dao
interface MemoryDao {
    @Insert suspend fun insert(memory: MemoryItem): Long
    @Update suspend fun update(memory: MemoryItem)
    @Delete suspend fun delete(memory: MemoryItem)
    @Query("SELECT * FROM memories ORDER BY updatedAt DESC") fun observeAll(): Flow<List<MemoryItem>>
    @Query("SELECT * FROM memories WHERE approved = 1 ORDER BY updatedAt DESC") suspend fun approved(): List<MemoryItem>
    @Query("SELECT * FROM memories WHERE text LIKE '%' || :q || '%' ORDER BY updatedAt DESC") suspend fun search(q: String): List<MemoryItem>
    @Query("SELECT * FROM memories WHERE id = :id") suspend fun byId(id: Long): MemoryItem?
    @Query("DELETE FROM memories") suspend fun deleteAll()
}

@Dao
interface ProjectDao {
    @Insert suspend fun insert(project: Project): Long
    @Query("SELECT * FROM projects ORDER BY createdAt DESC") fun observeAll(): Flow<List<Project>>
}

@Dao
interface TaskDao {
    @Insert suspend fun insert(task: TaskItem): Long
    @Update suspend fun update(task: TaskItem)
    @Query("SELECT * FROM tasks ORDER BY state ASC, createdAt DESC") fun observeAll(): Flow<List<TaskItem>>
    @Query("SELECT * FROM tasks WHERE state = 'OPEN' ORDER BY createdAt DESC") suspend fun open(): List<TaskItem>
    @Query("SELECT * FROM tasks WHERE id = :id") suspend fun byId(id: Long): TaskItem?
}

@Dao
interface NoteDao {
    @Insert suspend fun insert(note: NoteItem): Long
    @Delete suspend fun delete(note: NoteItem)
    @Query("SELECT * FROM notes ORDER BY createdAt DESC") fun observeAll(): Flow<List<NoteItem>>
    @Query("SELECT * FROM notes WHERE title LIKE '%' || :q || '%' OR body LIKE '%' || :q || '%'") suspend fun search(q: String): List<NoteItem>
}

@Dao
interface ToolAuditDao {
    @Insert suspend fun insert(audit: ToolAudit): Long
    @Query("SELECT * FROM tool_audit ORDER BY createdAt DESC LIMIT 200") fun observeRecent(): Flow<List<ToolAudit>>
}

@Dao
interface ModelDao {
    @Insert suspend fun insert(model: ModelRecord): Long
    @Update suspend fun update(model: ModelRecord)
    @Query("SELECT * FROM models ORDER BY name ASC") fun observeAll(): Flow<List<ModelRecord>>
    @Query("SELECT * FROM models WHERE installed = 1 LIMIT 1") suspend fun installedModel(): ModelRecord?
}

@Dao
interface FileIndexDao {
    @Insert suspend fun insert(entry: FileIndexEntry): Long
    @Query("SELECT * FROM file_index ORDER BY indexedAt DESC") fun observeAll(): Flow<List<FileIndexEntry>>
}

@Dao
interface IntegrationDao {
    @Insert suspend fun insert(account: IntegrationAccount): Long
    @Query("SELECT * FROM integrations ORDER BY platform ASC") fun observeAll(): Flow<List<IntegrationAccount>>
}
