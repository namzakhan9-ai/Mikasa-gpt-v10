package com.sirdeku.mikasa.braincore.tools

import com.sirdeku.mikasa.braincore.model.ToolPermission
import com.sirdeku.mikasa.braincore.model.ToolResult
import com.sirdeku.mikasa.braincore.model.ToolStatus
import com.sirdeku.mikasa.data.repo.MemoryRepository
import com.sirdeku.mikasa.data.repo.NoteRepository
import com.sirdeku.mikasa.data.repo.TaskRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CreateNoteTool(private val notes: NoteRepository) : MikasaTool {
    override val name = "note.create"
    override val description = "Saves a note locally on the device."
    override val inputSchema = mapOf("text" to "string")
    override val permission = ToolPermission.NONE

    override suspend fun execute(args: Map<String, String>): ToolResult {
        val text = args["text"].orEmpty().trim()
        if (text.isEmpty()) return ToolResult(ToolStatus.FAILED, "Empty note")
        val id = notes.add(title = text.take(60), body = text)
        return ToolResult(ToolStatus.SUCCESS, "Note saved", mapOf("id" to id.toString()))
    }
}

class CreateTaskTool(private val tasks: TaskRepository) : MikasaTool {
    override val name = "task.create"
    override val description = "Creates a task or reminder on the device."
    override val inputSchema = mapOf("text" to "string")
    override val permission = ToolPermission.NONE

    override suspend fun execute(args: Map<String, String>): ToolResult {
        val text = args["text"].orEmpty().trim()
        if (text.isEmpty()) return ToolResult(ToolStatus.FAILED, "Empty task")
        val id = tasks.add(text)
        return ToolResult(ToolStatus.SUCCESS, "Task created", mapOf("id" to id.toString()))
    }
}

class ProposeMemoryTool(private val memories: MemoryRepository) : MikasaTool {
    override val name = "memory.propose"
    override val description = "Proposes a long-term memory for the user to approve."
    override val inputSchema = mapOf("text" to "string")
    override val permission = ToolPermission.NONE

    override suspend fun execute(args: Map<String, String>): ToolResult {
        val text = args["text"].orEmpty().trim()
        if (text.isEmpty()) return ToolResult(ToolStatus.FAILED, "Empty memory")
        val id = memories.propose(text)
        return ToolResult(ToolStatus.SUCCESS, "Memory proposed", mapOf("id" to id.toString()))
    }
}

class SearchTool(
    private val notes: NoteRepository,
    private val memories: MemoryRepository
) : MikasaTool {
    override val name = "search.local"
    override val description = "Searches local notes and memories."
    override val inputSchema = mapOf("query" to "string")
    override val permission = ToolPermission.NONE

    override suspend fun execute(args: Map<String, String>): ToolResult {
        val q = args["query"].orEmpty().trim()
        if (q.isEmpty()) return ToolResult(ToolStatus.FAILED, "Empty query")
        val noteHits = notes.search(q)
        val memoryHits = memories.search(q)
        return ToolResult(
            ToolStatus.SUCCESS,
            "Found ${noteHits.size} notes and ${memoryHits.size} memories",
            mapOf(
                "notes" to noteHits.joinToString(" | ") { it.title },
                "memories" to memoryHits.joinToString(" | ") { it.text }
            )
        )
    }
}

class TimeTool : MikasaTool {
    override val name = "time.now"
    override val description = "Returns the current date and time from the device clock."
    override val inputSchema = mapOf("optional" to "none")
    override val permission = ToolPermission.NONE

    override suspend fun execute(args: Map<String, String>): ToolResult {
        val now = Date()
        val fmt = SimpleDateFormat("EEEE, d MMMM yyyy, HH:mm", Locale("hi", "IN"))
        return ToolResult(ToolStatus.SUCCESS, fmt.format(now), mapOf("iso" to now.time.toString()))
    }
}
