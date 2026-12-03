package com.sirdeku.mikasa.braincore.tools

import com.sirdeku.mikasa.braincore.model.ToolPermission
import com.sirdeku.mikasa.braincore.model.ToolResult
import com.sirdeku.mikasa.braincore.model.ToolStatus

/**
 * Every tool declares the eight fields required by the specification:
 * name, description, input schema, permission requirement, handler,
 * output format, error behaviour and an audit record (written by the registry).
 */
interface MikasaTool {
    val name: String
    val description: String
    val inputSchema: Map<String, String>
    val permission: ToolPermission
    suspend fun execute(args: Map<String, String>): ToolResult
}

class ToolRegistry(
    private val audit: suspend (toolName: String, args: String, outcome: String, permission: String) -> Unit
) {
    private val tools = linkedMapOf<String, MikasaTool>()

    fun register(tool: MikasaTool) {
        tools[tool.name] = tool
    }

    fun registerAll(vararg list: MikasaTool) = list.forEach { register(it) }

    fun all(): List<MikasaTool> = tools.values.toList()

    fun get(name: String): MikasaTool? = tools[name]

    fun has(name: String): Boolean = tools.containsKey(name)

    suspend fun execute(name: String, args: Map<String, String>, userConfirmed: Boolean): ToolResult {
        val tool = tools[name]
            ?: return ToolResult(ToolStatus.FAILED, "Unknown tool: $name")

        val missing = tool.inputSchema.keys.filter { it != "optional" && !args.containsKey(it) }
        if (missing.isNotEmpty()) {
            val result = ToolResult(ToolStatus.FAILED, "Missing input: ${missing.joinToString()}")
            audit(name, args.toString(), "INVALID_INPUT", tool.permission.name)
            return result
        }

        if (tool.permission == ToolPermission.USER_CONFIRMATION && !userConfirmed) {
            audit(name, args.toString(), "NEEDS_PERMISSION", tool.permission.name)
            return ToolResult(ToolStatus.NEEDS_PERMISSION, "Confirmation required for ${tool.name}")
        }

        val result = try {
            tool.execute(args)
        } catch (t: Throwable) {
            ToolResult(ToolStatus.FAILED, t.message ?: "Tool failed")
        }
        audit(name, args.toString(), result.status.name, tool.permission.name)
        return result
    }
}
