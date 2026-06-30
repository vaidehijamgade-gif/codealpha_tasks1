# CodeAlpha Java Tasks (`codealpha_tasks`)

Welcome to the **CodeAlpha Tasks** suite. This repository contains four distinct, high-quality, and interactive Java applications designed using robust Object-Oriented Programming (OOP) design patterns and sleek Swing Graphical User Interfaces (GUIs) styled in a modern dark-mode aesthetic.

---

## Table of Contents
1. [Task 1: Student Grade Tracker](#task-1-student-grade-tracker)
2. [Task 2: Stock Trading Platform](#task-2-stock-trading-platform)
3. [Task 3: Artificial Intelligence Chatbot](#task-3-artificial-intelligence-chatbot)
4. [Task 4: Hotel Reservation System](#task-4-hotel-reservation-system)
5. [Prerequisites & Running Locally](#prerequisites--running-locally)

---

### Task 1: Student Grade Tracker
An application built to input, monitor, and analyze student academic grades.
- **Key Features**:
  - Live data insertion: Add student profiles and courses with custom numerical scores.
  - Automatic statistics calculation: Dynamic computation of class average, highest student score, and lowest student score.
  - Interactive grid: Visualizes a dynamic table with entered grades.
  - Custom Grade Distribution Graph: Implements a 2D Graphics bar chart separating scores into GPA letter ranges (A, B, C, F) in real-time.
- **Codebase Path**: [GradeTracker.java](file:///C:/Users/Dell/.gemini/antigravity/scratch/codealpha_tasks/Task1_GradeTracker/src/GradeTracker.java)

---

### Task 2: Stock Trading Platform
A simulated market environment supporting asset transactions, live price ticks, and portfolio tracking.
- **Key Features**:
  - Live Ticker: Background Timer generates random fluctuations for five stock symbols (AAPL, GOOGL, TSLA, MSFT, AMZN) every 2.5 seconds.
  - Buy/Sell mechanics: Deducts cash balance and updates stock volume holdings accordingly with transaction log feedback.
  - Price Trend Charts: 2D custom-rendered line chart depicting the historical price trends (last 20 updates) of selected stock tickers.
  - File Persistence: Automatically saves and retrieves portfolio assets (cash, owned shares) from a local `portfolio_data.txt` file.
- **Codebase Path**: [StockTradingPlatform.java](file:///C:/Users/Dell/.gemini/antigravity/scratch/codealpha_tasks/Task2_StockTrading/src/StockTradingPlatform.java)

---

### Task 3: Artificial Intelligence Chatbot
An interactive chat companion supporting Natural Language Processing (NLP) heuristics and dynamic knowledge training.
- **Key Features**:
  - Chat Bubble Layout: Styled vertical conversation view replicating standard chat platforms.
  - Heuristic Similarity Matcher: Tokenizes and scores user input tokens against keywords using Jaccard-style token similarity ratios to choose best response matches.
  - Interactive Training Pane: User-facing training dialog box enabling the direct definition of new trigger keywords and custom bot responses at runtime.
  - Realistic Typing Animation: Emulates server/thinking latency using a 1-second delay accompanied by a "typing..." status indicator.
- **Codebase Path**: [AIChatbot.java](file:///C:/Users/Dell/.gemini/antigravity/scratch/codealpha_tasks/Task3_AIChatbot/src/AIChatbot.java)

---

### Task 4: Hotel Reservation System
A front-desk reservation management dashboard tracking rooms, booking logs, and payment states.
- **Key Features**:
  - Room Status Grid: Grid representation of hotel layouts grouped into categories (Standard, Deluxe, Suite) color-coded by occupancy (Green for Available, Red for Booked).
  - Booking & Filtering Wizard: Dynamic category filtering alongside a booking dialog.
  - Credit Card Payment Simulation: Simulates transactional card authorization using a loading spinner dialog prior to finalizing reservations.
  - Cancellation & Management System: Live table listing active customer bookings with option to cancel bookings to free up rooms.
  - File Persistence: Preserves booking database and room statuses across restarts in `hotel_data.txt`.
- **Codebase Path**: [HotelReservationSystem.java](file:///C:/Users/Dell/.gemini/antigravity/scratch/codealpha_tasks/Task4_HotelReservation/src/HotelReservationSystem.java)

---

## Prerequisites & Running Locally

Ensure you have **Java Development Kit (JDK) 11 or higher** (JDK 17/21/26 recommended) installed.

### How to Compile & Run
Since each task is self-contained, you can compile and execute them individually:

#### Running Task 1 (Student Grade Tracker)
```bash
java Task1_GradeTracker/src/GradeTracker.java
```

#### Running Task 2 (Stock Trading Platform)
```bash
java Task2_StockTrading/src/StockTradingPlatform.java
```

#### Running Task 3 (AI Chatbot)
```bash
java Task3_AIChatbot/src/AIChatbot.java
```

#### Running Task 4 (Hotel Reservation System)
```bash
java Task4_HotelReservation/src/HotelReservationSystem.java
```

Alternatively, you can compile the classes into standard `.class` bytecodes:
```bash
javac -d bin Task1_GradeTracker/src/GradeTracker.java
java -cp bin Task1_GradeTracker.src.GradeTracker
```
