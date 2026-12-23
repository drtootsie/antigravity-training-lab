package com.example.traininglab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traininglab.ui.AskAgyScreen
import com.example.traininglab.ui.HealthGoalsScreen
import com.example.traininglab.ui.JumpRopeScreen
import com.example.traininglab.ui.TrackArchitectScreen
import com.example.traininglab.ui.theme.PitchBlack
import com.example.traininglab.ui.theme.TrainingLabTheme
import com.example.traininglab.ui.theme.VoltLime
import com.example.traininglab.util.DeviceUsageTracker

enum class TrainingTab {
    JUMP_ROPE,
    TRACK_ARCHITECT,
    GOALS_HEALTH,
    ASK_AGY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DeviceUsageTracker.initSession(this)
        setContent {
            TrainingLabTheme {
                var currentTab by remember { mutableStateOf(TrainingTab.GOALS_HEALTH) }
                var pendingAgyPrompt by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(currentTab) {
                    DeviceUsageTracker.logScreen(this@MainActivity, "Tab_${currentTab.name}")
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = PitchBlack,
                            tonalElevation = 0.dp
                        ) {
                            NavigationBarItem(
                                selected = currentTab == TrainingTab.GOALS_HEALTH,
                                onClick = { currentTab = TrainingTab.GOALS_HEALTH },
                                label = { Text("GOALS", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                icon = { Text("🎯", fontSize = 18.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = VoltLime,
                                    selectedIconColor = VoltLime,
                                    indicatorColor = Color(0xFF1E2412)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == TrainingTab.JUMP_ROPE,
                                onClick = { currentTab = TrainingTab.JUMP_ROPE },
                                label = { Text("JUMP ROPE", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                icon = { Text("⚡", fontSize = 18.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = VoltLime,
                                    selectedIconColor = VoltLime,
                                    indicatorColor = Color(0xFF1E2412)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == TrainingTab.TRACK_ARCHITECT,
                                onClick = { currentTab = TrainingTab.TRACK_ARCHITECT },
                                label = { Text("TRACK", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                icon = { Text("🏃", fontSize = 18.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = VoltLime,
                                    selectedIconColor = VoltLime,
                                    indicatorColor = Color(0xFF1E2412)
                                )
                            )

                            NavigationBarItem(
                                selected = currentTab == TrainingTab.ASK_AGY,
                                onClick = { currentTab = TrainingTab.ASK_AGY },
                                label = { Text("ASK AGY", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                icon = { Text("🧠", fontSize = 18.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = VoltLime,
                                    selectedIconColor = VoltLime,
                                    indicatorColor = Color(0xFF1E2412)
                                )
                            )
                        }
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .background(PitchBlack)
                    ) {
                        when (currentTab) {
                            TrainingTab.GOALS_HEALTH -> HealthGoalsScreen(
                                onAskAgyDebrief = { debriefQuery ->
                                    pendingAgyPrompt = debriefQuery
                                    currentTab = TrainingTab.ASK_AGY
                                }
                            )
                            TrainingTab.JUMP_ROPE -> JumpRopeScreen()
                            TrainingTab.TRACK_ARCHITECT -> TrackArchitectScreen()
                            TrainingTab.ASK_AGY -> AskAgyScreen(
                                pendingPrompt = pendingAgyPrompt,
                                onConsumedPendingPrompt = { pendingAgyPrompt = null }
                            )
                        }
                    }
                }
            }
        }
    }
}
