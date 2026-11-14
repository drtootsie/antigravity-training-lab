package com.example.traininglab.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.example.traininglab.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun JumpRopeScreen() {
    val context = LocalContext.current
    var rpm by remember { mutableStateOf(140) }
    var workSeconds by remember { mutableStateOf(45) }
    var restSeconds by remember { mutableStateOf(15) }
    var totalRounds by remember { mutableStateOf(8) }

    var isRunning by remember { mutableStateOf(false) }
    var currentRound by remember { mutableStateOf(1) }
    var isWorking by remember { mutableStateOf(true) }
    var secondsLeft by remember { mutableStateOf(workSeconds) }
    var estimatedSkips by remember { mutableStateOf(0) }
    var hapticsEnabled by remember { mutableStateOf(true) }

    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    // Interval Timer Loop
    LaunchedEffect(isRunning, isWorking, currentRound) {
        if (!isRunning) return@LaunchedEffect

        secondsLeft = if (isWorking) workSeconds else restSeconds

        while (isActive && isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (isWorking) {
                estimatedSkips += (rpm / 60)
            }
        }

        if (isRunning && secondsLeft == 0) {
            // Haptic burst on interval switch
            if (hapticsEnabled) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(180)
                }
            }

            if (isWorking) {
                if (currentRound >= totalRounds) {
                    isRunning = false
                } else {
                    isWorking = false
                }
            } else {
                isWorking = true
                currentRound++
            }
        }
    }

    // Metronome Beat Loop (Pulses at exact RPM frequency during work period)
    LaunchedEffect(isRunning, isWorking, rpm, hapticsEnabled) {
        if (!isRunning || !isWorking || !hapticsEnabled) return@LaunchedEffect
        val beatIntervalMs = (60_000L / rpm)

        while (isActive && isRunning && isWorking) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(25, 120))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(25)
            }
            delay(beatIntervalMs)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Status Tag
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⚡ JUMP ROPE PACER",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = VoltLime,
                letterSpacing = 1.2.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (hapticsEnabled) "HAPTICS ON" else "HAPTICS OFF",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = if (hapticsEnabled) CyberCyan else TextMuted
                )
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = hapticsEnabled,
                    onCheckedChange = { hapticsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = VoltLime, checkedTrackColor = CardBorder)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Interval Ring / Status Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, if (isWorking) VoltLime else CyberCyan, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CardSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (!isRunning) "READY" else if (isWorking) "WORK 🔥" else "REST 💨",
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (!isRunning) TextMuted else if (isWorking) VoltLime else CyberCyan
                )

                Text(
                    text = String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = TextWhite
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "ROUND", fontSize = 11.sp, color = TextMuted)
                        Text(text = "$currentRound / $totalRounds", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "EST. SKIPS", fontSize = 11.sp, color = TextMuted)
                        Text(text = "$estimatedSkips", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VoltLime)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "TARGET RPM", fontSize = 11.sp, color = TextMuted)
                        Text(text = "$rpm", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // RPM Cadence Selector Pills
        Text(
            text = "TARGET CADENCE (RPM / METRONOME)",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = TextMuted,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(120, 130, 140, 150, 160).forEach { targetRpm ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (rpm == targetRpm) VoltLime else CardSurface)
                        .border(1.dp, if (rpm == targetRpm) VoltLime else CardBorder, RoundedCornerShape(6.dp))
                        .clickable { if (!isRunning) rpm = targetRpm }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$targetRpm",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (rpm == targetRpm) PitchBlack else TextWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interval Scheme Customizer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("WORK TIME", fontSize = 10.sp, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${workSeconds}s", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Row {
                            TextButton(onClick = { if (!isRunning && workSeconds > 15) workSeconds -= 5 }) { Text("-", color = VoltLime, fontSize = 20.sp) }
                            TextButton(onClick = { if (!isRunning) workSeconds += 5 }) { Text("+", color = VoltLime, fontSize = 20.sp) }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("REST TIME", fontSize = 10.sp, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${restSeconds}s", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Row {
                            TextButton(onClick = { if (!isRunning && restSeconds > 5) restSeconds -= 5 }) { Text("-", color = CyberCyan, fontSize = 20.sp) }
                            TextButton(onClick = { if (!isRunning) restSeconds += 5 }) { Text("+", color = CyberCyan, fontSize = 20.sp) }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (isRunning) {
                        isRunning = false
                    } else {
                        isRunning = true
                        isWorking = true
                        currentRound = 1
                        estimatedSkips = 0
                    }
                },
                modifier = Modifier.weight(2f).height(54.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) HighEnergyOrange else VoltLime,
                    contentColor = PitchBlack
                )
            ) {
                Text(
                    text = if (isRunning) "STOP SESSION" else "START WORKOUT",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = {
                    isRunning = false
                    currentRound = 1
                    isWorking = true
                    secondsLeft = workSeconds
                    estimatedSkips = 0
                },
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CardSurface,
                    contentColor = TextWhite
                )
            ) {
                Text("RESET", fontFamily = FontFamily.Monospace)
            }
        }
    }
}
