package com.sirdeku.mikasa.ui.screens

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.os.StatFs
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sirdeku.mikasa.di.ServiceLocator
import com.sirdeku.mikasa.ui.components.EmptyState
import com.sirdeku.mikasa.ui.components.GlassCard
import com.sirdeku.mikasa.ui.components.SectionTitle
import com.sirdeku.mikasa.ui.components.StatusChip
import com.sirdeku.mikasa.ui.theme.MikasaColors
import java.util.Locale

@Composable
fun VoiceScreen() {
    val context = LocalContext.current
    val vm: ChatViewModel = viewModel()
    var transcript by remember { mutableStateOf("") }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status -> ttsReady = status == TextToSpeech.SUCCESS }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    val recognizer = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                transcript = spoken
                vm.send(spoken)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        SectionTitle("Voice", "Speech in and out, on the device")
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    if (transcript.isBlank()) "No speech captured yet." else "Heard: $transcript",
                    fontSize = 14.sp, color = MikasaColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(
                        if (ttsReady) "Speech output ready" else "Speech output unavailable",
                        if (ttsReady) MikasaColors.Success else MikasaColors.Danger
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "बोलिए…")
                }
                runCatching { recognizer.launch(intent) }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MikasaColors.NeonPurple, contentColor = Color.Black)
        ) { Text("Speak to MIKASA") }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = transcript,
            onValueChange = { transcript = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Transcript", color = MikasaColors.TextSecondary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MikasaColors.NeonPurple,
                unfocusedBorderColor = MikasaColors.NeonPurpleDim,
                focusedTextColor = MikasaColors.TextPrimary,
                unfocusedTextColor = MikasaColors.TextPrimary
            )
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { vm.send(transcript) },
                enabled = transcript.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MikasaColors.Cyan, contentColor = Color.Black)
            ) { Text("Send to BrainCore") }
            Button(
                onClick = { tts?.speak(transcript, TextToSpeech.QUEUE_FLUSH, null, "mikasa") },
                enabled = ttsReady && transcript.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MikasaColors.GlassStrong, contentColor = MikasaColors.TextPrimary)
            ) { Text("Speak it") }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Speech recognition uses the device's installed recogniser. It may require a network " +
                "connection depending on the engine installed on your phone.",
            fontSize = 11.sp, color = MikasaColors.TextSecondary
        )
    }
}

@Composable
fun ModelManagerScreen() {
    val context = LocalContext.current
    var ramMb by remember { mutableStateOf(0L) }
    var freeStorageMb by remember { mutableStateOf(0L) }
    var totalStorageMb by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        ramMb = info.totalMem / (1024 * 1024)
        val stat = StatFs(Environment.getDataDirectory().path)
        freeStorageMb = stat.availableBytes / (1024 * 1024)
        totalStorageMb = stat.totalBytes / (1024 * 1024)
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Model Manager", "Local models and device capability") }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("This device", fontSize = 13.sp, color = MikasaColors.TextSecondary)
                    Text("RAM: ${ramMb / 1024} GB total", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                    Text(
                        "Storage: ${freeStorageMb / 1024} GB free of ${totalStorageMb / 1024} GB",
                        fontSize = 14.sp, color = MikasaColors.TextPrimary
                    )
                }
            }
        }
        item {
            EmptyState(
                title = "No model runtime bundled in this build",
                message = "v1 ships BrainCore with deterministic logic only: notes, tasks, memory, " +
                    "search, time and settings all work offline. Installing a local model requires " +
                    "the Phase 3 runtime (MediaPipe/LiteRT or llama.cpp) — until that exists, MIKASA " +
                    "will not pretend a model is loaded."
            )
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Download rules once runtime ships", fontSize = 13.sp, color = MikasaColors.Cyan)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Free storage must exceed model size plus a buffer before download\n" +
                            "• Downloads are resumable and checksum-verified\n" +
                            "• A memory probe runs before load; refusal is explained, never silent",
                        fontSize = 12.sp, color = MikasaColors.TextSecondary
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun SettingsScreen() {
    val vm: SettingsViewModel = viewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Settings", "MIKASA GPT V1 · v1.0") }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Language", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.setLanguage("hi") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (settings.language == "hi") MikasaColors.NeonPurple else MikasaColors.GlassStrong,
                                contentColor = if (settings.language == "hi") Color.Black else MikasaColors.TextPrimary
                            )
                        ) { Text("हिंदी") }
                        Button(
                            onClick = { vm.setLanguage("en") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (settings.language == "en") MikasaColors.NeonPurple else MikasaColors.GlassStrong,
                                contentColor = if (settings.language == "en") Color.Black else MikasaColors.TextPrimary
                            )
                        ) { Text("English") }
                    }
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cloud AI", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                        Text(
                            "Off by default. The cloud module is not implemented in this build, so " +
                                "nothing is ever sent off the device.",
                            fontSize = 11.sp, color = MikasaColors.TextSecondary
                        )
                    }
                    Switch(checked = settings.cloudEnabled, onCheckedChange = { vm.setCloudEnabled(it) })
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Build", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                    Text("BrainCore deterministic · no model installed", fontSize = 11.sp, color = MikasaColors.TextSecondary)
                    Text("Package com.sirdeku.mikasa · minSdk 24 · targetSdk 31", fontSize = 11.sp, color = MikasaColors.TextSecondary)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun PrivacyScreen() {
    val context = LocalContext.current
    val vm: MemoryViewModel = viewModel()
    val memories by vm.memories.collectAsStateWithLifecycle()
    var confirmWipe by remember { mutableStateOf(false) }

    val audioGranted = remember {
        context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Privacy & permissions", "Everything stays on this device") }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Permissions", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip(
                            if (audioGranted) "Microphone granted" else "Microphone not granted",
                            if (audioGranted) MikasaColors.Success else MikasaColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "No other permission is requested. There is no background upload, no analytics " +
                            "and no account.",
                        fontSize = 11.sp, color = MikasaColors.TextSecondary
                    )
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Outbound data", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                    Text(
                        "0 requests. Cloud mode is not implemented, so no memory or file has left this device.",
                        fontSize = 11.sp, color = MikasaColors.TextSecondary
                    )
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Stored memories", fontSize = 14.sp, color = MikasaColors.TextPrimary)
                        Text("${memories.size} item(s)", fontSize = 11.sp, color = MikasaColors.TextSecondary)
                    }
                    TextButton(onClick = { confirmWipe = true }) {
                        Text("Delete all", color = MikasaColors.Danger)
                    }
                }
            }
        }
        item {
            Text(
                "Deleting memories is permanent. Conversations, notes and tasks are not touched.",
                fontSize = 11.sp, color = MikasaColors.TextSecondary
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Delete all memories?") },
            text = { Text("${memories.size} memor(ies) will be removed permanently. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.wipeAll()
                    confirmWipe = false
                }) { Text("Delete", color = MikasaColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { Text("Cancel") }
            },
            containerColor = MikasaColors.Surface,
            titleContentColor = MikasaColors.TextPrimary,
            textContentColor = MikasaColors.TextSecondary
        )
    }
}
