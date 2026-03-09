# CultAgent

An Android automation agent that automatically books Cult.fit classes at 10:05 PM, targeting slots 4 days in advance. Built using Android Accessibility Service for UI automation and AlarmManager for scheduled execution.

---

## How It Works

```
AlarmManager (10:05 PM)
    ↓
AgentReceiver — resolves booking plan, launches Cult app
    ↓
CultAccessibilityService — drives UI step by step
    ↓
UiScanner → UiAutomation → DateSelector → SlotSelector → BookingConfirmation
    ↓
NotificationHelper — notifies success / waitlisted / failed
    ↓
BookingLogStore — persists outcome to logs
```

---

## Default Schedule

| Day | Workout | Slot    |
|-----|---------|---------|
| Monday | HRX | 8:00 AM |
| Tuesday | HRX | 7:00 AM |
| Wednesday | HRX | 8:00 AM |
| Thursday | HRX | 7:00 AM |
| Friday | HRX | 8:00 AM |
| Saturday | Max Strength | 8:00 AM |
| Sunday | Recovery | 8:00 AM |

---

## Project Structure

```
com.soma.cultagent
│
├── automation/
├── config/
├── execution/
├── model/
├── scheduler/
├── ui/
└── utils/
```

---

## automation/

UI interaction layer. All files in this package operate on the live Cult app UI tree via the Accessibility API.

---

### `CultAccessibilityService.kt`
The core accessibility service. Listens to UI events from the Cult app only (`fit.cure.android`). Drives the booking state machine step by step:

```
WAITING_FOR_APP → FIND_BOOK_CLASS → SELECT_DATE → SELECT_WORKOUT → CONFIRM_BOOKING → BOOKING_CONFIRMED
```

- Uses `isStepInProgress` guard to prevent repeated firing on `TYPE_WINDOW_CONTENT_CHANGED` events
- Reads `BookingManager.currentPlan` for workout type, slot time, and date — zero hardcoded values
- Calls `UiTreeLogger` when book class node is not found — dumps full UI tree to logcat under `CultUI` tag
- Writes failure log and sends failure notification on `FAILED` state

---

### `UiScanner.kt`
Finds the "Book a class" entry point on the Cult home screen. Tries a prioritised list of keywords in order:

```
"book a cult class" → "book class" → "book a class" → "explore classes" → "classes" → "book"
```

Delegates matching to `UiAutomation.findNodeByKeyword()`. Logs which keyword matched so UI changes can be tracked quickly.

---

### `UiAutomation.kt`
Core node interaction utilities.

- `findNodeByKeyword()` — recursive tree search matching both `text` and `contentDescription`, case-insensitive
- `clickNode()` — walks up to the nearest clickable parent before performing click
- `findClickableParent()` — parent walker used by `clickNode()`

---

### `UiClicker.kt`
Low-level click executor. Performs `ACTION_CLICK` on a given node.

---

### `UiGesture.kt`
Performs swipe and scroll gestures using `AccessibilityService.dispatchGesture()`. Used by `DateSelector` to scroll the date strip.

---

### `UiActions.kt`
Composes higher-level UI actions from `UiClicker` and `UiGesture`. Used by `DateSelector` and `SlotSelector`.

---

### `UiTreeLogger.kt`
Dumps the full accessibility node tree to logcat under tag `CultUI`. Called automatically when `findBookClassNode` returns null. Each node shows:

```
text=[...] desc=[...] id=[...] clickable=true/false
```

Use this to diagnose UI changes after a Cult app update.

---

### `DateSelector.kt`
Scrolls the date strip in the Cult booking screen and selects the target date. Takes day number and day name as parameters derived from `BookingManager.currentPlan.date`.

---

### `SlotSelector.kt`
Finds and selects the workout type and time slot on the class listing screen. Takes `slotTime` and `workoutType.displayName` from `BookingManager.currentPlan`.

---

### `BookingConfirmation.kt`
Handles the final booking confirmation steps. Detects three outcomes in priority order:

1. `PROCEED WITH BOOKING` — intermediate confirmation, clicks through
2. `BOOK NOW` — final booking button, clicks it
3. `LEAVE WAITLIST` / `WAITLISTED` / `YOU ARE WAITLISTED` — slot full, writes waitlisted log and notifies
4. `MARK ATTENDANCE` — booking confirmed, writes success log and notifies

Searches both `text` and `contentDescription` on all nodes.

---

## config/

Persistence layer. All storage uses Jetpack DataStore with JSON serialization via Gson.

---

### `AppDataStore.kt`
Declares the single shared `DataStore<Preferences>` instance as a `Context` extension property. Both `ScheduleStore` and `BookingLogStore` reference this — ensures a single DataStore file (`cult_agent_prefs`) is used across the app.

---

### `ScheduleStore.kt`
Manages all scheduling configuration.

**Stores:**
- Weekly schedule — `Map<DayOfWeek, DaySchedule>` (workout type + slot time per day)
- One-time override — `OverrideBooking?` (workout type + slot time for next run only)
- Agent ON/OFF toggle — `Boolean`

**Key functions:**
- `getWeeklyScheduleFlow()` — live Flow, returns default schedule on first install
- `saveWeeklySchedule()` — persists all 7 days atomically
- `resetToDefault()` — restores the built-in default schedule
- `getOverrideFlow()` — live Flow, returns `null` if no override set
- `saveOverride()` / `clearOverride()` — sets or removes one-time override
- `getAgentEnabledFlow()` — live Flow, defaults to `true`
- `setAgentEnabled()` — persists toggle state
- `resolveBookingPlan()` — applies priority chain: **Override → Weekly Schedule → Default**, returns `Triple<WorkoutType, String, String>` (workoutType, slotTime, dateLabel)

---

### `BookingLogStore.kt`
Persists booking outcomes. Stores up to 30 logs (newest first), automatically trimming the oldest beyond that limit.

**Key functions:**
- `getLogsFlow()` — live Flow of all logs, newest first
- `logSuccess()` / `logWaitlisted()` / `logFailed()` — convenience writers called from `BookingConfirmation` and `CultAccessibilityService`

---

## execution/

Orchestration layer. Manages the booking lifecycle from alarm trigger through to app launch.

---

### `AgentReceiver.kt`
`BroadcastReceiver` triggered by `AlarmManager`. The only component with guaranteed BAL (Background Activity Launch) exemption — Cult app is launched directly from `onReceive()`.

**PREVIEW phase (8:00 PM):**
- Resolves tonight's booking plan via `ScheduleStore.resolveBookingPlan()`
- Sends preview notification showing workout, slot, and target date

**EXECUTE phase (10:05 PM):**
- Checks agent is enabled via `ScheduleStore.getAgentEnabledFlow().first()`
- Resolves booking plan
- Sets `BookingManager.startBooking(plan)` before launching Cult
- Clears override after resolving (one-time use)
- Launches Cult app via `startActivity()` — BAL exempt inside `onReceive()`
- Starts `LaunchService` to keep process alive

---

### `BookingManager.kt`
Singleton state machine for the active booking run.

**States:** `IDLE → WAITING_FOR_APP → FIND_BOOK_CLASS → SELECT_DATE → SELECT_WORKOUT → CONFIRM_BOOKING → BOOKING_CONFIRMED / FAILED`

**Key properties:**
- `currentState` — read by `CultAccessibilityService` on every event
- `currentPlan` — the resolved `BookingPlan` for this run, read by all automation steps
- `automationActive` — guards against spurious events when idle

**Key functions:**
- `startBooking(plan)` — sets plan and transitions to `WAITING_FOR_APP`
- `setState()` — transitions state with log output
- `reset()` — clears plan and returns to `IDLE`

---

### `LaunchService.kt`
Foreground service started by `AgentReceiver` after Cult is launched. Its only responsibility is maintaining a foreground notification to keep the process alive during automation. Does not launch the app or set booking state.

---

## model/

Data classes and enums shared across the app.

---

### `WorkoutType.kt`
Enum of all supported workout types with a `displayName` property used for both UI display and Cult app UI matching.

```
HRX, MAX_STRENGTH, ADIDAS_STRENGTH, RECOVERY, YOGA, DANCE, BOXING, BURN
```

---

### `BookingPlan.kt`
Data class representing a resolved booking for a single run.

```kotlin
data class BookingPlan(
    val workoutType: WorkoutType,
    val slotTime: String,
    val date: String
)
```

---

### `BookingLog.kt`
Data class representing a single booking outcome entry in the logs.

```kotlin
data class BookingLog(
    val date: String,
    val workoutType: String,
    val slotTime: String,
    val status: BookingStatus,       // SUCCESS / WAITLISTED / FAILED
    val failureReason: String?,
    val timestamp: Long
)
```

---

## scheduler/

Alarm scheduling and reboot recovery.

---

### `AlarmScheduler.kt`
Schedules the two daily alarms using `AlarmManager.setExactAndAllowWhileIdle()`.

| Alarm | Time | Request Code |
|-------|------|--------------|
| PREVIEW | 8:00 PM daily | 1001 |
| EXECUTE | 10:05 PM daily | 1002 |

Both alarms automatically roll to the next day if the scheduled time has already passed when `scheduleAlarms()` is called. Requires `SCHEDULE_EXACT_ALARM` permission (Android 12+).

---

### `BootReceiver.kt`
`BroadcastReceiver` listening for `ACTION_BOOT_COMPLETED`. Re-schedules both alarms after device reboot so the agent resumes automatically without user interaction.

---

## ui/

Activity layer. Four screens, each a separate Activity.

---

### `MainActivity.kt` + `activity_main.xml`
Dashboard screen.

- **Agent Status toggle** — persists ON/OFF to `ScheduleStore`, reschedules alarms when turned ON
- **Next Booking Plan card** — shows resolved target date, workout, slot, and plan source badge (blue = Weekly Schedule, orange = Override). Updates live via `ScheduleStore` Flow. Greys out and shows "Agent disabled" message when toggle is OFF
- **Edit Weekly Schedule** — navigates to `WeeklyScheduleActivity`
- **Override Next Booking** — navigates to `OverrideActivity`
- **View Booking Logs** — navigates to `BookingLogsActivity`
- **Test Execution (Debug)** — manually fires `AgentReceiver` EXECUTE phase for testing

---

### `WeeklyScheduleActivity.kt` + `activity_weekly_schedule.xml`
Weekly schedule editor. Shows 7 day cards each with Workout Type and Slot Time dropdowns. Loads current saved schedule into spinners on open. Save writes all 7 days atomically to DataStore. Reset to Default restores the built-in default schedule.

---

### `OverrideActivity.kt` + `activity_override.xml`
One-time override screen. Target date shown read-only (today + 4 days). If an override is already saved, spinners pre-select existing values. Save Override persists and Dashboard badge switches to orange. Clear Override removes it and Dashboard reverts to Weekly Schedule. Override is auto-cleared after the next execution run.

---

### `BookingLogsActivity.kt` + `activity_booking_logs.xml`
Booking history screen. Shows up to 30 past booking outcomes in a RecyclerView, newest first. Each row shows date, workout, slot, and a colour-coded status badge (green = Success, yellow = Waitlisted, red = Failed). Tap any row to expand and see execution timestamp and failure reason.

---

## utils/

---

### `NotificationHelper.kt`
Centrally manages all booking outcome notifications. Three notification types with fixed IDs (new notification replaces old):

| Method | Title | Trigger |
|--------|-------|---------|
| `notifySuccess()` | Booking Confirmed ✅ | `MARK ATTENDANCE` detected |
| `notifyWaitlisted()` | You're on the Waitlist 🟡 | `LEAVE WAITLIST` detected |
| `notifyFailure(reason)` | Booking Failed ❌ | `FAILED` state reached |

---

## Permissions

| Permission | Purpose |
|-----------|---------|
| `POST_NOTIFICATIONS` | Send booking outcome notifications |
| `SCHEDULE_EXACT_ALARM` | Fire alarms at exact times |
| `RECEIVE_BOOT_COMPLETED` | Reschedule alarms after reboot |
| `FOREGROUND_SERVICE` | Run `LaunchService` as foreground |
| `FOREGROUND_SERVICE_DATA_SYNC` | Android 14+ foreground service type |
| `BIND_ACCESSIBILITY_SERVICE` | Drive Cult app UI |

---

## Drawables

| File | Used by |
|------|---------|
| `bg_badge_blue.xml` | Plan Source — Weekly Schedule |
| `bg_badge_orange.xml` | Plan Source — Override |
| `bg_badge_success.xml` | Booking Logs — Success |
| `bg_badge_waitlisted.xml` | Booking Logs — Waitlisted |
| `bg_badge_failed.xml` | Booking Logs — Failed |
| `bg_spinner.xml` | Weekly Schedule dropdowns |
| `bg_spinner_outlined.xml` | Override dropdowns |
| `bg_button_outlined.xml` | Clear Override button |