package com.example.traininglab.ui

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traininglab.data.AntigravityBridge
import com.example.traininglab.ui.theme.*
import kotlinx.coroutines.launch

data class TrackPreset(
    val id: String,
    val name: String,
    val description: String,
    val totalVolume: String,
    val repeats: Int,
    val distanceMeters: Int,
    val targetSplit: String,
    val restDuration: String
)

@Composable
fun TrackArchitectScreen() {
    val scope = rememberCoroutineScope()
    var selectedPreset by remember { mutableStateOf("8x400") }
    var pushStatus by remember { mutableStateOf<String?>(null) }
    var isPushing by remember { mutableStateOf(false) }

    val presets = remember {
        listOf(
            TrackPreset(
                id = "8x400",
                name = "8 × 400m Speed Repeats",
                description = "Classic VO2 max sharpening session on the track.",
                totalVolume = "3,200m (2.0 miles) + warmup",
                repeats = 8,
                distanceMeters = 400,
                targetSplit = "74s (4:58/mi pace)",
                restDuration = "60s easy jog"
            ),
            TrackPreset(
                id = "5x1000",
                name = "5 × 1,000m Cruise Intervals",
                description = "Lactate threshold builder with disciplined pacing.",
                totalVolume = "5,000m (3.1 miles) + warmup",
                repeats = 5,
                distanceMeters = 1000,
                targetSplit = "3:30 (5:38/mi pace)",
                restDuration = "90s walking recovery"
            ),
            TrackPreset(
                id = "3x1600",
                name = "3 × 1,600m Mile Repeats",
                description = "Aerobic threshold anchor for 5k/10k race readiness.",
                totalVolume = "4,800m (3.0 miles) + warmup",
                repeats = 3,
                distanceMeters = 1600,
                targetSplit = "5:42 (5:42/mi pace)",
                restDuration = "120s jog recovery"
            ),
            TrackPreset(
                id = "ladder",
                name = "Pyramid Ladder: 400-800-1200-800-400",
                description = "Pacing gears test with progressive distance & kick finish.",
                totalVolume = "3,600m + warmup",
                repeats = 5,
                distanceMeters = 800,
                targetSplit = "Ascending / Descending paces",
                restDuration = "75s jog"
            )
        )
    }

    val currentWorkout = presets.firstOrNull { it.id == selectedPreset } ?: presets.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(16.dp)
    ) {
        Text(
            text = "⚡ TRACK WORKOUT ARCHITECT",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CyberCyan,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Workout Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentWorkout.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(VoltLime.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = currentWorkout.totalVolume,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = VoltLime,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentWorkout.description,
                    fontSize = 13.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = CardBorder)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("TARGET SPLIT", fontSize = 10.sp, color = TextMuted)
                        Text(currentWorkout.targetSplit, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                    }
                    Column {
                        Text("RECOVERY", fontSize = 10.sp, color = TextMuted)
                        Text(currentWorkout.restDuration, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                    Column {
                        Text("TOTAL REPS", fontSize = 10.sp, color = TextMuted)
                        Text("${currentWorkout.repeats} intervals", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VoltLime)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Preset selector list
        Text(
            text = "PRESET WORKOUT PROTOCOLS",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(presets) { preset ->
                val isSelected = preset.id == selectedPreset
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CardSurface else DarkSurface)
                        .border(
                            1.dp,
                            if (isSelected) CyberCyan else CardBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedPreset = preset.id }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) TextWhite else TextMuted
                            )
                            Text(
                                text = "Split: ${preset.targetSplit} • Rest: ${preset.restDuration}",
                                fontSize = 12.sp,
                                color = if (isSelected) CyberCyan else TextMuted.copy(alpha = 0.7f)
                            )
                        }
                        if (isSelected) {
                            Text(
                                text = "SELECTED ✓",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }
                    }
                }
            }
        }

        // Push Feedback
        if (pushStatus != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(VoltLime.copy(alpha = 0.2f))
                    .border(1.dp, VoltLime, RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = pushStatus!!,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = VoltLime,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 1-Tap Garmin Watch Push Button
        Button(
            onClick = {
                scope.launch {
                    isPushing = true
                    val success = AntigravityBridge.pushWorkoutToGarminQueue(
                        workoutTitle = currentWorkout.name,
                        details = "Structure: ${currentWorkout.repeats}x ${currentWorkout.distanceMeters}m @ ${currentWorkout.targetSplit}, Rest: ${currentWorkout.restDuration}"
                    )
                    isPushing = false
                    pushStatus = if (success) {
                        "✅ Dispatched to Garmin Watch via Antigravity Bus!"
                    } else {
                        "⚠️ Dispatched locally: Queued for Garmin Connect Sync."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberCyan,
                contentColor = PitchBlack
            ),
            enabled = !isPushing
        ) {
            if (isPushing) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PitchBlack)
            } else {
                Text(
                    text = "📡 PUSH WORKOUT TO GARMIN WATCH",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
