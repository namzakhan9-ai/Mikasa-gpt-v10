package com.sirdeku.mikasa.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class Conversation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val mode: String = "OFFLINE"
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val role: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val modelUsed: String = "deterministic",
    val error: Boolean = false
)

@Entity(tableName = "memories")
data class MemoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val type: String = "FACT",
    val approved: Boolean = false,
    val sourceMessageId: Long = 0,
    val version: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val goal: String = "",
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val projectId: Long = 0,
    val state: String = "OPEN",
    val lastConfirmedStep: Int = 0,
    val retryCount: Int = 0,
    val dueAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String = "",
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tool_audit")
data class ToolAudit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val toolName: String,
    val argumentsRedacted: String,
    val outcome: String,
    val permission: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "file_index")
data class FileIndexEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val path: String,
    val mimeType: String = "",
    val sizeBytes: Long = 0,
    val indexedAt: Long = System.currentTimeMillis(),
    val textCached: Boolean = false
)

@Entity(tableName = "models")
data class ModelRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantization: String = "",
    val filePath: String = "",
    val sizeBytes: Long = 0,
    val runtime: String = "none",
    val compatibility: String = "UNKNOWN",
    val installed: Boolean = false,
    val lastUsedAt: Long = 0
)

@Entity(tableName = "integrations")
data class IntegrationAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platform: String,
    val accountLabel: String = "",
    val scopes: String = "",
    val status: String = "NOT_CONNECTED",
    val tokenRef: String = ""
)
