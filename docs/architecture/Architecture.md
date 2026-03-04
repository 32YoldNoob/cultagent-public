# CultAgent Architecture

This document describes the system architecture of CultAgent, a semi-autonomous Android agent that books Cult fitness classes when the booking window opens.

The system is designed to be **deterministic, observable, and resilient to UI automation constraints**.

---

# System Overview

CultAgent consists of four major layers:
User Interface Layer
↓
Configuration Layer
↓
Booking Strategy Resolver
↓
Execution Engine
↓
Accessibility Automation Layer

Each layer has a clearly defined responsibility.

---

# High Level Flow
User configures schedule
↓
Agent schedules alarms
↓
8:00 PM → Preview Notification
↓
10:05 PM → Execution Trigger
↓
Cult app launched
↓
Accessibility engine navigates UI
↓
Workout + slot selected
↓
Booking confirmation detected
↓
Success / Failure notification


---

# Component Architecture

## 1. UI Layer

Responsible for user configuration.

### Screens

- Agent Enable / Disable
- Weekly Schedule Configuration
- Override Next Booking
- Booking History

### Responsibilities

• Collect user preferences  
• Store configuration locally  
• Display booking status  

---

# 2. Configuration Layer

Stores booking preferences.

### Storage

Jetpack **DataStore**

### Stored Data

Weekly Schedule:


Monday → HRX 8:00 AM
Tuesday → HRX 7:00 AM
Wednesday → HRX 8:00 AM
Thursday → HRX 7:00 AM
Friday → HRX 8:00 AM


Override Booking:


Workout: Yoga
Time: 7:00 AM
Valid: next booking only


---

# 3. Booking Strategy Resolver

Determines the workout plan for the next booking.

Priority rules:


Override > Weekly Schedule > Default


Example:


Today: Monday
Override: None
Weekly Schedule: HRX 8:00 AM


Resolved booking:


HRX 8:00 AM


---

# 4. Scheduling Engine

Responsible for triggering automation at the correct time.

Uses:


AlarmManager


Two alarms are scheduled daily:

### Preview Alarm


Time: 8:00 PM
Purpose: Notify upcoming booking


Example notification:


Tonight 10:05 PM
HRX Workout
7:00 AM slot


---

### Execution Alarm


Time: 10:05 PM
Purpose: Execute booking automation


---

# 5. Execution Engine

Triggered at 10:05 PM.

Responsibilities:

• launch Cult app  
• initialize automation state  
• activate booking mode  

Entry point:


AgentReceiver


Execution flow:


AgentReceiver
↓
BookingManager
↓
AccessibilityService


---

# 6. Booking State Machine

The automation engine is driven by a deterministic state machine.

States:


IDLE
WAITING_FOR_APP
OPEN_BOOKING_PAGE
SCROLL_TO_TARGET_DATE
SELECT_WORKOUT
SELECT_SLOT
CONFIRM_BOOKING
DONE
FAILED


State transitions occur when expected UI signals are detected.

---

# State Flow


WAITING_FOR_APP
↓
OPEN_BOOKING_PAGE
↓
SCROLL_TO_TARGET_DATE
↓
SELECT_WORKOUT
↓
SELECT_SLOT
↓
CONFIRM_BOOKING
↓
DONE


---

# 7. Accessibility Automation Layer

Implemented using:


Android Accessibility Service


Responsibilities:

• observe UI changes  
• detect relevant nodes  
• perform clicks  
• perform scroll gestures  

Example UI interactions:

| Action | Trigger |
|------|------|
| Click "Book a cult class" | Home screen |
| Swipe dates horizontally | Date selection |
| Scroll slots vertically | Slot search |
| Click "BOOK NOW" | Confirmation screen |

---

# Navigation Strategy

Due to Compose UI limitations, the automation avoids fragile selectors.

Instead it relies on:

• deterministic navigation patterns  
• controlled swipe counts  
• known UI layout behavior  

Example:


3 horizontal swipes → target date


---

# Failure Detection

The system monitors for booking failures.

Examples:

| Failure | Detection |
|------|------|
| Workout not found | Node search timeout |
| Slot unavailable | Slot not present |
| Waitlist only | "JOIN WAITLIST" button |
| Navigation failure | Timeout state |

---

# Observability

Future versions will include:

• booking logs  
• execution timeline  
• diagnostic reporting  

Example log:


22:05 App launched
22:05 Booking page opened
22:05 Target date reached
22:05 HRX workout found
22:05 Slot booked successfully


---

# Security Model

CultAgent does **not** store:

• user credentials  
• payment information  
• sensitive personal data  

Automation runs locally on the device.

---

# Known Technical Constraints

The Cult app uses **Jetpack Compose UI**, which limits:

• view IDs  
• accessibility text exposure  

As a result automation relies on:

• deterministic navigation  
• structural UI patterns  

---

# Future Architecture Extensions

Planned improvements include:

### Multi-slot fallback engine


Primary slot
Secondary slot
Tertiary slot


---

### Multi-center booking

Attempt booking across multiple gyms.

---

### Cloud configuration layer

Allow remote override and schedule changes.

---

# Architecture Principles

CultAgent is designed with the following engineering principles:

• deterministic automation  
• minimal UI coupling  
• clear state machine logic  
• strong failure handling  
• product-driven design
