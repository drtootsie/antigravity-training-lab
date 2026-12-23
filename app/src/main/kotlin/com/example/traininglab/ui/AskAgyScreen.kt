package com.example.traininglab.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traininglab.data.AntigravityBridge
import com.example.traininglab.ui.theme.*
import kotlinx.coroutines.launch

data class ChatMessage(val sender: String, val text: String, val isUser: Boolean)

@Composable
fun AskAgyScreen(
    pendingPrompt: String? = null,
    onConsumedPendingPrompt: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("training_lab_prefs", Context.MODE_PRIVATE) }
    val backendUrl = prefs.getString("backend_url", "http://localhost:8000") ?: "http://localhost:8000"
    var prompt by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                sender = "ANTIGRAVITY COACH",
                text = "⚡ Live Coach connected. Ask for this week's plan, adapt today's session to readiness, or debrief your latest run.",
                isUser = false
            )
        )
    }

    LaunchedEffect(pendingPrompt) {
        if (!pendingPrompt.isNullOrBlank() && !isLoading) {
            val queryText = pendingPrompt.trim()
            onConsumedPendingPrompt()
            messages.add(ChatMessage("PAUL", queryText, isUser = true))
            isLoading = true
            val response = AntigravityBridge.askAntigravity(queryText, backendUrl)
            messages.add(ChatMessage("ANTIGRAVITY COACH", response, isUser = false))
            isLoading = false
        }
    }

    val quickQuestions = listOf(
        "Debrief latest run",
        "Show this week's plan",
        "Adapt today to readiness"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(16.dp)
    ) {
        Text(
            text = "⚡ ASK ANTIGRAVITY // TRAINING INTEL",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = VoltLime,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Message Feed
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (msg.isUser) CyberCyan else CardBorder,
                            RoundedCornerShape(8.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.isUser) DarkSurface else CardSurface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = msg.sender,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (msg.isUser) CyberCyan else VoltLime
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = msg.text,
                            fontSize = 13.sp,
                            color = TextWhite,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Suggestion Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickQuestions.forEach { chipText ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(CardSurface)
                        .border(1.dp, CardBorder, RoundedCornerShape(4.dp))
                        .clickable {
                            prompt = chipText
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = chipText,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask AGY training query...", color = TextMuted, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VoltLime,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    if (prompt.isNotBlank() && !isLoading) {
                        val queryText = prompt.trim()
                        messages.add(ChatMessage("PAUL", queryText, isUser = true))
                        prompt = ""
                        isLoading = true

                        scope.launch {
                            val response = AntigravityBridge.askAntigravity(queryText, backendUrl)
                            messages.add(ChatMessage("ANTIGRAVITY COACH", response, isUser = false))
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.height(52.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = PitchBlack
                ),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PitchBlack)
                } else {
                    Text("SEND", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
