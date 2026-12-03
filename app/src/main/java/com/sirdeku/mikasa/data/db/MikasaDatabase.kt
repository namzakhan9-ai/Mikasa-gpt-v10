package com.sirdeku.mikasa.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Conversation::class, Message::class, MemoryItem::class, Project::class,
        TaskItem::class, NoteItem::class, ToolAudit::class, FileIndexEntry::class,
        ModelRecord::class, IntegrationAccount::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MikasaDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun memoryDao(): MemoryDao
    abstract fun projectDao(): ProjectDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun toolAuditDao(): ToolAuditDao
    abstract fun modelDao(): ModelDao
    abstract fun fileIndexDao(): FileIndexDao
    abstract fun integrationDao(): IntegrationDao

    companion object {
        @Volatile private var instance: MikasaDatabase? = null

        fun get(context: Context): MikasaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MikasaDatabase::class.java,
                "mikasa.db"
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
