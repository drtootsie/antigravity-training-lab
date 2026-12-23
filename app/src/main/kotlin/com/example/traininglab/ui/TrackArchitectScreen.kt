package com.example.traininglab.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("training_lab_prefs", Context.MODE_PRIVATE) }
    val backendUrl = prefs.getString("backend_url", "http://localhost:8000") ?: "http://localhost:8000"

    var pacerActive by remember { mutableStateOf(false) }
    var pacerCadenceSpm by remember { mutableStateOf(180) }
    var pacerRep by remember { mutableStateOf(1) }
    var pacerIsRest by remember { mutableStateOf(false) }
    var pacerElapsedSec by remember { mutableStateOf(0) }

    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    LaunchedEffect(pacerActive, pacerIsRest, pacerRep) {
        if (!pacerActive) return@LaunchedEffect
        pacerElapsedSec = 0
        while (isActive && pacerActive) {
            delay(1000L)
            pacerElapsedSec++
            if (pacerIsRest && pacerElapsedSec >= 90) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(180)
                }
                pacerIsRest = false
                pacerRep++
                pacerElapsedSec = 0
            }
        }
    }

    LaunchedEffect(pacerActive, pacerIsRest, pacerCadenceSpm) {
        if (!pacerActive || pacerIsRest) return@LaunchedEffect
        val beatIntervalMs = 60_000L / pacerCadenceSpm.coerceAtLeast(120)
        while (isActive && pacerActive && !pacerIsRest) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(25, 130))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(25)
            }
            delay(beatIntervalMs)
        }
    }
    var selectedPreset by remember { mutableStateOf("8x400") }
    var useCustom by remember { mutableStateOf(false) }
    var customTitle by remember { mutableStateOf("6 × 600m + KB Waves") }
    var customRepeats by remember { mutableStateOf("6") }
    var customDistance by remember { mutableStateOf("600") }
    var customSplit by remember { mutableStateOf("1:54 (5:05/mi)") }
    var customRest by remember { mutableStateOf("75s jog + 4x15 KB swings") }
    var includeTendonFinisher by remember { mutableStateOf(true) }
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

    val activeWorkout = if (useCustom) {
        val reps = customRepeats.toIntOrNull()?.coerceIn(1, 30) ?: 6
        val dist = customDistance.toIntOrNull()?.coerceIn(50, 5000) ?: 600
        val finisherSuffix = if (includeTendonFinisher) " + 2x15 Tendon Armor" else ""
        TrackPreset(
            id = "custom",
            name = customTitle.ifBlank { "Custom Interval Circuit" },
            description = "Custom interval & circuit session$finisherSuffix",
            totalVolume = "${reps * dist}m + warmup",
            repeats = reps,
            distanceMeters = dist,
            targetSplit = customSplit,
            restDuration = customRest
        )
    } else {
        presets.firstOrNull { it.id == selectedPreset } ?: presets.first()
    }
    val currentWorkout = activeWorkout

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⚡ TRACK & CIRCUIT ARCHITECT",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CyberCyan,
                letterSpacing = 1.2.sp
            )
            TextButton(onClick = { useCustom = !useCustom }) {
                Text(
                    text = if (useCustom) "PRESETS" else "+ CUSTOM BUILDER",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VoltLime
                )
            }
        }

        if (useCustom) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .border(1.dp, VoltLime.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Workout Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customRepeats,
                            onValueChange = { customRepeats = it },
                            label = { Text("Reps") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customDistance,
                            onValueChange = { customDistance = it },
                            label = { Text("Meters") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customSplit,
                            onValueChange = { customSplit = it },
                            label = { Text("Target Split") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customRest,
                            onValueChange = { customRest = it },
                            label = { Text("Rest / Circuit") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeTendonFinisher, onCheckedChange = { includeTendonFinisher = it })
                        Text("Include 2×15 Tendon Armor Finisher", fontSize = 12.sp, color = TextWhite)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Workout Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pacerActive) {
                            if (pacerIsRest) "⏱️ REST • ${pacerElapsedSec}s / 90s" else "🏃 PACER ON • $pacerCadenceSpm SPM • REP $pacerRep/${currentWorkout.repeats}"
                        } else {
                            "🏃 180 SPM HAPTIC PACER"
                        },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (pacerActive) VoltLime else CyberCyan
                    )
                    Text(
                        text = String.format(Locale.US, "%02d:%02d", pacerElapsedSec / 60, pacerElapsedSec % 60),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(176, 180, 182, 186).forEach { spm ->
                        val active = pacerCadenceSpm == spm
                        OutlinedButton(
                            onClick = { pacerCadenceSpm = spm },
                            modifier = Modifier.weight(1f).height(34.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "$spm",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) VoltLime else TextMuted
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (!pacerActive) {
                                pacerRep = 1
                                pacerIsRest = false
                                pacerActive = true
                            } else if (!pacerIsRest) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    vibrator?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
                                } else {
                                    @Suppress("DEPRECATION")
                                    vibrator?.vibrate(180)
                                }
                                if (pacerRep >= currentWorkout.repeats) {
                                    pacerActive = false
                                } else {
                                    pacerIsRest = true
                                }
                            } else {
                                pacerIsRest = false
                                pacerRep++
                            }
                        },
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pacerActive) HighEnergyOrange else VoltLime,
                            contentColor = PitchBlack
                        )
                    ) {
                        Text(
                            text = if (!pacerActive) "START" else if (!pacerIsRest) "LAP/REST" else "GO REP",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (pacerActive) {
                        TextButton(
                            onClick = { pacerActive = false; pacerIsRest = false },
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text("STOP", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = TextMuted)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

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

        // Save to Planner + 1-Tap Garmin Watch Push Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        isPushing = true
                        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                        val saved = AntigravityBridge.createPlannedWorkout(
                            date = today,
                            title = currentWorkout.name,
                            modality = "track",
                            intensity = "high",
                            durationMin = 50,
                            notes = "${currentWorkout.repeats}x${currentWorkout.distanceMeters}m @ ${currentWorkout.targetSplit} (${currentWorkout.restDuration})",
                            baseUrl = backendUrl
                        )
                        isPushing = false
                        pushStatus = if (saved) {
                            "📅 Saved '${currentWorkout.name}' to today's /api/plan!"
                        } else {
                            "⚠️ Backend offline — unable to save to /api/plan."
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(8.dp),
                enabled = !isPushing
            ) {
                Text(
                    text = "📅 SAVE PLAN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = VoltLime
                )
            }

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
                    .weight(1.3f)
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
                        text = "📡 PUSH GARMIN",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
