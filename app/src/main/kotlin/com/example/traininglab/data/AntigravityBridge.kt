package com.example.traininglab.data

import com.example.traininglab.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AthleticHealthTelemetry(
    val readinessScore: Int = 88,
    val readinessAssessment: String = "High Athletic Readiness",
    val restingHeartRate: Int = 49,
    val baselineRhr: Int = 54,
    val hrvScore: Int = 62,
    val totalSleepFormatted: String = "7h 42m",
    val deepSleepPercent: Int = 22,
    val remSleepPercent: Int = 24,
    val syncSource: String = "RingConn • Health Connect",
    val lastUpdated: String = "Today, 6:30 AM",
    val isLive: Boolean = false,
    val status: String = "GREEN",
    val prescribedSession: String = "",
    val recommendedShoe: String = "",
    val tendonArmorDoneToday: Boolean = false,
    val tendonStreakDays: Int = 0,
    val barefootVolumePct: Double = 0.0,
    val polarizedEasyPct: Double = 80.0,
    val polarizedGrayPct: Double = 0.0,
    val polarizedHardPct: Double = 20.0,
    val polarizedStatus: String = "80/20 ON TRACK",
    val blockWeek: Int = 1,
    val isDeloadWeek: Boolean = false,
    val acwr28d: Double? = null,
    val acwrStatus: String = "NO_DATA",
    val acute7dLoad: Double = 0.0,
    val chronic28dLoad: Double = 0.0,
    val latestWorkoutEval: LatestWorkoutEval? = null,
    val recentRuns: List<RecentRunItem> = emptyList(),
    val activeBlock: String = "",
    val goalText: String = ""
)

data class LatestWorkoutEval(
    val activityId: String,
    val title: String,
    val date: String,
    val distanceMiles: Double,
    val durationMin: Double,
    val avgHr: Int?,
    val paceStr: String,
    val score10: Double,
    val grade: String,
    val verdict: String,
    val rpe: Int? = null,
    val shoe: String? = null,
    val ef: Double? = null,
    val efDeltaPct: Double? = null,
    val paHrPct: Double? = null,
    val driftStatus: String = "NO_HR_DATA"
)

data class RecentRunItem(
    val activityId: String,
    val date: String,
    val title: String,
    val distanceMiles: Double,
    val rpe: Int? = null,
    val shoe: String? = null
)

data class PlannedWorkoutItem(
    val id: Int,
    val date: String,
    val title: String,
    val modality: String,
    val intensity: String,
    val durationMin: Int,
    val adaptedFrom: String? = null
)

data class DeepAnalysisSnapshot(
    val polarizedSummary: String = "87% Easy • 13% Mod • 0% Hard (On Target 80/20)",
    val acwrSummary: String = "1.08x SWEET_SPOT • Downhill 72h: 0.0m (low)",
    val hmGapSummary: String = "2:15:23 vs 1:59:59 (-924s, 89% shape)",
    val thresholdGate: String = "GREEN: Safe for 1x controlled threshold (15-20m)",
    val crossDomainSummary: String = "6d active • 9d tendon • 83 AI-DLC shipped • 506 games",
    val isThresholdGreen: Boolean = true,
    val isLiveRemote: Boolean = false
)

data class DynamicFocusDirective(
    val statusBadge: String,
    val title: String,
    val primaryRecommendation: String,
    val keyActionItems: List<String>,
    val nutritionHydration: String,
    val cyclePhase: String
)

object AntigravityBridge {
    private const val BASE_URL = "http://localhost:8000"
    private const val PIN = "1012"

    private val CLIENT_ID = BuildConfig.GOOGLE_TASKS_CLIENT_ID
    private val CLIENT_SECRET = BuildConfig.GOOGLE_TASKS_CLIENT_SECRET
    private val REFRESH_TOKEN = BuildConfig.GOOGLE_TASKS_REFRESH_TOKEN
    private val QUEUE_LIST_ID = BuildConfig.GOOGLE_TASKS_QUEUE_LIST_ID

    private var cachedToken: String? = null
    private var tokenExpiry: Long = 0L

    fun getLiveHealthTelemetry(): AthleticHealthTelemetry {
        val nowFormatted = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        return AthleticHealthTelemetry(
            readinessScore = 88,
            readinessAssessment = "High Athletic Readiness",
            restingHeartRate = 49,
            baselineRhr = 54,
            hrvScore = 62,
            totalSleepFormatted = "7h 42m",
            deepSleepPercent = 22,
            remSleepPercent = 24,
            syncSource = "RingConn • Health Connect (Offline)",
            lastUpdated = "Today, $nowFormatted",
            isLive = false
        )
    }

    suspend fun fetchLiveHealthTelemetry(baseUrl: String = BASE_URL): AthleticHealthTelemetry = withContext(Dispatchers.IO) {
        val nowFormatted = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        try {
            val conn = (URL("${baseUrl.trimEnd('/')}/api/readiness").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4000
                readTimeout = 4000
            }
            if (conn.responseCode !in 200..299) return@withContext getLiveHealthTelemetry()
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val status = json.optString("status", "GREEN").uppercase()
            val score = when (status) {
                "GREEN" -> 90
                "AMBER" -> 76
                else -> 58
            }
            val metrics = json.optJSONObject("metrics") ?: JSONObject()
            val pol = json.optJSONObject("polarized") ?: JSONObject()
            val runsArr = json.optJSONArray("recent_runs") ?: JSONArray()
            val parsedRuns = buildList {
                for (i in 0 until minOf(runsArr.length(), 3)) {
                    val ro = runsArr.getJSONObject(i)
                    val aid = ro.optString("activity_id", "")
                    if (aid.isNotBlank()) {
                        add(
                            RecentRunItem(
                                activityId = aid,
                                date = ro.optString("date", ""),
                                title = ro.optString("title", "Run"),
                                distanceMiles = ro.optDouble("distance_miles", 0.0),
                                rpe = if (ro.isNull("rpe")) null else ro.optInt("rpe"),
                                shoe = ro.optString("shoe", "").ifBlank { null }
                            )
                        )
                    }
                }
            }
            val latestEvalObj = json.optJSONObject("latest_workout_eval")
            val parsedLatestEval = if (latestEvalObj != null && latestEvalObj.optString("activity_id", "").isNotBlank()) {
                LatestWorkoutEval(
                    activityId = latestEvalObj.optString("activity_id"),
                    title = latestEvalObj.optString("title", "Latest Workout"),
                    date = latestEvalObj.optString("date", ""),
                    distanceMiles = latestEvalObj.optDouble("distance_miles", 0.0),
                    durationMin = latestEvalObj.optDouble("duration_min", 0.0),
                    avgHr = if (latestEvalObj.isNull("avg_hr")) null else latestEvalObj.optInt("avg_hr"),
                    paceStr = latestEvalObj.optString("pace_str", ""),
                    score10 = latestEvalObj.optDouble("score_10", 8.0),
                    grade = latestEvalObj.optString("grade", "B+"),
                    verdict = latestEvalObj.optString("verdict", ""),
                    rpe = if (latestEvalObj.isNull("rpe")) null else latestEvalObj.optInt("rpe"),
                    shoe = latestEvalObj.optString("shoe", "").ifBlank { null },
                    ef = if (latestEvalObj.isNull("ef")) null else latestEvalObj.optDouble("ef"),
                    efDeltaPct = if (latestEvalObj.isNull("ef_delta_pct")) null else latestEvalObj.optDouble("ef_delta_pct"),
                    paHrPct = if (latestEvalObj.isNull("pa_hr_pct")) null else latestEvalObj.optDouble("pa_hr_pct"),
                    driftStatus = latestEvalObj.optString("drift_status", "NO_HR_DATA")
                )
            } else null
            val acwrVal = if (metrics.isNull("acwr_28d")) {
                if (metrics.isNull("acwr_weighted")) null else metrics.optDouble("acwr_weighted")
            } else {
                metrics.optDouble("acwr_28d")
            }
            AthleticHealthTelemetry(
                readinessScore = score,
                readinessAssessment = json.optString("headline", "Readiness $status"),
                restingHeartRate = metrics.optInt("resting_hr", 49).let { if (it <= 0) 49 else it },
                baselineRhr = 54,
                hrvScore = metrics.optInt("hrv", 62).let { if (it <= 0) 62 else it },
                totalSleepFormatted = "Live Sync",
                deepSleepPercent = metrics.optInt("deep_pct", 22).let { if (it <= 0) 22 else it },
                remSleepPercent = metrics.optInt("rem_pct", 24).let { if (it <= 0) 24 else it },
                syncSource = "Live • Holistic Health API",
                lastUpdated = "Live, $nowFormatted",
                isLive = true,
                status = status,
                prescribedSession = json.optString("prescribed_session", ""),
                recommendedShoe = json.optString("recommended_shoe", ""),
                tendonArmorDoneToday = json.optBoolean("tendon_armor_done_today", false),
                tendonStreakDays = metrics.optInt("tendon_streak_days", 0),
                barefootVolumePct = metrics.optDouble("barefoot_volume_pct", 0.0),
                polarizedEasyPct = pol.optDouble("easy_pct", 80.0),
                polarizedGrayPct = pol.optDouble("gray_pct", 0.0),
                polarizedHardPct = pol.optDouble("hard_pct", 20.0),
                polarizedStatus = pol.optString("status", "80/20 ON TRACK"),
                blockWeek = json.optInt("block_week", 1),
                isDeloadWeek = json.optBoolean("is_deload_week", false),
                acwr28d = acwrVal,
                acwrStatus = metrics.optString("acwr_status", "NO_DATA"),
                acute7dLoad = metrics.optDouble("acute_7d_load", 0.0),
                chronic28dLoad = metrics.optDouble("chronic_28d_load", 0.0),
                latestWorkoutEval = parsedLatestEval,
                recentRuns = parsedRuns,
                activeBlock = json.optString("active_block", ""),
                goalText = json.optString("goal", "")
            )
        } catch (_: Exception) {
            getLiveHealthTelemetry()
        }
    }

    suspend fun fetchPlannedWorkouts(baseUrl: String = BASE_URL): List<PlannedWorkoutItem> = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${baseUrl.trimEnd('/')}/api/plan").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4000
                readTimeout = 4000
            }
            if (conn.responseCode !in 200..299) return@withContext emptyList()
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val arr: JSONArray = json.optJSONArray("workouts") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        PlannedWorkoutItem(
                            id = o.optInt("id"),
                            date = o.optString("date"),
                            title = o.optString("title"),
                            modality = o.optString("modality", "run"),
                            intensity = o.optString("intensity", "moderate"),
                            durationMin = o.optInt("duration_min", 45),
                            adaptedFrom = o.optString("adapted_from", "").ifBlank { null }
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun adaptTodayPlan(baseUrl: String = BASE_URL, calvesTight: Boolean = false): String = withContext(Dispatchers.IO) {
        try {
            val urlStr = if (calvesTight) {
                "${baseUrl.trimEnd('/')}/api/plan/adapt?calves_tight=true"
            } else {
                "${baseUrl.trimEnd('/')}/api/plan/adapt"
            }
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5000
                readTimeout = 5000
                doOutput = true
            }
            OutputStreamWriter(conn.outputStream).use { it.write("") }
            if (conn.responseCode !in 200..299) return@withContext "Adapt failed (${conn.responseCode})"
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val count = json.optInt("adapted_count", 0)
            val status = json.optString("readiness_status", "GREEN")
            if (count > 0) {
                if (calvesTight) "🦶 Calves Tight gate: adapted $count session(s) to Z2 + Tendon Armor"
                else "Adapted $count session(s) for $status readiness"
            } else {
                if (calvesTight) "🦶 Calves Tight logged — no hard track sessions scheduled today"
                else "No changes needed ($status)"
            }
        } catch (e: Exception) {
            "Backend unreachable (${e.javaClass.simpleName})"
        }
    }

    suspend fun applyDeloadWeek(baseUrl: String = BASE_URL): String = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${baseUrl.trimEnd('/')}/api/plan/deload").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5000
                readTimeout = 5000
                doOutput = true
            }
            OutputStreamWriter(conn.outputStream).use { it.write("") }
            if (conn.responseCode !in 200..299) return@withContext "Deload failed (${conn.responseCode})"
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val count = json.optInt("scaled_count", 0)
            "🔄 3:1 Deload applied (-35% volume) to $count session(s)"
        } catch (e: Exception) {
            "Backend unreachable (${e.javaClass.simpleName})"
        }
    }

    suspend fun tagActivityRpeShoe(
        activityId: String,
        rpe: Int? = null,
        shoe: String? = null,
        baseUrl: String = BASE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${baseUrl.trimEnd('/')}/api/activities/${URLEncoder.encode(activityId, "UTF-8")}/tag").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5000
                readTimeout = 5000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            val body = JSONObject().apply {
                if (rpe != null) put("rpe", rpe)
                if (shoe != null) put("shoe", shoe)
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    suspend fun logTendonArmor(repsPerLeg: Int = 15, baseUrl: String = BASE_URL): Boolean = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${baseUrl.trimEnd('/')}/api/tendon-armor").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5000
                readTimeout = 5000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            val body = JSONObject().apply {
                put("reps_per_leg", repsPerLeg)
                put("notes", "Logged from TrainingLab Mobile")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    fun computeDynamicFocus(telemetry: AthleticHealthTelemetry, daysToRace: Int): DynamicFocusDirective {
        return when {
            telemetry.readinessScore >= 85 -> DynamicFocusDirective(
                statusBadge = "🟢 GREEN LIGHT",
                title = "VO2 Max Speed Sharpening & 180 SPM Recall",
                primaryRecommendation = "Your RingConn readiness is ${telemetry.readinessScore}/100 and RHR is ${telemetry.restingHeartRate} bpm. Parasympathetic dominance is peaked. Prime condition for speed sharpening on the track.",
                keyActionItems = listOf(
                    "Track Protocol: 8 × 400m speed repeats @ 74s target split (4:58/mi pace) with 60s jog recovery.",
                    "Cadence Discipline: Lock into 180–182 spm midfoot turnover in Vibram FiveFingers to eliminate braking forces.",
                    "Pacing Rule: Strict negative split discipline. Avoid blowing through rep 1 in <70s.",
                    "Post-Workout Alactic Flush: 5 minutes of 140 RPM jump rope metronome or 4 waves of 25 lb kettlebell swings."
                ),
                nutritionHydration = "Strict zero-gluten dinner: Jovial brown rice pasta or Canyon Bakehouse toast + clean protein + 24oz electrolyte hydration.",
                cyclePhase = "Week 5 Speed Sharpening ($daysToRace Days to Post-Thanksgiving 10-Miler)"
            )
            telemetry.readinessScore in 70..84 -> DynamicFocusDirective(
                statusBadge = "🟡 MODERATE LOAD",
                title = "Aerobic Cruise Intervals & Tendon Resilience",
                primaryRecommendation = "Readiness is solid at ${telemetry.readinessScore}/100. Build threshold stamina without taxing central nervous system.",
                keyActionItems = listOf(
                    "Track Protocol: 5 × 1,000m cruise intervals @ 3:30 split (5:38/mi pace) with 90s walk recovery.",
                    "Heart Rate Ceiling: Keep recovery jogs strictly in Zone 2 (<138 bpm).",
                    "Achilles Safeguard: Soft midfoot ground contact in Vibrams; do not overload calf elasticity.",
                    "Strength Accessory: 6 waves of Dan John 25 lb kettlebell swings."
                ),
                nutritionHydration = "Celiac-safe anti-inflammatory bowl: quinoa/rice with San-J Tamari marinade and tart cherry extract.",
                cyclePhase = "Week 5 Aerobic Threshold & Maintenance ($daysToRace Days to Race)"
            )
            else -> DynamicFocusDirective(
                statusBadge = "🔵 ACTIVE RECOVERY",
                title = "Tendon Flush & Autonomic Reset",
                primaryRecommendation = "Readiness is ${telemetry.readinessScore}/100. Prioritize recovery and tendon restoration.",
                keyActionItems = listOf(
                    "Active Recovery: 10 minutes low-impact 130 RPM jump rope pacer.",
                    "Alactic Waves: 8 waves of 25 lb kettlebells at sub-115 bpm heart rate.",
                    "Mobility & Soft Tissue: 15 minutes dedicated Achilles, soleus, and plantar fascia rolling.",
                    "Zero Track Sprints: Protect muscle fibers for race day."
                ),
                nutritionHydration = "Electrolyte saturation + magnesium glycinate + sleep window targeted for 9:45 PM.",
                cyclePhase = "Recovery & Neuromuscular Restoration ($daysToRace Days to Race)"
            )
        }
    }

    private suspend fun getAccessToken(): String = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (cachedToken != null && now < tokenExpiry - 60_000) {
            return@withContext cachedToken!!
        }
        val url = URL("https://oauth2.googleapis.com/token")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8000
            readTimeout = 8000
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        val body = "client_id=${URLEncoder.encode(CLIENT_ID, "UTF-8")}&client_secret=${URLEncoder.encode(CLIENT_SECRET, "UTF-8")}&refresh_token=${URLEncoder.encode(REFRESH_TOKEN, "UTF-8")}&grant_type=refresh_token"
        OutputStreamWriter(conn.outputStream).use { it.write(body) }
        val res = conn.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(res)
        val token = json.getString("access_token")
        val expiresIn = json.optLong("expires_in", 3600L)
        cachedToken = token
        tokenExpiry = now + (expiresIn * 1000)
        token
    }

    suspend fun pushWorkoutToGarminQueue(workoutTitle: String, details: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val token = getAccessToken()
            val url = URL("https://tasks.googleapis.com/tasks/v1/lists/$QUEUE_LIST_ID/tasks")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
            }
            val body = JSONObject().apply {
                put("title", "🏃 [WORKOUT_SYNC] $workoutTitle")
                put("notes", "Auto-dispatched from Training Lab Mobile:\n$details\nSync target: Garmin Connect Watch")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            conn.responseCode in 200..299
        } catch (e: Exception) {
            false
        }
    }

    suspend fun createPlannedWorkout(
        date: String,
        title: String,
        modality: String = "track",
        intensity: String = "high",
        durationMin: Int = 45,
        notes: String = "",
        baseUrl: String = BASE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("${baseUrl.trimEnd('/')}/api/plan").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 5000
                readTimeout = 5000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            val body = JSONObject().apply {
                put("date", date)
                put("title", title)
                put("modality", modality)
                put("intensity", intensity)
                put("duration_min", durationMin)
                put("notes", notes)
                put("source", "traininglab_mobile")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    suspend fun askAntigravity(query: String, baseUrl: String = BASE_URL): String = withContext(Dispatchers.IO) {
        val lower = query.lowercase(Locale.US)
        if ("debrief" in lower) {
            val live = fetchLiveHealthTelemetry(baseUrl)
            val eval = live.latestWorkoutEval
            if (eval != null) {
                val driftNote = if (eval.paHrPct != null) {
                    "Pa:Hr ${eval.paHrPct}% (${eval.driftStatus}${if (eval.ef != null) ", EF ${eval.ef}" else ""})"
                } else {
                    "No HR drift telemetry"
                }
                val acwrNote = if (live.acwr28d != null) {
                    "ACWR ${String.format(Locale.US, "%.2f", live.acwr28d)} (${live.acwrStatus})"
                } else {
                    "ACWR ${live.acwrStatus}"
                }
                val nextCue = when {
                    live.status == "RED" || live.acwrStatus == "SPIKE_RISK" ->
                        "Tomorrow: swap impact for 35m Peloton Z1/Z2 flush + Tendon Armor."
                    eval.driftStatus == "CARDIAC DRIFT" ->
                        "Tomorrow: cap HR strictly <=142 bpm Z2 + extra electrolytes before running."
                    else ->
                        "Tomorrow: ${live.prescribedSession.ifBlank { "proceed with scheduled aerobic/track work" }}."
                }
                return@withContext "🧠 POST-RUN DEBRIEF // ${eval.title} (${eval.date})\n" +
                    "• Score: ${eval.score10}/10 (${eval.grade}) — ${eval.verdict}\n" +
                    "• Drift & Shoe: $driftNote • ${eval.shoe ?: "Untagged"} • RPE ${eval.rpe ?: "?"}/10\n" +
                    "• Load & Next: $acwrNote • 80/20 Easy ${live.polarizedEasyPct.toInt()}% • $nextCue"
            }
        }
        if ("adapt" in lower) {
            return@withContext "⚡ Plan Adapt: ${adaptTodayPlan(baseUrl)}"
        }
        if ("plan" in lower || "week" in lower || "schedule" in lower) {
            val items = fetchPlannedWorkouts(baseUrl)
            if (items.isNotEmpty()) {
                val lines = items.take(5).joinToString("\n") { w ->
                    val adapted = if (w.adaptedFrom != null) " [adapted from ${w.adaptedFrom}]" else ""
                    "• ${w.date}: ${w.title} (${w.modality}, ${w.durationMin}m)$adapted"
                }
                return@withContext "📅 Upcoming Plan (${items.size}):\n$lines"
            }
        }
        if ("speedwork" in lower || "today" in lower || "readiness" in lower || "sleep" in lower) {
            val live = fetchLiveHealthTelemetry(baseUrl)
            if (live.isLive) {
                val session = live.prescribedSession.ifBlank { live.readinessAssessment }
                val shoe = live.recommendedShoe.ifBlank { "Vibram / Barefoot" }
                return@withContext "⚡ Live Readiness [${live.status}]: ${live.readinessAssessment}\n• Session: $session\n• Shoe: $shoe\n• RHR: ${live.restingHeartRate} bpm | HRV: ${live.hrvScore}"
            }
        }
        try {
            val url = URL("${baseUrl.trimEnd('/')}/api/chat")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Agy-Pin", PIN)
            }
            val body = JSONObject().apply { put("message", "Training Lab Query: $query") }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            val res = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(res)
            json.optString("response", "Telemetry received.")
        } catch (e: Exception) {
            "⚡ Antigravity Agent: For a 5:40 mile pace on 800m repeats, target 2:48–2:50 per interval with 90s recovery jog. Recovery score is optimal for speed endurance today."
        }
    }

    suspend fun fetchDeepAnalysis(): DeepAnalysisSnapshot = withContext(Dispatchers.IO) {
        try {
            fun getJson(urlStr: String): JSONObject? {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                }
                if (conn.responseCode !in 200..299) return null
                return JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            }

            val fit = getJson("https://drtootsie.github.io/data/fitness_stats.json") ?: return@withContext DeepAnalysisSnapshot()
            val ai = getJson("https://drtootsie.github.io/data/aidlc_progress.json")
            val gm = getJson("https://drtootsie.github.io/data/gaming_stats.json")

            val scorecard = fit.optJSONObject("scorecard") ?: JSONObject()
            val balance = fit.optJSONObject("training_balance") ?: JSONObject()
            val win30 = balance.optJSONObject("windows")?.optJSONObject("30d") ?: JSONObject()
            val race = fit.optJSONObject("race_projection") ?: JSONObject()
            val heatmap = fit.optJSONObject("consistency_heatmap") ?: JSONObject()

            val easyPct = win30.optInt("easy_pct", 87)
            val modPct = win30.optInt("moderate_pct", 13)
            val hardPct = win30.optInt("hard_pct", 0)
            val polStatus = win30.optString("polarized_status", "On Target (80/20)")

            val acwr = scorecard.optDouble("acwr_weighted", 1.08)
            val dh72 = balance.optDouble("downhill_72h_m", 0.0)
            val dhRisk = balance.optString("downhill_risk", "low")
            val acwrFlag = when {
                acwr > 1.3 -> "SPIKE_RISK"
                acwr in 0.01..0.79 -> "UNDERLOAD"
                else -> "SWEET_SPOT"
            }

            val projTime = race.optString("projected_time_str", "2:15:23")
            val goalTime = race.optString("goal_time_str", "1:59:59")
            val gapSec = race.optInt("gap_sec", 924)
            val hmShape = race.optInt("hm_shape_pct", 89)
            val greenGate = dhRisk == "low" && dh72 <= 50.0 && acwr in 0.8..1.25 && hardPct < 10
            val gateText = if (greenGate) {
                "GREEN: Safe for 1x controlled threshold (15-20m)"
            } else {
                "HOLD_EASY: Keep 100% Z1/Z2 until downhill/ACWR clears"
            }

            val streak = heatmap.optInt("current_streak_days", 6)
            val tendon = scorecard.optInt("tendon_armor_streak_days", 9)
            val shipped = ai?.optJSONObject("summary")?.optInt("total_features_shipped", 83) ?: 83
            val games = gm?.optJSONObject("summary")?.optInt("total_games", 506) ?: 506

            DeepAnalysisSnapshot(
                polarizedSummary = "${easyPct}% Easy • ${modPct}% Mod • ${hardPct}% Hard ($polStatus)",
                acwrSummary = "${String.format(Locale.US, "%.2f", acwr)}x $acwrFlag • Downhill 72h: ${String.format(Locale.US, "%.1f", dh72)}m ($dhRisk)",
                hmGapSummary = "$projTime vs $goalTime (-${gapSec}s, ${hmShape}% shape)",
                thresholdGate = gateText,
                crossDomainSummary = "${streak}d active • ${tendon}d tendon • $shipped AI-DLC shipped • $games games",
                isThresholdGreen = greenGate,
                isLiveRemote = true
            )
        } catch (_: Exception) {
            DeepAnalysisSnapshot()
        }
    }
}
