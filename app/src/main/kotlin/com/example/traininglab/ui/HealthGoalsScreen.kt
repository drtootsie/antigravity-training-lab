package com.example.traininglab.ui

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traininglab.data.AntigravityBridge
import com.example.traininglab.data.AthleticHealthTelemetry
import com.example.traininglab.data.DeepAnalysisSnapshot
import com.example.traininglab.data.DynamicFocusDirective
import com.example.traininglab.data.PlannedWorkoutItem
import com.example.traininglab.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun HealthGoalsScreen(onAskAgyDebrief: (String) -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("training_lab_prefs", Context.MODE_PRIVATE) }

    var goalTitle by remember {
        mutableStateOf(prefs.getString("goal_title", "Spring 2027 Half Marathon") ?: "Spring 2027 Half Marathon")
    }
    var goalDateStr by remember {
        mutableStateOf(prefs.getString("goal_date", "2027-04-18") ?: "2027-04-18")
    }
    var backendUrl by remember {
        mutableStateOf(prefs.getString("backend_url", "http://localhost:8000") ?: "http://localhost:8000")
    }
    var showGoalEditor by remember { mutableStateOf(false) }

    var telemetry by remember { mutableStateOf(AntigravityBridge.getLiveHealthTelemetry()) }
    var deepAnalysis by remember { mutableStateOf(DeepAnalysisSnapshot()) }
    var plannedWorkouts by remember { mutableStateOf<List<PlannedWorkoutItem>>(emptyList()) }
    var actionFeedback by remember { mutableStateOf<String?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val daysToRace = remember(goalDateStr) {
        val parsed = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(goalDateStr)
        }.getOrNull()
        val targetMillis = parsed?.time ?: Calendar.getInstance().apply {
            set(2027, Calendar.APRIL, 18, 8, 0, 0)
        }.timeInMillis
        val diffMillis = targetMillis - System.currentTimeMillis()
        TimeUnit.MILLISECONDS.toDays(diffMillis).coerceAtLeast(0).toInt()
    }

    var directive by remember {
        mutableStateOf(AntigravityBridge.computeDynamicFocus(telemetry, daysToRace))
    }

    LaunchedEffect(backendUrl, daysToRace) {
        isRefreshing = true
        val live = AntigravityBridge.fetchLiveHealthTelemetry(backendUrl)
        telemetry = live
        directive = AntigravityBridge.computeDynamicFocus(live, daysToRace)
        plannedWorkouts = AntigravityBridge.fetchPlannedWorkouts(backendUrl)
        deepAnalysis = AntigravityBridge.fetchDeepAnalysis()
        isRefreshing = false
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
                            val live = AntigravityBridge.fetchLiveHealthTelemetry(backendUrl)
                            telemetry = live
                            directive = AntigravityBridge.computeDynamicFocus(live, daysToRace)
                            plannedWorkouts = AntigravityBridge.fetchPlannedWorkouts(backendUrl)
                            deepAnalysis = AntigravityBridge.fetchDeepAnalysis()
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
                            text = "🎯 PRIMARY TARGET (${if (telemetry.isLive) "LIVE" else "OFFLINE"})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = VoltLime
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF263300))
                                .clickable { showGoalEditor = !showGoalEditor }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$daysToRace DAYS TO GO ✎",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = VoltLime
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "$goalTitle ($goalDateStr)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = telemetry.goalText.ifBlank { "Barefoot / Vibram FiveFingers Build • Tap countdown to edit" },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = CyberCyan
                    )

                    AnimatedVisibility(visible = showGoalEditor) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = goalTitle,
                                onValueChange = {
                                    goalTitle = it
                                    prefs.edit().putString("goal_title", it).apply()
                                },
                                label = { Text("Race / Goal Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = goalDateStr,
                                onValueChange = {
                                    goalDateStr = it
                                    prefs.edit().putString("goal_date", it).apply()
                                },
                                label = { Text("Target Date (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = backendUrl,
                                onValueChange = {
                                    backendUrl = it
                                    prefs.edit().putString("backend_url", it).apply()
                                },
                                label = { Text("Backend URL (Tailscale or localhost:8000)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Planner & Tendon Armor Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val ok = AntigravityBridge.logTendonArmor(15, backendUrl)
                                    actionFeedback = if (ok) "Tendon Armor logged (2x15)" else "Backend offline"
                                    telemetry = AntigravityBridge.fetchLiveHealthTelemetry(backendUrl)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (telemetry.tendonArmorDoneToday) "✓ TENDON DONE" else "+ TENDON ARMOR",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = VoltLime
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    actionFeedback = AntigravityBridge.adaptTodayPlan(backendUrl)
                                    plannedWorkouts = AntigravityBridge.fetchPlannedWorkouts(backendUrl)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "⚡ ADAPT TODAY",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = CyberCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tendon Streak: ${telemetry.tendonStreakDays}d • Barefoot 7d: ${telemetry.barefootVolumePct}%",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        TextButton(
                            onClick = {
                                scope.launch {
                                    actionFeedback = AntigravityBridge.adaptTodayPlan(backendUrl, calvesTight = true)
                                    plannedWorkouts = AntigravityBridge.fetchPlannedWorkouts(backendUrl)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🦶 CALVES TIGHT",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = HighEnergyOrange
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 80/20 Polarized & 3:1 Deload Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "80/20: E ${telemetry.polarizedEasyPct.toInt()}% • G ${telemetry.polarizedGrayPct.toInt()}% • H ${telemetry.polarizedHardPct.toInt()}% (${telemetry.polarizedStatus})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (telemetry.polarizedStatus == "GRAY-ZONE CREEP") HighEnergyOrange else CyberCyan,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                scope.launch {
                                    actionFeedback = AntigravityBridge.applyDeloadWeek(backendUrl)
                                    plannedWorkouts = AntigravityBridge.fetchPlannedWorkouts(backendUrl)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (telemetry.isDeloadWeek) "WK${telemetry.blockWeek} DELOAD" else "WK${telemetry.blockWeek}/4 • DELOAD",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (telemetry.isDeloadWeek) HighEnergyOrange else TextMuted
                            )
                        }
                    }

                    // Latest Workout Report + 1-Tap Post-Run RPE + Shoe Tagging
                    val latestEval = telemetry.latestWorkoutEval
                    val latestRun = telemetry.recentRuns.firstOrNull()
                    if (latestEval != null || latestRun != null) {
                        val actId = latestEval?.activityId ?: latestRun!!.activityId
                        val actTitle = latestEval?.title ?: latestRun!!.title
                        val actDate = latestEval?.date ?: latestRun!!.date
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSurface)
                                .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "📊 LATEST: $actTitle ($actDate)",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (latestEval != null) {
                                        Text(
                                            text = "${latestEval.score10}/10 (${latestEval.grade})",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = VoltLime
                                        )
                                    }
                                }
                                if (latestEval != null) {
                                    val metaParts = buildList {
                                        if (latestEval.distanceMiles > 0) add(String.format(Locale.US, "%.2f mi", latestEval.distanceMiles))
                                        if (latestEval.durationMin > 0) add("${latestEval.durationMin.toInt()}m")
                                        if (latestEval.paceStr.isNotBlank()) add(latestEval.paceStr)
                                        if (latestEval.avgHr != null) add("${latestEval.avgHr} bpm")
                                        if (latestEval.shoe != null) add("👟 ${latestEval.shoe}")
                                        if (latestEval.rpe != null) add("RPE ${latestEval.rpe}/10")
                                    }
                                    if (metaParts.isNotEmpty()) {
                                        Text(
                                            text = metaParts.joinToString(" • "),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            color = TextWhite
                                        )
                                    }
                                    if (latestEval.verdict.isNotBlank()) {
                                        Text(
                                            text = latestEval.verdict,
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    if (latestEval.paHrPct != null || telemetry.acwr28d != null) {
                                        val driftBadge = if (latestEval.paHrPct != null) {
                                            "Pa:Hr ${latestEval.paHrPct}% (${latestEval.driftStatus}${if (latestEval.ef != null) " • EF ${latestEval.ef}" else ""})"
                                        } else {
                                            ""
                                        }
                                        val acwrBadge = if (telemetry.acwr28d != null) {
                                            "ACWR ${String.format(Locale.US, "%.2f", telemetry.acwr28d)} (${telemetry.acwrStatus})"
                                        } else {
                                            "ACWR ${telemetry.acwrStatus}"
                                        }
                                        Text(
                                            text = listOf(driftBadge, acwrBadge).filter { it.isNotBlank() }.joinToString(" | "),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                latestEval.driftStatus == "CARDIAC DRIFT" || telemetry.acwrStatus == "SPIKE_RISK" -> HighEnergyOrange
                                                else -> VoltLime
                                            }
                                        )
                                    }
                                    if (telemetry.acwr28d != null) {
                                        val acwrProgress = (telemetry.acwr28d!! / 1.8).toFloat().coerceIn(0.05f, 1.0f)
                                        LinearProgressIndicator(
                                            progress = { acwrProgress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = when (telemetry.acwrStatus) {
                                                "SPIKE_RISK", "CAUTION" -> HighEnergyOrange
                                                "SWEET_SPOT" -> VoltLime
                                                else -> CyberCyan
                                            },
                                            trackColor = CardBorder
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("Vibram", "Whitin", "Road").forEach { shoeLabel ->
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    val ok = AntigravityBridge.tagActivityRpeShoe(
                                                        activityId = actId,
                                                        shoe = shoeLabel,
                                                        baseUrl = backendUrl
                                                    )
                                                    actionFeedback = if (ok) "👟 Tagged $actTitle -> $shoeLabel" else "⚠️ Tag failed"
                                                    telemetry = AntigravityBridge.fetchLiveHealthTelemetry(backendUrl)
                                                }
                                            },
                                            modifier = Modifier.weight(1f).height(30.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(shoeLabel, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = CyberCyan)
                                        }
                                    }
                                    listOf(4, 6, 8).forEach { rpeVal ->
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    val ok = AntigravityBridge.tagActivityRpeShoe(
                                                        activityId = actId,
                                                        rpe = rpeVal,
                                                        baseUrl = backendUrl
                                                    )
                                                    actionFeedback = if (ok) "🔥 Tagged RPE $rpeVal/10" else "⚠️ RPE tag failed"
                                                    telemetry = AntigravityBridge.fetchLiveHealthTelemetry(backendUrl)
                                                }
                                            },
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text("RPE $rpeVal", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = VoltLime)
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        val promptText = "Debrief latest workout: $actTitle ($actDate)" +
                                            if (latestEval != null) {
                                                " | ${String.format(Locale.US, "%.2f", latestEval.distanceMiles)} mi, " +
                                                    "${latestEval.score10}/10 (${latestEval.grade}), ${latestEval.driftStatus}"
                                            } else ""
                                        onAskAgyDebrief(promptText)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("🧠 1-TAP AGY DEBRIEF", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                                }
                            }
                        }
                    }

                    if (!actionFeedback.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = actionFeedback!!,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = VoltLime
                        )
                    }

                    if (plannedWorkouts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "UPCOMING PLAN (${plannedWorkouts.size})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        plannedWorkouts.take(4).forEach { w ->
                            Text(
                                text = "• ${w.date}: ${w.title} (${w.durationMin}m)",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = TextWhite
                            )
                        }
                    }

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

        // 4.5 Deep Analysis & Sub-2:00 Gap Gate
        item {
            DeepAnalysisCard(
                snapshot = deepAnalysis,
                onAskAgyDebrief = onAskAgyDebrief
            )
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
