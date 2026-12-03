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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sirdeku.mikasa.braincore.model.CoreActivity
import com.sirdeku.mikasa.data.db.Message
import com.sirdeku.mikasa.ui.components.EmptyState
import com.sirdeku.mikasa.ui.components.GlassCard
import com.sirdeku.mikasa.ui.components.MikasaCore
import com.sirdeku.mikasa.ui.components.SectionTitle
import com.sirdeku.mikasa.ui.components.StatusChip
import com.sirdeku.mikasa.ui.components.modeLabel
import com.sirdeku.mikasa.ui.theme.MikasaColors



@Composable
fun HomeScreen(onOpenChat: () -> Unit) {
    val vm: HomeViewModel = viewModel()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val recoveries by vm.recoveries.collectAsStateWithLifecycle()

    val openTasks = tasks.filter { it.state == "OPEN" }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text("MIKASA GPT V1", fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, color = MikasaColors.Cyan)
                Spacer(modifier = Modifier.height(5.dp))
                Text("Assalamualaikum, Deku Sir.", fontSize = 23.sp,
                    fontWeight = FontWeight.Bold, color = MikasaColors.TextPrimary)
                Text("Your personal AI system is ready.", fontSize = 13.sp,
                    color = MikasaColors.TextSecondary)
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("MIKASA CORE", fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, color = MikasaColors.Cyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    MikasaCore(
                        mode = com.sirdeku.mikasa.braincore.model.AppMode.OFFLINE,
                        activity = CoreActivity.IDLE
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Device is in offline mode", fontSize = 13.sp,
                        color = MikasaColors.TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip("Offline")
                        StatusChip("Model not installed", MikasaColors.Danger)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Local AI model is not installed yet.",
                        fontSize = 11.sp, color = MikasaColors.TextSecondary)
                }
            }
        }

        item {
            Text("YOUR ACTIVITY", fontSize = 12.sp,
                fontWeight = FontWeight.Bold, color = MikasaColors.Cyan)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                StatCard("Tasks", openTasks.size.toString(), Modifier.weight(1f))
                StatCard("Notes", notes.size.toString(), Modifier.weight(1f))
                StatCard("Memories",
                    memories.count { it.approved }.toString(),
                    Modifier.weight(1f))
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("TODAY'S FOCUS", fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, color = MikasaColors.Cyan)
                    Spacer(modifier = Modifier.height(10.dp))
                    if (openTasks.isEmpty()) {
                        Text("No pending tasks. You're all caught up!",
                            fontSize = 13.sp, color = MikasaColors.TextSecondary)
                    } else {
                        openTasks.take(4).forEach { task ->
                            Text("•  ${task.title}", fontSize = 13.sp,
                                color = MikasaColors.TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                    if (recoveries > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("$recoveries interrupted item(s) recovered.",
                            fontSize = 12.sp, color = MikasaColors.Cyan)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onOpenChat,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MikasaColors.NeonPurple,
                    contentColor = Color.Black
                )
            ) {
                Text("OPEN MIKASA AI CHAT", fontSize = 15.sp,
                    fontWeight = FontWeight.Bold)
            }
        }

        item {
            Text("MIKASA · Built for your everyday tasks",
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                fontSize = 11.sp, color = MikasaColors.TextSecondary)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                color = MikasaColors.NeonPurple)
            Text(label, fontSize = 11.sp, color = MikasaColors.TextSecondary)
        }
    }
}

@Composable
fun ChatScreen() {
    val vm: ChatViewModel = viewModel()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val input by vm.input.collectAsStateWithLifecycle()
    val sending by vm.sending.collectAsStateWithLifecycle()
    val mode by vm.mode.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("AI Chat", "BrainCore · ${modeLabel(mode)}")
            if (sending) StatusChip("Thinking", MikasaColors.NeonPurple)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    EmptyState(
                        title = "कोई बातचीत नहीं",
                        message = "Try: \"note: कल का प्लान लिखो\", \"task: report bhejna hai\", " +
                            "\"remember that mujhe pizza pasand nahi\", \"time\" or \"search report\"."
                    )
                }
            }
            items(messages) { message -> MessageBubble(message) }
            if (error != null) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Error: $error", fontSize = 13.sp, color = MikasaColors.Danger)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = vm::onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("कुछ लिखें…", color = MikasaColors.TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MikasaColors.NeonPurple,
                    unfocusedBorderColor = MikasaColors.NeonPurpleDim,
                    focusedTextColor = MikasaColors.TextPrimary,
                    unfocusedTextColor = MikasaColors.TextPrimary
                )
            )
            Button(
                onClick = { vm.send() },
                enabled = !sending,
                colors = ButtonDefaults.buttonColors(containerColor = MikasaColors.NeonPurple, contentColor = Color.Black)
            ) {
                Text("Send")
            }
        }
    }
}

@Composable
private fun MessageBubble(message: Message) {
    val isUser = message.role == "user"
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(
                text = if (isUser) "You" else "MIKASA",
                fontSize = 11.sp,
                color = if (isUser) MikasaColors.Cyan else MikasaColors.NeonPurple
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(message.content, fontSize = 14.sp, color = MikasaColors.TextPrimary)
        }
    }
}

@Composable
fun BrainCoreScreen() {
    val vm: ChatViewModel = viewModel()
    val trace by vm.lastTrace.collectAsStateWithLifecycle()
    val mode by vm.mode.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("BrainCore", "Pipeline trace of the last request · ${modeLabel(mode)}") }
        if (trace.isEmpty()) {
            item { EmptyState("No request yet", "Send a message in AI Chat and the eleven-stage trace will appear here.") }
        }
        items(trace) { step ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(step.stage.uppercase(), fontSize = 10.sp, color = MikasaColors.Cyan)
                    Text(step.detail, fontSize = 13.sp, color = MikasaColors.TextPrimary)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun MemoryScreen() {
    val vm: MemoryViewModel = viewModel()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        SectionTitle("Memory", "Nothing is stored without your approval")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = vm::onDraftChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("नई याद जोड़ें", color = MikasaColors.TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MikasaColors.NeonPurple,
                    unfocusedBorderColor = MikasaColors.NeonPurpleDim,
                    focusedTextColor = MikasaColors.TextPrimary,
                    unfocusedTextColor = MikasaColors.TextPrimary
                )
            )
            Button(
                onClick = vm::add,
                colors = ButtonDefaults.buttonColors(containerColor = MikasaColors.NeonPurple, contentColor = Color.Black)
            ) { Text("Add") }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (memories.isEmpty()) {
                item { EmptyState("Memory is empty", "Say \"remember that mujhe chai pasand hai\" in chat, then approve it here.") }
            }
            items(memories) { item ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(item.text, fontSize = 14.sp, color = MikasaColors.TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusChip(
                                if (item.approved) "Approved" else "Pending",
                                if (item.approved) MikasaColors.Success else MikasaColors.Cyan
                            )
                            Text("v${item.version}", fontSize = 11.sp, color = MikasaColors.TextSecondary)
                            Spacer(modifier = Modifier.weight(1f))
                            if (!item.approved) {
                                TextButton(onClick = { vm.approve(item.id) }) { Text("Approve") }
                            }
                            TextButton(onClick = { vm.delete(item) }) {
                                Text("Delete", color = MikasaColors.Danger)
                            }
                        }
                    }
                }
            }
        }
    }
}
