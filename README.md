# Library Management System

A fully-featured Library Management System implemented in Java, demonstrating **OOP principles**, **SOLID design**, and multiple **design patterns**.

---

## Project Structure

```
src/
├── Entities/                   ← Domain models
│   ├── Book.java
│   ├── BookStatus.java         (enum: AVAILABLE, BORROWED, RESERVED)
│   ├── Patron.java
│   ├── LendingRecord.java
│   ├── Reservation.java
│   └── Branch.java
│
├── repositories/               ← Data access (Dependency Inversion)
│   ├── BookRepository.java             (interface)
│   ├── PatronRepository.java           (interface)
│   ├── LendingRepository.java          (interface)
│   ├── ReservationRepository.java      (interface)
│   ├── BranchRepository.java           (interface)
│   ├── InMemoryBookRepository.java
│   ├── InMemoryPatronRepository.java
│   ├── InMemoryLendingRepository.java
│   ├── InMemoryReservationRepository.java
│   └── InMemoryBranchRepository.java
│
├── services/                   ← Business logic (Single Responsibility)
│   ├── BookService.java
│   ├── PatronService.java
│   ├── LendingService.java     ← Observable (fires events to Observers)
│   ├── BranchService.java
│   ├── ReservationService.java
│   └── RecommendationService.java
│
├── observers/                  ← Observer Pattern
│   ├── LibraryEventObserver.java       (interface)
│   ├── LogNotificationObserver.java
│   └── EmailNotificationObserver.java
│
├── factories/                  ← Factory Pattern
│   ├── BookFactory.java
│   └── PatronFactory.java
│
├── strategies/                 ← Strategy Pattern
│   ├── RecommendationStrategy.java     (interface)
│   ├── BorrowingHistoryStrategy.java   (genre/author affinity)
│   └── PopularityStrategy.java         (most-borrowed globally)
│
└── LibraryManagement.java      ← Entry point + end-to-end demo
```

---

## Features Implemented

### Core
| Feature | Description |
|---|---|
| **Book Management** | Add, remove, update books; search by title, author, or ISBN |
| **Patron Management** | Register patrons, update info, track borrowing history |
| **Lending** | Checkout and return with full status tracking |
| **Inventory** | Real-time count of available vs borrowed books |

### Optional Extensions
| Feature | Description |
|---|---|
| **Multi-branch** | Assign books to branches; transfer available books between branches |
| **Reservation System** | Reserve borrowed books; FIFO queue; patron notified on return |
| **Recommendation System** | Swappable algorithms: history-based affinity or global popularity |

---

## Design Patterns

### 1. Observer Pattern
`LendingService` is the **Observable**. On checkout, return, or availability events it notifies all registered `LibraryEventObserver` implementations:
- `LogNotificationObserver` — logs events via `java.util.logging`
- `EmailNotificationObserver` — simulates sending email notifications

```java
lendingService.addObserver(new LogNotificationObserver());
lendingService.addObserver(new EmailNotificationObserver());
```

### 2. Factory Pattern
`BookFactory` and `PatronFactory` centralise object creation, validation, and default-value assignment, keeping constructors off the caller side.

```java
Book b = BookFactory.create("978-...", "1984", "George Orwell", 1949, "Dystopia");
Patron p = PatronFactory.createWithId("P001", "Alice", "alice@email.com", "555-0101");
```

### 3. Strategy Pattern
`RecommendationService` delegates to a pluggable `RecommendationStrategy`. The algorithm can be hot-swapped at runtime without changing the service.

```java
recommendationService.setStrategy(new BorrowingHistoryStrategy(allBooks)); // genre/author affinity
recommendationService.setStrategy(new PopularityStrategy());               // global popularity
```

---

## OOP & SOLID Principles

| Principle | How Applied |
|---|---|
| **Single Responsibility** | Each service class manages exactly one domain concern |
| **Open/Closed** | New observers or strategies can be added without modifying existing classes |
| **Liskov Substitution** | All repository implementations are substitutable via their interfaces |
| **Interface Segregation** | Repository interfaces are small and purpose-specific |
| **Dependency Inversion** | Services depend on repository **interfaces**, not concrete implementations |
| **Encapsulation** | Entity fields are private; mutable state is only changed through controlled methods |
| **Polymorphism** | Observers and strategies are invoked through interfaces |
| **Inheritance** | `Reservation.ReservationStatus` and `BookStatus` enums model domain states |

---

## How to Run

### Compile
```bash
cd src
javac -encoding UTF-8 \
  Entities/*.java repositories/*.java observers/*.java \
  factories/*.java strategies/*.java services/*.java \
  LibraryManagement.java
```

### Run
```bash
java LibraryManagement
```

The demo will execute an end-to-end scenario covering all features and print timestamped log output to the console.

---

## Logging

All important events are logged via `java.util.logging` with a custom `[HH:mm:ss] [LEVEL  ] message` format. Log levels used:

| Level | Usage |
|---|---|
| `INFO` | Normal operations (checkout, return, add book, etc.) |
| `WARNING` | Expected error conditions demonstrated in the demo |
| `FINE` | Factory creation trace (verbose) |
