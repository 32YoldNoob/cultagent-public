# CultAgent

CultAgent is a semi-autonomous Android booking assistant that automatically books Cult fitness classes at **10:05 PM**, targeting the booking window **4 days in advance**.

The application eliminates the need for users to stay awake at 10:05 PM to secure their preferred workout slots.

CultAgent uses a deterministic automation engine powered by Android Accessibility Services to navigate the Cult app and complete bookings.

---

# Product Overview

CultAgent acts as a personal automation agent for Cult class bookings.

The system combines:

• A configurable weekly workout schedule  
• A one-time override system for the next booking  
• Deterministic UI automation  
• A preview notification system before execution  

The goal is to automate booking while still giving the user full control over scheduling decisions.

---

# Core Features

### Automated Booking
Automatically books classes exactly at **10:05 PM** when booking opens.

### Weekly Schedule Configuration
Users can configure workout type and time for each day of the week.

Example schedule:

| Day | Workout | Time |
|----|----|----|
| Mon | HRX | 8:00 AM |
| Tue | HRX | 7:00 AM |
| Wed | HRX | 8:00 AM |
| Thu | HRX | 7:00 AM |
| Fri | HRX | 8:00 AM |
| Sat | Max Strength | 8:00 AM |
| Sun | Recovery | 8:00 AM |

---

### One-Time Override
Users can override the next booking by selecting a different workout and slot time before execution.

Override rules:

- Applies only to the **next booking**
- Automatically cleared after execution attempt
- Takes priority over weekly schedule

Priority order:
Override > Weekly Schedule > Default

---

### Preview Notification

At **8:00 PM**, the agent sends a preview notification displaying:

• Target booking date  
• Workout type  
• Slot time  
• Whether the plan comes from weekly schedule or override  

---

### Deterministic Booking Engine

At **10:05 PM**, the agent executes the booking flow:

1. Launch Cult app
2. Navigate to "Book a cult class"
3. Swipe to the 4-day-ahead booking date
4. Select configured workout
5. Scroll to target slot time
6. Click **BOOK NOW**
7. Confirm booking result

---

### Failure Handling

The system notifies the user if booking fails due to:

• Workout not found  
• Slot unavailable  
• Waitlist full  
• Cult app launch failure  
• Accessibility navigation failure  

---

# Architecture

The system follows a layered architecture:
UI Layer
↓
Configuration Layer (DataStore)
↓
Booking Strategy Resolver
↓
Execution Engine
↓
Accessibility Automation


### Key Modules

| Module | Responsibility |
|------|------|
| UI Layer | User configuration screens |
| Config Layer | Weekly schedule + override storage |
| Strategy Resolver | Determines next booking plan |
| Execution Engine | Handles booking flow |
| Accessibility Layer | Automates UI interactions |

---

# Technology Stack

| Component | Technology |
|------|------|
| Platform | Android |
| Language | Kotlin |
| Storage | Jetpack DataStore |
| Automation | Android Accessibility Service |
| Scheduling | AlarmManager |
| Architecture | Modular layered architecture |

---

# Repository Structure
CultAgent/
│
├── app/ # Android application
│
├── docs/ # Product documentation
│ ├── PRD/
│ ├── wireframes/
│ ├── architecture/
│ └── decisions/
│
├── backend/ # Future cloud component
│
├── scripts/ # Development scripts
│
├── README.md
└── roadmap.md


---

# Development Setup

### Requirements

• Android Studio (latest stable)  
• Android SDK  
• Git  

---

### Clone Repository

---

# Development Setup

### Requirements

• Android Studio (latest stable)  
• Android SDK  
• Git  

---

### Clone Repository
git clone https://github.com/32YoldNoob/CultAgent.git

---

### Open Project

Open the project in **Android Studio**.

Gradle will automatically download dependencies.

---

### Run Application

Connect an Android device and run:
Run → app

---

# Permissions Required

CultAgent requires the following Android permissions:

• Accessibility Service  
• Notification Permission  
• Exact Alarm Scheduling  

These permissions are necessary for deterministic booking automation.

---

# Known Constraints

The Cult application is built using **Jetpack Compose**, which limits accessibility metadata exposure.

Because of this:

• View IDs are not available  
• UI text may not be accessible  
• Automation relies on deterministic navigation patterns  

---

# Roadmap

### v1
• Deterministic booking automation  
• Weekly schedule configuration  
• One-time override  

### v1.1
• Booking logs  
• Failure diagnostics  

### v2
• Cloud sync  
• Remote override approval  
• Multi-center fallback  

---

# Security

CultAgent does **not** store login credentials or sensitive user information.

All automation occurs locally on the device.

---

# License

Private project.

---

# Author

Created as a personal automation project exploring:

• mobile automation  
• Android accessibility frameworks  
• product-driven development  
