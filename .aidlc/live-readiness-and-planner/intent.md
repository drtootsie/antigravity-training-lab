# AI-DLC Intent: Phone-First Live Readiness, Planner & Custom Interval Builder

- **Slug:** `live-readiness-and-planner`
- **Repository:** `/home/pepper-pancoast/apps/TrainingLabApp`
- **Default Branch:** `main`
- **Execution Mode:** `A`
- **Created:** `2026-12-23T00:54:00+00:00`
- **Approval Status:** `APPROVED`

## Problem Statement & Goal
Expose live readiness, adaptive weekly workout planning, and custom interval/circuit building **directly on Paul's Pixel 10 Pro (`TrainingLabApp`) and through the AI agent (`AskAgyScreen` / `agy`)**, using `holistic-health-dashboard` (`port 8000`) strictly as a headless API + SQLite store (no laptop web UI).

## Non-Functional Requirements & Guardrails
- Target device: Paul's Pixel 10 Pro (`57261FDCH003E7`) — never deploy to Theo's Pixel 7a
- Phone + AI Agent first: all planner actions (view week, adapt today, log Tendon Armor, build custom interval, push to Garmin) must work from `TrainingLabApp` and via AI agent prompts
- Offline fallback: degrade gracefully when the laptop backend (`:8000`) is unreachable, and support Google Tasks `[WORKOUT_SYNC]` dispatch
- Verification required before marking any bolt complete (`./gradlew testDebugUnitTest assembleDebug`)
