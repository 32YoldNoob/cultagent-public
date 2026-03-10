### PRD header

- **Product / Feature name:** CultAgent
- **Owner:** Soma Mohanty
- **Status:** Draft
- **Target date:**
- **Last updated:** March 3, 2026

---

### 1. Product Overview

CultAgent is a semi-autonomous Android booking assistant that automatically books Cult classes at **10:05 PM**, targeting bookings **4 days in advance**. It uses a configurable **weekly schedule** with an optional **one-time override** and provides preview plus success/failure notifications.

---

### 2. Problem Statement

Cult bookings open at **10:05 PM** and desirable slots fill quickly. Users must stay awake nightly and act fast to secure preferred classes. CultAgent automates booking so users reliably get preferred workouts without daily effort.

---

### 3. Goals

#### Primary goals

- Automatically book classes at **10:05 PM**.
- Support a configurable **weekly schedule**.
- Support a **one-time override** for the next booking only.
- Send an **8:00 PM preview notification**.
- Send clear **success/failure notifications**.
- Provide a manual **ON/OFF** control.

#### Non-goals (v1)

- Multi-user support.
- Multi-device sync.
- AI recommendations.
- Multi-center booking.
- Cross-platform support.

---

### 4. User flows

#### Core flow

1. User configures a weekly schedule (workout type + time) per day.
2. At **8:00 PM**, CultAgent sends a preview of the upcoming booking.
3. At **10:05 PM**, CultAgent executes booking for **targetDate = today + 4 days**.
4. User receives a success notification on completion.

#### Override / exception flow

1. Before **10:05 PM**, user sets a one-time override (workout + time).
2. At **10:05 PM**, override is used for that run.
3. Override auto-clears after the booking attempt.
4. User receives success/failure notification.

---

### 5. Functional requirements

- **FR1 — Weekly schedule:** User can configure a weekly schedule for all 7 days (WorkoutType + SlotTime).
- **FR2 — One-time override:** User can set a one-time override for the next booking only.
- **FR3 — Booking strategy resolver:** Determine booking choice using:
    - targetDate = today + 4 days
    - Priority: Override > Weekly Schedule > Default
- **FR4 — Preview notification:** Send a preview notification at **8:00 PM** showing what will be booked.
- **FR5 — Deterministic execution engine:** Execute booking using a deterministic set of UI actions:
    - Launch app → Click Book → Swipe 3 times → Select workout → Select slot → Click BOOK NOW
- **FR6 — Failure notifications:** On any failure, notify user with a clear reason where possible.
- **FR7 — Agent ON/OFF:** Provide a manual ON/OFF switch that fully disables execution when OFF.

---

### 6. Data model

- **WeeklySchedule**
    - DayOfWeek
    - WorkoutType
    - SlotTime
- **OverrideBooking**
    - WorkoutType
    - SlotTime
    - TargetDate

---

### 7. Architecture / approach (high level)

- UI Layer → Config Layer (DataStore) → Strategy Resolver → Execution Engine → Accessibility automation

---

### 8. Risks and mitigations

- **Risk:** Cult UI redesign breaks the deterministic steps.
    - **Mitigation:** Add version checks, step fallbacks, and fast update process for selectors.
- **Risk:** Scroll behavior changes make “swipe 3 times” unreliable.
    - **Mitigation:** Detect element presence instead of fixed swipes where possible.
- **Risk:** Accessibility restrictions or OEM limitations block automation.
    - **Mitigation:** Provide setup checks and clear guidance; fail fast with actionable errors.

---

### 9. Milestones (optional)

- v1 internal test: weekly schedule + execution engine
- v1 beta: preview + notifications + override + ON/OFF
- v1 launch: hardening + reliability improvements

---

### 10. Future roadmap

- Cloud confirmation.
- Logs dashboard.
- Multi-center fallback.
- AI recommendations.