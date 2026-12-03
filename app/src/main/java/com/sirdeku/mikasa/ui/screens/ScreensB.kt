package com.sirdeku.mikasa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sirdeku.mikasa.ui.components.EmptyState
import com.sirdeku.mikasa.ui.components.GlassCard
import com.sirdeku.mikasa.ui.components.SectionTitle
import com.sirdeku.mikasa.ui.components.StatusChip
import com.sirdeku.mikasa.ui.theme.MikasaColors

@Composable
fun ToolsScreen() {
    val vm: ToolsViewModel = viewModel()
    val audit by vm.audit.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Tools", "${vm.tools.size} registered · every call is audited locally") }
        items(vm.tools) { tool ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(tool.name, fontSize = 14.sp, color = MikasaColors.NeonPurple)
                    Text(tool.description, fontSize = 12.sp, color = MikasaColors.TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip(tool.permission.name)
                        StatusChip(tool.inputSchema.keys.joinToString(), MikasaColors.Cyan)
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionTitle("Audit log", "Most recent tool calls")
        }
        if (audit.isEmpty()) {
            item { EmptyState("No tool calls yet", "The audit record fills as tools run.") }
        }
        items(audit) { entry ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("${entry.toolName} · ${entry.outcome}", fontSize = 13.sp, color = MikasaColors.TextPrimary)
                    Text(entry.argumentsRedacted.take(120), fontSize = 11.sp, color = MikasaColors.TextSecondary)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

private data class SkillInfo(val name: String, val description: String, val tools: String)

@Composable
fun SkillsScreen() {
    // Skills are compositions of registered tools; this list mirrors the registry.
    val skills = listOf(
        SkillInfo("Capture a thought", "Turns a spoken or typed thought into a stored note.", "note.create"),
        SkillInfo("Plan a task", "Creates a task or reminder from natural language.", "task.create"),
        SkillInfo("Teach a preference", "Proposes a long-term memory for approval.", "memory.propose"),
        SkillInfo("Find anything local", "Searches notes and approved memories together.", "search.local"),
        SkillInfo("Tell the time", "Reads the device clock, no network needed.", "time.now")
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Skills", "Multi-step capabilities built on registered tools") }
        items(skills) { skill ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(skill.name, fontSize = 15.sp, color = MikasaColors.TextPrimary)
                    Text(skill.description, fontSize = 12.sp, color = MikasaColors.TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusChip(skill.tools, MikasaColors.Cyan)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun ProjectsScreen() {
    val vm: ProjectsViewModel = viewModel()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        SectionTitle("Projects & tasks", "${tasks.count { it.state == "OPEN" }} open")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = vm::onDraftChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("नया काम", color = MikasaColors.TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MikasaColors.NeonPurple,
                    unfocusedBorderColor = MikasaColors.NeonPurpleDim,
                    focusedTextColor = MikasaColors.TextPrimary,
                    unfocusedTextColor = MikasaColors.TextPrimary
                )
            )
            Button(
                onClick = vm::addTask,
                colors = ButtonDefaults.buttonColors(containerColor = MikasaColors.NeonPurple, contentColor = Color.Black)
            ) { Text("Add") }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (tasks.isEmpty()) {
                item { EmptyState("No tasks", "Add one here, or say \"task: report bhejna hai\" in chat.") }
            }
            items(tasks) { task ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, fontSize = 14.sp, color = MikasaColors.TextPrimary)
                            Text(task.state, fontSize = 11.sp, color = MikasaColors.TextSecondary)
                        }
                        if (task.state == "OPEN") {
                            TextButton(onClick = { vm.complete(task.id) }) { Text("Done") }
                        } else {
                            StatusChip("Done", MikasaColors.Success)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilesScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Files", "Local document index") }
        item {
            EmptyState(
                title = "Indexing is not enabled in this build",
                message = "The file table, index entity and search hooks exist, but document import " +
                    "and OCR arrive with the File Intelligence module (Phase 4). Nothing is scanned " +
                    "or uploaded in the background."
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
