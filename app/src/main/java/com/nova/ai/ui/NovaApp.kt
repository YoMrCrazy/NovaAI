package com.nova.ai.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(val fromUser: Boolean, val text: String)
data class HistoryItem(val time: String, val text: String)

enum class Tab(val label: String, val glyph: String) {
    CHAT("Chat", "💬"),
    ACTIVITY("Activity", "📡"),
    SETTINGS("Settings", "⚙️")
}

private const val WELCOME =
    "Hi, I'm NOVA AI. This is Phase 1: the interface only. I can't control your phone or " +
        "think yet. Phone control arrives in Phase 2, AI in Phase 3."

private fun timeNow(): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

@Composable
fun NovaApp() {
    var tab by remember { mutableStateOf(Tab.CHAT) }
    var agentActive by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf(ChatMessage(false, WELCOME)) }
    val history = remember { mutableStateListOf<HistoryItem>() }

    fun log(text: String) {
        history.add(0, HistoryItem(timeNow(), text))
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NovaBg, NovaBgDeep)))
            .systemBarsPadding()
            .imePadding()
    ) {
        Header()
        StatusBar(
            active = agentActive,
            onToggle = {
                agentActive = !agentActive
                log(if (agentActive) "Demo: agent switched ON (no engine yet)" else "Demo: agent switched OFF")
            },
            onStop = {
                agentActive = false
                log("STOP pressed")
            }
        )
        Box(Modifier.weight(1f)) {
            when (tab) {
                Tab.CHAT -> ChatTab(messages) { text ->
                    messages.add(ChatMessage(true, text))
                    messages.add(
                        ChatMessage(
                            false,
                            "Received. Phase 1 has no brain or phone control yet, so I did not do anything."
                        )
                    )
                    log("Chat message (not executed): $text")
                }
                Tab.ACTIVITY -> ActivityTab(history)
                Tab.SETTINGS -> SettingsTab()
            }
        }
        NavigationBar(containerColor = NovaSurface) {
            Tab.values().forEach { t ->
                NavigationBarItem(
                    selected = tab == t,
                    onClick = { tab = t },
                    icon = { Text(t.glyph, fontSize = 20.sp) },
                    label = { Text(t.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedTextColor = NovaBlue,
                        unselectedTextColor = NovaMuted,
                        indicatorColor = NovaSurfaceHigh
                    )
                )
            }
        }
    }
}

@Composable
private fun Header() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(
            "NOVA AI",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            style = androidx.compose.ui.text.TextStyle(
                brush = Brush.horizontalGradient(listOf(NovaPurple, NovaBlue))
            )
        )
        Text("Your Phone. Your Commands. Your AI.", color = NovaMuted, fontSize = 13.sp)
    }
}

@Composable
private fun StatusBar(active: Boolean, onToggle: () -> Unit, onStop: () -> Unit) {
    val accent = if (active) NovaOk else NovaMuted
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NovaSurface)
            .border(BorderStroke(1.dp, accent.copy(alpha = 0.5f)), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(accent))
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(if (active) "AGENT ACTIVE (demo)" else "Agent idle", fontWeight = FontWeight.Bold, color = accent)
            Text("No engine installed yet", fontSize = 11.sp, color = NovaMuted)
        }
        Button(
            onClick = onToggle,
            colors = ButtonDefaults.buttonColors(containerColor = NovaPurple),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp)
        ) { Text(if (active) "Pause" else "Start") }
        Spacer(Modifier.size(8.dp))
        Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(containerColor = NovaDanger),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp)
        ) { Text("STOP", fontWeight = FontWeight.Black) }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ChatTab(messages: List<ChatMessage>, onSend: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    var micNote by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m -> Bubble(m) }
        }
        if (micNote) {
            Text(
                "Voice control is not built yet (Phase 5).",
                color = NovaBlue, fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { micNote = true },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NovaSurfaceHigh),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                modifier = Modifier.size(48.dp)
            ) { Text("🎤", fontSize = 20.sp) }
            Spacer(Modifier.size(8.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Tell NOVA what to do…", color = NovaMuted) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = fieldColors(),
                maxLines = 4
            )
            Spacer(Modifier.size(8.dp))
            Button(
                onClick = {
                    val t = input.trim()
                    if (t.isNotEmpty()) {
                        onSend(t)
                        input = ""
                        micNote = false
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NovaBlue),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                modifier = Modifier.size(48.dp)
            ) { Text("➤", fontSize = 18.sp, color = Color.Black) }
        }
    }
}

@Composable
private fun Bubble(m: ChatMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (m.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (m.fromUser) Brush.horizontalGradient(listOf(NovaPurple, Color(0xFF5B6CFF)))
                    else Brush.horizontalGradient(listOf(NovaSurfaceHigh, NovaSurfaceHigh))
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) { Text(m.text, color = NovaText, fontSize = 15.sp) }
    }
}

@Composable
private fun ActivityTab(history: List<HistoryItem>) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Screen observation") }
        item {
            Card {
                Text("No screen captured.", color = NovaText)
                Text("Screen vision is planned for Phase 4.", color = NovaMuted, fontSize = 12.sp)
            }
        }
        item { SectionTitle("Permission status") }
        item {
            Card {
                PermRow("Accessibility service", "Not enabled (Phase 2)")
                PermRow("Screen capture", "Not requested (Phase 4)")
                PermRow("Microphone", "Not requested (Phase 5)")
            }
        }
        item { SectionTitle("Action history") }
        if (history.isEmpty()) {
            item { Card { Text("Nothing yet.", color = NovaMuted) } }
        } else {
            items(history) { h ->
                Card { Text("${h.time}  ${h.text}", color = NovaText, fontSize = 13.sp) }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsTab() {
    var provider by remember { mutableStateOf("Local only") }
    var key by remember { mutableStateOf("") }
    val providers = listOf("Local only", "Gemini", "Groq", "OpenRouter")

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("AI provider") }
        item {
            Card {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    providers.take(2).forEach { p -> ProviderChip(p, provider == p) { provider = p } }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    providers.drop(2).forEach { p -> ProviderChip(p, provider == p) { provider = p } }
                }
            }
        }
        item {
            Card {
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("API key") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors(),
                    singleLine = true
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Preview only: nothing is saved or sent anywhere in Phase 1. " +
                        "Phase 3 will store keys encrypted on this device.",
                    color = NovaMuted, fontSize = 12.sp
                )
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProviderChip(name: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(name) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NovaPurple,
            selectedLabelColor = Color.White,
            labelColor = NovaText
        )
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text.uppercase(), color = NovaBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NovaSurface)
            .padding(14.dp)
    ) { content() }
}

@Composable
private fun PermRow(name: String, status: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, color = NovaText, fontSize = 14.sp)
        Text(status, color = NovaDanger, fontSize = 12.sp)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NovaBlue,
    unfocusedBorderColor = NovaSurfaceHigh,
    focusedTextColor = NovaText,
    unfocusedTextColor = NovaText,
    cursorColor = NovaBlue,
    focusedLabelColor = NovaBlue,
    unfocusedLabelColor = NovaMuted
)
