# Training Lab — Technical Specification

## Architecture & Stack

- **Package / Application ID:** `com.example.traininglab` (`compileSdk = 36`, `minSdk = 26`, `targetSdk = 36`, `versionCode = 1`, `versionName = "1.0"`).
- **Language & Toolchain:** Kotlin `2.3.20`, AGP `9.0.1`, Java/JVM `17` (`jvmToolchain(17)`), Compose Compiler & `kotlin-serialization` plugins, `buildConfig = false`.
- **UI Stack:** Jetpack Compose (`Compose BOM 2026.03.01`), Material 3, dark `PitchBlack` / `VoltLime` / `CyberCyan` monospace styling (`Theme.kt`), Navigation 3 dependencies (`navigation3-ui`, `navigation3-runtime`) declared.
- **Lifecycle & Core KTX:** `androidx.core:core-ktx:1.18.0`, `activity-compose:1.13.0`, `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` (`2.10.0`).
- **Permissions (`AndroidManifest.xml`):** `INTERNET`, `VIBRATE`, `WAKE_LOCK`, `usesCleartextTraffic="true"`, `MainActivity` (`singleTop`, `keepScreenOn="true"`).

## Key Modules & Data Flow

- **`MainActivity.kt`:**
  - Hosts a Material 3 `Scaffold` with a 4-tab `NavigationBar` (`TrainingTab`: `GOALS_HEALTH`, `JUMP_ROPE`, `TRACK_ARCHITECT`, `ASK_AGY`).
- **`data/AntigravityBridge.kt`:**
  - `getLiveHealthTelemetry()`: Returns `AthleticHealthTelemetry` (currently static RingConn/Health Connect metrics with a live `lastUpdated` timestamp).
  - `computeDynamicFocus(telemetry, daysToRace)`: Pure readiness tier mapper (`>=85`, `70..84`, `<70`) returning `DynamicFocusDirective`.
  - `pushWorkoutToGarminQueue()`: Refreshes a Google OAuth2 bearer token (`oauth2.googleapis.com/token`, cached in memory) and `POST`s `[WORKOUT_SYNC]` tasks to `tasks.googleapis.com/tasks/v1/lists/<id>/tasks`.
  - `askAntigravity(query)`: `POST`s `{"message": ...}` with `X-Agy-Pin` header to `http://localhost:8000/api/chat` and falls back to a static response on exception.
- **`ui/HealthGoalsScreen.kt`:**
  - Computes `daysToRace` against `2026-11-28 08:00`, renders `AthleticHealthTelemetry` and `DynamicFocusDirective`, and tracks weekly mileage in local Compose state.
- **`ui/JumpRopeScreen.kt`:**
  - Runs dual `LaunchedEffect` loops—1s interval countdown/skip counter and `(60_000L / rpm)` `Vibrator`/`VibratorManager` (API 31+) haptic beat pulse loop.
- **`ui/TrackArchitectScreen.kt` & `ui/AskAgyScreen.kt`:**
  - Preset track selector (`TrackPreset`) dispatching via `pushWorkoutToGarminQueue()`, and chat feed (`ChatMessage`) calling `askAntigravity()`.

## Build, Test & Deploy Commands

- **Debug Build:** `./gradlew assembleDebug`
- **Unit / Instrumented Tests:** None currently present in `app/src/test` or `app/src/androidTest`.
- **Deploy via ADB:**
  ```bash
  ./gradlew assembleDebug
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  adb shell am start -n com.example.traininglab/.MainActivity
  ```

## Known Constraints

- **Static Telemetry & Unpersisted Mileage:** `getLiveHealthTelemetry()` returns hardcoded baseline metrics (`readinessScore = 88`, `restingHeartRate = 49`, `hrvScore = 62`) and `weeklyMilesDone` (`14.2f`) resets on process death.
- **Localhost Bridge Dependency:** `askAntigravity()` requires `http://localhost:8000/api/chat` (e.g., via `adb reverse tcp:8000 tcp:8000`) or returns a static fallback message.
- **Embedded Credentials in Source:** `AntigravityBridge.kt` currently embeds OAuth client credentials, refresh token, and bridge PIN in Kotlin source; rotating and externalizing these secrets is recommended.
- **Unused Navigation 3 Dependencies:** `androidx.navigation3:navigation3-ui` and `navigation3-runtime` are declared in `app/build.gradle.kts`, while `MainActivity` switches tabs via `mutableStateOf(TrainingTab.GOALS_HEALTH)`.
- **Hardcoded Race Date:** `HealthGoalsScreen` computes `daysToRace` against a fixed `Calendar` target (`2026-11-28 08:00`).
- **No Automated Tests:** Zero unit or UI tests exist in the repository.
