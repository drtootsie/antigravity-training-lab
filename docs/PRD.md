# Training Lab — Product Requirements Document (PRD)

## Purpose & Target User

- **Purpose:** Personal endurance and conditioning companion built for 10-miler race preparation, cadence-disciplined track intervals, weighted jump rope metronome sets, and AI-assisted coaching check-ins.
- **Target User:** Single athlete (Paul) training in Vibram FiveFingers toward a `Nov 28, 2026` 10-Miler, integrating RingConn/Health Connect readiness metrics, Garmin workout dispatch, and Celiac-safe fueling guidance.
- **Experience Goal:** Consolidate daily readiness directives, hands-free jump rope pacing, track session queuing, and coaching intel in a high-contrast dark lab UI.

## Core Capabilities

### 1. Health & Goals Dashboard (`HealthGoalsScreen`)
- Computes live day countdown to the `Nov 28, 2026 8:00 AM` 10-Miler and displays readiness (`88/100`), RHR (`49` vs `54` baseline), HRV (`62`), sleep breakdown (`7h 42m`, `22%` deep, `24%` REM), and weekly mileage (`14.2 / 18.0 mi`).
- Generates tiered `DynamicFocusDirective` plans (`GREEN LIGHT`, `MODERATE LOAD`, `ACTIVE RECOVERY`) with track splits, 180–182 spm cadence cues, 25 lb kettlebell waves, and Celiac-safe dinner/hydration notes (`Jovial`, `Canyon Bakehouse`, `San-J Tamari`).

### 2. Jump Rope Metronome & Interval Timer (`JumpRopeScreen`)
- Configurable `rpm` (default `140`), `workSeconds` (`45s`), `restSeconds` (`15s`), and `totalRounds` (`8`) with live estimated skip counter (`rpm / 60` per second).
- Delivers per-beat `Vibrator` haptic pulses at `60,000 / rpm` ms during work intervals and 180 ms transition bursts between work/rest phases.

### 3. Track Workout Architect (`TrackArchitectScreen`)
- Offers 4 preset track sessions (`8×400m` @ `74s`, `5×1,000m` @ `3:30`, `3×1,600m` @ `5:42`, Pyramid Ladder `400-800-1200-800-400`).
- Displays total volume, repeat count, target split, and recovery duration per preset.
- Dispatches `[WORKOUT_SYNC]` tasks to a Google Tasks Garmin watch queue via `AntigravityBridge.pushWorkoutToGarminQueue()`.

### 4. Ask Antigravity Coach (`AskAgyScreen`)
- Chat interface with quick-prompt chips (`"Pace targets for 5:40 mile?"`, `"High-cadence jump rope protocol"`, `"Should I do speedwork today based on sleep?"`).
- Queries the Antigravity coach bridge (`Pepper-GCP`) for interval splits, cadence progressions, and sleep-adjusted workout calls.

## Non-Goals & Guardrails

- **Personal Lab Scope:** Single-user personal training utility; not designed for multi-user accounts, Play Store distribution, or external consumer onboarding.
- **Screen-On Guarantee:** `MainActivity` enforces `android:keepScreenOn="true"` so jump rope timers and haptic metronome beats are not interrupted mid-set.
- **Offline Fallback Safety:** `AskAgyScreen` degrades gracefully to a local coaching tip when `http://localhost:8000` is unavailable.
- **Barefoot Tendon Guardrails:** Directives embed Achilles/calf load limits when readiness drops below `85`.
- **Single-Activity Navigation:** Tab switching uses in-memory Compose `TrainingTab` state without deep-link routing.

## Success Metrics

- **Metronome Timing Stability:** `JumpRopeScreen` sustains accurate work/rest countdowns and beat haptics across all 8 rounds without screen sleep (`WAKE_LOCK` / `keepScreenOn`).
- **Garmin Queue Sync:** `TrackArchitectScreen` successfully posts `[WORKOUT_SYNC]` tasks via Google Tasks OAuth when connected.
- **Readiness Tier Accuracy:** `HealthGoalsScreen` reflects current days-to-race and switches directives cleanly across readiness thresholds (`>=85`, `70..84`, `<70`).
- **Zero-Gluten Fueling Alignment:** Every training tier embeds strict Celiac-safe recovery nutrition reminders.
- **Bridge Resilience:** `AskAgyScreen` returns actionable responses whether connected to `localhost:8000` or running offline fallback mode.
- **Build Cleanliness:** `./gradlew assembleDebug` compiles without errors under AGP `9.0.1` and Kotlin `2.3.20`.
