# AI-DLC Units: Phone-First Live Readiness, Planner & Custom Interval Builder

| Unit ID | Title | Mode | Target Files | Verification Command | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `U1` | Live `/api/readiness`, `/api/plan`, & `/api/tendon-armor` client + configurable race goal | `A` | `app/src/main/kotlin/com/example/traininglab/data/AntigravityBridge.kt`, `app/src/main/kotlin/com/example/traininglab/ui/HealthGoalsScreen.kt` | `./gradlew testDebugUnitTest assembleDebug` | `DONE` |
| `U2` | Phone Weekly Plan view + 1-tap readiness adapt + AI Coach (`AskAgyScreen`) plan actions | `A` | `app/src/main/kotlin/com/example/traininglab/ui/HealthGoalsScreen.kt`, `app/src/main/kotlin/com/example/traininglab/ui/AskAgyScreen.kt` | `./gradlew testDebugUnitTest assembleDebug` | `PENDING` |
| `U3` | Custom multi-step interval & circuit builder (`TrackArchitectScreen` + `JumpRopeScreen`) synced to `/api/plan` & Garmin queue | `A` | `app/src/main/kotlin/com/example/traininglab/ui/TrackArchitectScreen.kt`, `app/src/main/kotlin/com/example/traininglab/ui/JumpRopeScreen.kt` | `./gradlew testDebugUnitTest assembleDebug` | `PENDING` |

## Acceptance Criteria
- **U1**: `HealthGoalsScreen` fetches live readiness (`GREEN`/`AMBER`/`RED`), shoe rotation, and metrics from `:8000` (with offline fallback), logs Tendon Armor via `POST /api/tendon-armor`, and persists a configurable race/goal date instead of `Nov 28, 2026`.
- **U2**: Phone shows the 7-day `/api/plan`, lets you tap **Adapt Today** (`POST /api/plan/adapt`), and `AskAgyScreen` can query/update the plan via the AI agent.
- **U3**: Custom multi-step workouts (track intervals, jump rope, kettlebell waves, Tendon Armor) execute locally with haptics, save to `/api/plan`, and dispatch `[WORKOUT_SYNC]` to Garmin.
