# CultAgent — Architecture

## Overview

CultAgent is a single-user Android automation agent. It runs entirely on-device with no backend, no network calls, and no cloud dependencies. All state is persisted locally via Jetpack DataStore. The Cult.fit app is automated through Android's Accessibility Service API.

---

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        USER LAYER                           │
│                                                             │
│   MainActivity ──► WeeklyScheduleActivity                   │
│        │       └──► OverrideActivity                        │
│        │       └──► BookingLogsActivity                     │
└────────┼────────────────────────────────────────────────────┘
         │ reads/writes
┌────────▼────────────────────────────────────────────────────┐
│                      CONFIG LAYER                           │
│                                                             │
│   ScheduleStore          BookingLogStore                    │
│   ├─ WeeklySchedule      └─ List<BookingLog> (max 30)       │
│   ├─ OverrideBooking                                        │
│   └─ AgentEnabled                                           │
│                                                             │
│   AppDataStore (shared DataStore<Preferences> instance)     │
└────────┬────────────────────────────┬───────────────────────┘
         │ resolves plan              │ writes outcome
┌────────▼────────────────────────────────────────────────────┐
│                    EXECUTION LAYER                          │
│                                                             │
│   AlarmManager                                              │
│        │ 8:00 PM          │ 10:05 PM                        │
│        ▼                  ▼                                 │
│   AgentReceiver ──────────────────────────────────────      │
│        │ PREVIEW          │ EXECUTE                         │
│        │                  │                                 │
│        ▼                  ▼                                 │
│   Preview            BookingManager.startBooking(plan)      │
│   Notification            │                                 │
│                           ▼                                 │
│                      LaunchService (foreground notif)       │
│                           │                                 │
│                      startActivity(Cult app) ◄── BAL exempt │
└───────────────────────────┬─────────────────────────────────┘
                            │ Cult app opens
┌───────────────────────────▼─────────────────────────────────┐
│                   AUTOMATION LAYER                          │
│                                                             │
│   CultAccessibilityService                                  │
│        │                                                    │
│        ▼  onAccessibilityEvent()                            │
│                                                             │
│   WAITING_FOR_APP                                           │
│        │                                                    │
│        ▼                                                    │
│   FIND_BOOK_CLASS ──► UiScanner.findBookClassNode()         │
│        │               └─ UiAutomation.findNodeByKeyword()  │
│        │               └─ UiAutomation.clickNode()          │
│        ▼                                                    │
│   SELECT_DATE ──────► DateSelector.selectDate()             │
│        │               └─ UiGesture (scroll)                │
│        │               └─ UiClicker (tap date)              │
│        ▼                                                    │
│   SELECT_WORKOUT ───► SlotSelector.selectSlot()             │
│        │               └─ UiAutomation.findNodeByKeyword()  │
│        │               └─ UiClicker                         │
│        ▼                                                    │
│   CONFIRM_BOOKING ──► BookingConfirmation.handleConfirmation│
│        │               └─ Detects: BOOK NOW                 │
│        │               └─ Detects: PROCEED WITH BOOKING     │
│        │               └─ Detects: MARK ATTENDANCE          │
│        │               └─ Detects: LEAVE WAITLIST           │
│        ▼                                                    │
│   BOOKING_CONFIRMED / FAILED                                │
│        │                                                    │
│        ▼                                                    │
│   NotificationHelper ──► Success / Waitlisted / Failed      │
│   BookingLogStore    ──► Persist outcome                    │
│   BookingManager.reset()                                    │
└─────────────────────────────────────────────────────────────┘
```

---

## Layer Breakdown

### 1. User Layer — `ui/`
The configuration and monitoring interface. Four Activities, each a separate screen navigated via explicit `Intent`.

| Screen | Responsibility |
|--------|---------------|
| `MainActivity` | Dashboard — agent toggle, next booking plan, navigation |
| `WeeklyScheduleActivity` | Configure workout + slot per day of week |
| `OverrideActivity` | Set a one-time override for the next booking only |
| `BookingLogsActivity` | View history of all booking outcomes |

The UI layer only reads and writes to the Config layer. It has no direct dependency on the automation or execution layers.

---

### 2. Config Layer — `config/`
All persistence. Single DataStore file (`cult_agent_prefs`) shared across two stores via `AppDataStore.kt`.

```
cult_agent_prefs (DataStore<Preferences>)
│
├── weekly_schedule     → JSON: Map<DayOfWeek, DaySchedule>
├── override_booking    → JSON: OverrideBooking?
├── agent_enabled       → Boolean (default: true)
└── booking_logs        → JSON: List<BookingLog> (max 30)
```

**Strategy Resolver** (`ScheduleStore.resolveBookingPlan()`):
```
targetDate = today + 4 days

Priority chain:
1. Override      → if set, use it and clear after execution
2. WeeklySchedule → look up targetDate.dayOfWeek
3. Default        → hardcoded fallback (same as DEFAULT_SCHEDULE)

Returns: Triple<WorkoutType, String, String>
         (workoutType, slotTime, dateLabel)
```

---

### 3. Execution Layer — `execution/` + `scheduler/`
Manages scheduling, state, and the hand-off to automation.

**Alarm chain:**
```
AlarmScheduler.scheduleAlarms()
    │
    ├── setExactAndAllowWhileIdle(8:00 PM)  → AgentReceiver(PREVIEW)
    └── setExactAndAllowWhileIdle(10:05 PM) → AgentReceiver(EXECUTE)
```

**BAL (Background Activity Launch) strategy:**

Android 14+ blocks `startActivity()` from background services. CultAgent resolves this by launching the Cult app directly inside `AgentReceiver.onReceive()` which runs within the AlarmManager-granted BAL exemption window.

```
❌ ForegroundService.startActivity()  → BLOCKED on Android 14+
✅ BroadcastReceiver.onReceive()      → BAL EXEMPT when fired by AlarmManager
```

**BookingManager state machine:**
```
IDLE
 └─► WAITING_FOR_APP    (set by AgentReceiver before Cult launches)
      └─► FIND_BOOK_CLASS
           └─► SELECT_DATE
                └─► SELECT_WORKOUT
                     └─► CONFIRM_BOOKING
                          ├─► BOOKING_CONFIRMED → reset()
                          └─► FAILED            → reset()
```

State is read by `CultAccessibilityService` on every accessibility event. `currentPlan` is set once at `startBooking()` and read by all automation steps — no hardcoded values anywhere in the automation layer.

---

### 4. Automation Layer — `automation/`
Drives the Cult app UI using the Accessibility Service API. Fires on `TYPE_WINDOW_STATE_CHANGED` and `TYPE_WINDOW_CONTENT_CHANGED` events scoped to `fit.cure.android` only.

**Node search strategy:**
```
findNodeByKeyword(root, keyword)
    │
    ├── Checks node.text (uppercase)
    ├── Checks node.contentDescription (uppercase)
    ├── Recurses into all children
    └── Returns first match regardless of clickability

clickNode(node)
    └── findClickableParent(node)
         └── Walks up parent chain until isClickable = true
              └── performAction(ACTION_CLICK)
```

**Concurrency guard:**

`TYPE_WINDOW_CONTENT_CHANGED` fires on every scroll, animation, and text update. Without a guard, each state block would execute dozens of times per second. `isStepInProgress` prevents re-entry:

```kotlin
if (isStepInProgress) return
isStepInProgress = true
// ... do step ...
isStepInProgress = false
```

**Confirmation detection priority:**
```
1. PROCEED WITH BOOKING  → click through (intermediate screen)
2. BOOK NOW              → click (final booking)
3. LEAVE WAITLIST        → waitlisted outcome
   WAITLISTED
   YOU ARE WAITLISTED
4. MARK ATTENDANCE       → success outcome
```

---

## Data Flow — Full Booking Run

```
10:05 PM
    │
    AlarmManager fires PendingIntent
    │
    AgentReceiver.onReceive(EXECUTE)
    │
    ├── ScheduleStore.getAgentEnabledFlow().first()
    │       └── agent OFF? → exit
    │
    ├── ScheduleStore.resolveBookingPlan()
    │       └── returns (WorkoutType.HRX, "7:00 AM", "14 Mar 2026")
    │
    ├── BookingManager.startBooking(plan)
    │       └── currentPlan = plan
    │           currentState = WAITING_FOR_APP
    │
    ├── ScheduleStore.clearOverride()
    │
    ├── context.startActivity(Cult app)   ← BAL exempt
    │
    └── context.startForegroundService(LaunchService)

    Cult app opens
    │
    CultAccessibilityService.onAccessibilityEvent()
    │
    WAITING_FOR_APP → FIND_BOOK_CLASS
    │
    UiScanner.findBookClassNode()
    │       └── matched keyword → "book"
    │
    UiAutomation.clickNode(bookNode)
    │
    SELECT_DATE
    │
    DateSelector.selectDate("14", "SAT")
    │
    SELECT_WORKOUT
    │
    SlotSelector.selectSlot("7:00 AM", "HRX")
    │
    CONFIRM_BOOKING
    │
    BookingConfirmation.handleConfirmation()
    │       └── MARK ATTENDANCE detected
    │
    NotificationHelper.notifySuccess()
    BookingLogStore.logSuccess()
    BookingManager.reset()
```

---

## Key Design Decisions

### Why Accessibility Service and not an HTTP API?
Cult.fit has no public API. The Accessibility Service is the only reliable way to automate in-app UI actions on Android without root.

### Why AlarmManager and not WorkManager?
WorkManager does not guarantee exact execution times — it can defer jobs based on battery and Doze mode. `AlarmManager.setExactAndAllowWhileIdle()` fires at the exact scheduled time even in Doze mode. For a booking that must happen at exactly 10:05 PM, WorkManager is not suitable.

### Why DataStore and not SharedPreferences?
DataStore provides coroutine-safe async reads and writes with Flow-based observation. SharedPreferences has known thread-safety issues and no Flow support. The UI layer uses `.collect {}` to react to schedule changes in real time — this requires Flow.

### Why `.first()` and not `.collect {}` in AgentReceiver?
DataStore flows are infinite streams. `.collect {}` never returns, causing the `goAsync()` coroutine to hang beyond the 10-second BroadcastReceiver timeout, triggering an ANR. `.first()` takes one emission and returns immediately — correct for one-shot reads.

### Why separate Activities and not Fragments?
Four fixed screens with no dynamic navigation requirements. Separate Activities are lighter — no NavController, no nav graph, no back stack management. Each screen is self-contained.

---

## File Dependency Map

```
AppDataStore.kt
    ├── ScheduleStore.kt
    └── BookingLogStore.kt

BookingManager.kt
    ├── AgentReceiver.kt       (writes plan + state)
    └── CultAccessibilityService.kt  (reads plan + state)

ScheduleStore.kt
    ├── AgentReceiver.kt       (resolves plan)
    ├── MainActivity.kt        (observes flows)
    ├── WeeklyScheduleActivity.kt
    └── OverrideActivity.kt

BookingLogStore.kt
    ├── BookingConfirmation.kt (logs success + waitlisted)
    ├── CultAccessibilityService.kt  (logs failed)
    └── BookingLogsActivity.kt (reads logs)

NotificationHelper.kt
    ├── BookingConfirmation.kt
    └── CultAccessibilityService.kt

WorkoutType.kt
    ├── ScheduleStore.kt
    ├── WeeklyScheduleActivity.kt
    └── OverrideActivity.kt
```

---

## Failure Modes

| Failure | Detection | Response |
|---------|-----------|----------|
| Cult app not installed | `getLaunchIntentForPackage()` returns null | `notifyFailure()` + `FAILED` state |
| Book class node not found | `UiScanner` returns null | `UiTreeLogger.logTree()` dumps UI tree to logcat |
| Node found but click fails | `clickNode()` returns false | Log error, retry on next event |
| Confirmation screen never appears | `CONFIRM_BOOKING` state never advances | `FAILED` state on timeout (future) |
| Slot full | `LEAVE WAITLIST` node detected | `notifyWaitlisted()` + log + `BOOKING_CONFIRMED` |
| Exact alarm permission revoked | `canScheduleExactAlarms()` returns false | Log error, exit gracefully |
| Agent disabled | `getAgentEnabledFlow().first()` = false | Exit `AgentReceiver` without launching |
| Device rebooted | `BootReceiver.onReceive()` | `AlarmScheduler.scheduleAlarms()` re-registers both alarms |

---

## Constraints and Limitations

| Constraint | Detail |
|-----------|--------|
| Single device | No sync, no cloud, personal use only |
| Single Cult center | `fit.cure.android` package only |
| Cult UI dependency | Any Cult app update may change node text — mitigated by keyword fallback list in `UiScanner` and `UiTreeLogger` for diagnosis |
| Android version | minSdk 26 (Android 8), targetSdk 36 (Android 14+) |
| BAL restriction | Cult app must be launched from `BroadcastReceiver.onReceive()` only — not from a Service |
| DataStore thread safety | All reads/writes must be from coroutines — never from main thread directly |