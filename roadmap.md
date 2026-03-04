# CultAgent Product Roadmap

This roadmap outlines the planned evolution of CultAgent from a deterministic personal automation tool to a fully configurable intelligent booking assistant.

The roadmap is organized into milestones focused on **stability, usability, automation robustness, and long-term extensibility**.

---

# Guiding Principles

CultAgent development follows these principles:

• Deterministic automation over fragile heuristics  
• Minimal UI surface area  
• Reliable execution at booking time (10:05 PM)  
• Full transparency to the user through notifications  
• Incremental evolution with strong observability  

---

# Version Roadmap

---

# v1.0 — Deterministic Booking Engine (MVP)

Goal: Deliver a stable automated booking system.

### Core Features

• Exact alarm scheduling for preview and execution  
• Automated Cult app launch  
• Accessibility navigation automation  
• Deterministic swipe-based date navigation  
• Workout type selection  
• Slot time selection  
• Booking confirmation detection  

### Notifications

• 8:00 PM preview notification  
• 10:05 PM execution notification  
• Success / failure feedback  

### Failure Handling

Detect and notify when:

• Workout not available  
• Slot unavailable  
• Waitlist only  
• App launch failure  
• Navigation timeout  

---

# v1.1 — Configurable Booking Preferences

Goal: Give users control over their schedule.

### Weekly Schedule Configuration

Users can define workout preferences per day.

Example:

| Day | Workout | Time |
|----|----|----|
| Mon | HRX | 8:00 AM |
| Tue | HRX | 7:00 AM |
| Wed | HRX | 8:00 AM |
| Thu | HRX | 7:00 AM |
| Fri | HRX | 8:00 AM |

---

### One-Time Override

User can override the next booking.

Example:
Next booking:
Workout: Yoga
Time: 7:00 AM

Override rules:

• Valid only for the next booking  
• Automatically cleared after execution  
• Takes priority over weekly schedule  

Priority order:
Override > Weekly Schedule > Default

---

# v1.2 — Booking Observability

Goal: Make automation transparent and debuggable.

### Features

• Booking history log  
• Execution timeline  
• Last booking attempt result  
• Timestamped error diagnostics  

Example log:
21:59 Preview generated
22:05 Cult app launched
22:05 Date selected
22:05 Workout found
22:05 Slot booked successfully

---

# v1.3 — Automation Stability Improvements

Goal: Make automation resilient to UI changes.

### Improvements

• UI navigation fallback strategies  
• adaptive scrolling for date selection  
• slot search retry mechanism  
• improved timeout handling  
• execution state recovery  

---

# v2.0 — Intelligent Booking Assistant

Goal: Move from deterministic automation to intelligent booking strategies.

### Features

• Multi-slot fallback booking

Example:
Try booking:

HRX 7:00 AM
HRX 8:00 AM
HRX 6:00 PM

---

### Smart Slot Discovery

Agent can dynamically detect available slots and choose the best match.

---

### Adaptive Workout Selection

If preferred workout unavailable:
HRX → Strength → S&C

---

# v2.1 — Multi-Center Booking

Goal: increase booking success rate.

Agent can attempt booking across multiple centers.

Example:
Primary Center
Secondary Center
Tertiary Center

---

# v2.2 — Remote Control Layer

Goal: allow booking configuration without opening the app.

### Features

• remote override trigger  
• remote schedule update  
• approval notifications  

---

# v3.0 — Cloud Intelligence Layer

Goal: evolve CultAgent into a full automation platform.

### Potential Capabilities

• booking analytics  
• slot availability prediction  
• adaptive booking strategies  
• ML-driven slot selection  

---

# Long Term Vision

CultAgent becomes a **general purpose fitness booking automation system** capable of supporting multiple platforms.

Potential integrations:

• Cult  
• ClassPass  
• Fittr  
• Gym-specific booking apps  

---

# Open Questions

Areas requiring future research:

• Compose UI automation reliability  
• Accessibility metadata limitations  
• Background execution limits on Android  
• Dynamic UI changes in Cult app  

---

# Contribution Philosophy

The project follows a **product-driven development approach**:

1. Product specification (PRD)
2. Wireframe design
3. Architecture definition
4. Implementation
5. Observability and iteration

---

# Current Status
PRD ✓ Completed
Wireframes ✓ Completed
Automation Engine In Progress
UI Configuration Planned
Observability Planned

---

# Immediate Next Milestones

1. Implement weekly schedule UI  
2. Implement override UI  
3. Persist configuration using DataStore  
4. Implement booking strategy resolver  
5. Connect UI configuration with execution engine  

---

# Maintainer

CultAgent is currently a personal engineering project exploring:

• deterministic automation systems  
• Android accessibility frameworks  
• product-driven development  
• mobile automation architecture
