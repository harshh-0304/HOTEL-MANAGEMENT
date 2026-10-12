# 🏨 Enterprise Hotel Management System

A high-performance, object-oriented console application developed in Java for managing hotel properties, guest room inventory, multi-tier reservations, dynamic billing with tax calculations, and CSV persistence.

---

## ✨ Features

- **🏨 Multi-Property Hotel Management**: Register, monitor, search, and remove hotel properties with real-time room capacity tracking.
- **🛏️ Multi-Tier Room Configurations**:
  - `Standard Room` (1.0x rate)
  - `Deluxe Room` (1.4x rate with mini-bar & city view)
  - `Executive Suite` (2.0x rate with breakfast & lounge access)
  - `Presidential Suite` (3.5x rate with butler service & spa access)
- **📋 Guest Reservation Lifecycle**: Safe room allocation, concurrent capacity synchronization, guest profile management, and instant check-out processing.
- **🧾 Billing & Invoicing Engine**: Itemized receipt calculation with Hospitality Tax (12%) and corporate promo codes (`WELCOME10`, `VIP20`, `LONGSTAY15`).
- **📊 Real-time Analytics Dashboard**: Total capacity, active guests, property occupancy rates, and cumulative revenue tracking.
- **💾 CSV Persistence Layer**: Export and bootstrap hotel property inventories from structured CSV datasets.
- **🛡️ Defensive Input Validation**: Bulletproof console parsing to prevent `InputMismatchException` and Scanner buffer crashes.

---

## 🏛️ Architecture

```
HOTEL-MANAGEMENT/
├── src/
│   ├── model/
│   │   ├── Hotel.java          # Hotel property entity & capacity tracking
│   │   ├── Guest.java          # Guest profile and contact credentials
│   │   ├── RoomType.java       # Tier enum with pricing multipliers
│   │   ├── Booking.java        # Reservation transaction model
│   │   └── PaymentStatus.java  # Payment lifecycle state
│   ├── service/
│   │   ├── HotelService.java      # Property operations interface
│   │   ├── HotelServiceImpl.java  # Thread-safe implementation
│   │   ├── BookingService.java    # Reservation operations interface
│   │   ├── BookingServiceImpl.java# Synchronized room allocation
│   │   ├── BillingService.java    # Invoice & promo calculation
│   │   └── SearchService.java     # Search and filter queries
│   ├── storage/
│   │   └── DataPersistence.java   # CSV serialization engine
│   ├── ui/
│   │   └── ConsoleUI.java         # Formatted tables & banner displays
│   └── util/
│       └── InputValidator.java    # Safe reader and input sanitizers
├── test/
│   └── HotelManagementTest.java   # Unit & integration test suite
├── data/
│   └── hotels.csv                 # Persistent property database
├── HotelManagement.java           # Application entry point
├── Makefile                       # Build automation script
└── pom.xml                        # Maven configuration
```

---

## 🚀 Quick Start

### 1. Build and Run via Make
```bash
make run
```

### 2. Run Test Suite
```bash
make test
```

### 3. Manual Compilation with javac
```bash
# Compile all source files
javac -d bin src/model/*.java src/service/*.java src/storage/*.java src/ui/*.java src/util/*.java HotelManagement.java

# Execute main class
java -cp bin HotelManagement
```

---

## 🧪 Promo Codes

| Code | Discount | Description |
|---|---|---|
| `WELCOME10` | 10% Off | First-time guest reservation discount |
| `LONGSTAY15` | 15% Off | Extended stays (7+ nights) |
| `VIP20` | 20% Off | Corporate and VIP partner discount |

---

## 👨‍💻 Author

- **Harsh Jadav** ([GitHub: harshh-0304](https://github.com/harshh-0304))
- License: MIT
