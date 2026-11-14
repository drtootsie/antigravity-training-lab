package com.example.traininglab.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traininglab.data.AntigravityBridge
import com.example.traininglab.data.AthleticHealthTelemetry
import com.example.traininglab.data.DynamicFocusDirective
import com.example.traininglab.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

@Composable
fun HealthGoalsScreen() {
    val scope = rememberCoroutineScope()
    var telemetry by remember { mutableStateOf(AntigravityBridge.getLiveHealthTelemetry()) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Dynamic countdown to Post-Thanksgiving 10-Miler: Saturday, Nov 28, 2026 8:00 AM CST
    val daysToRace = remember {
        val raceCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 28, 8, 0, 0)
        }
        val diffMillis = raceCal.timeInMillis - System.currentTimeMillis()
        val days = TimeUnit.MILLISECONDS.toDays(diffMillis).coerceAtLeast(0)
        days.toInt()
    }

    var directive by remember {
        mutableStateOf(AntigravityBridge.computeDynamicFocus(telemetry, daysToRace))
    }

    var weeklyMilesDone by remember { mutableFloatStateOf(14.2f) }
    val weeklyMilesGoal = 18.0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
    ) {
        // 1. Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "⚡ HEALTH & GOALS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = VoltLime
                    )
                    Text(
                        text = "Vibram 10-Miler Blueprint • RingConn Telemetry",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Button(
                    onClick = {
                        scope.launch {
                            isRefreshing = true
                            delay(400)
                            telemetry = AntigravityBridge.getLiveHealthTelemetry()
                            directive = AntigravityBridge.computeDynamicFocus(telemetry, daysToRace)
                            isRefreshing = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isRefreshing) "SYNCING..." else "🔄 REFRESH",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRefreshing) CyberCyan else TextWhite
                    )
                }
            }
        }

        // 2. Primary Goal & Race Countdown Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VoltLime.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🦃 PRIMARY TARGET: 10-MILER",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = VoltLime
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF263300))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$daysToRace DAYS TO GO",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = VoltLime
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Post-Thanksgiving 10-Miler (Nov 28, 2026)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = "Target: Sub-1:35:00 (9:30 /mi | 6.32 mph) in Vibram FiveFingers",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = CyberCyan
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Weekly Volume Progression Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "WEEK 5 VOLUME PACING",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "${weeklyMilesDone} / ${weeklyMilesGoal} mi (${((weeklyMilesDone / weeklyMilesGoal) * 100).toInt()}%)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { (weeklyMilesDone / weeklyMilesGoal).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = VoltLime,
                        trackColor = Color(0xFF1E2412)
                    )
                }
            }
        }

        // 3. Dynamic Daily Focus Directive (Regularly Updating)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎯 TODAY'S DYNAMIC FOCUS",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0D242B))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = directive.statusBadge,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = directive.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = directive.primaryRecommendation,
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "KEY ACTION PROTOCOLS FOR TODAY:",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoltLime
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    directive.keyActionItems.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${idx + 1}. ",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VoltLime
                            )
                            Text(
                                text = item,
                                fontSize = 12.sp,
                                color = TextWhite,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF131720))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "CELIAC FUEL & HYDRATION:",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = HighEnergyOrange
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = directive.nutritionHydration,
                                fontSize = 11.sp,
                                color = TextWhite
                            )
                        }
                    }
                }
            }
        }

        // 4. RingConn Health & Recovery Telemetry
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💍 RINGCONN RECOVERY HUD",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = telemetry.lastUpdated,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Readiness Score Tile
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, VoltLime.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF12161A)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "READINESS",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                                Text(
                                    text = "${telemetry.readinessScore}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = VoltLime
                                )
                                Text(
                                    text = "/ 100 HIGH",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VoltLime
                                )
                            }
                        }

                        // Resting Heart Rate Tile
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, CardBorder, RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF12161A)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "RESTING HR",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                                Text(
                                    text = "${telemetry.restingHeartRate}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CyberCyan
                                )
                                Text(
                                    text = "BPM (BASELINE 54)",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        // HRV Tile
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, CardBorder, RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF12161A)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "HRV (rMSSD)",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                                Text(
                                    text = "${telemetry.hrvScore}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = HighEnergyOrange
                                )
                                Text(
                                    text = "MS (PARASYMP.)",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sleep Summary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF101318))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌙 Sleep Duration: ${telemetry.totalSleepFormatted}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextWhite
                        )
                        Text(
                            text = "Deep: ${telemetry.deepSleepPercent}% • REM: ${telemetry.remSleepPercent}%",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = CyberCyan
                        )
                    }
                }
            }
        }

        // 5. Benchmark Progression
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 SPEED & STRENGTH MILESTONES",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BenchmarkRow(
                        title = "Sub-8:00 Single Mile Convergence",
                        target = "8:11/mi Tempo (88% locked)",
                        status = "IN PROGRESS",
                        statusColor = VoltLime
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder, thickness = 0.5.dp)

                    BenchmarkRow(
                        title = "180+ SPM Cadence Turnover",
                        target = "180.7 spm sustained on 4-mile split",
                        status = "ACHIEVED ✓",
                        statusColor = CyberCyan
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder, thickness = 0.5.dp)

                    BenchmarkRow(
                        title = "Dan John 25 lb Alactic Waves",
                        target = "8 Waves (800+ swings) @ sub-115 bpm",
                        status = "ACHIEVED ✓",
                        statusColor = CyberCyan
                    )
                }
            }
        }
    }
}

@Composable
fun BenchmarkRow(
    title: String,
    target: String,
    status: String,
    statusColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Text(
                text = target,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = TextMuted
            )
        }

        Text(
            text = status,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            color = statusColor
        )
    }
}
