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

## Class Diagram

```mermaid
classDiagram

    %% ── Entities ──────────────────────────────────────────────────────────────

    class Book {
        -String isbn
        -String title
        -String author
        -int publicationYear
        -String genre
        -BookStatus status
        -String branchId
        -int borrowCount
        +getIsbn() String
        +getStatus() BookStatus
        +setStatus(BookStatus)
        +incrementBorrowCount()
    }

    class BookStatus {
        <<enumeration>>
        AVAILABLE
        BORROWED
        RESERVED
    }

    class Patron {
        -String patronId
        -String name
        -String email
        -String phone
        -List~String~ borrowingHistory
        -List~String~ currentBorrows
        +addCurrentBorrow(String)
        +removeCurrentBorrow(String)
        +getBorrowingHistory() List~String~
    }

    class LendingRecord {
        -String recordId
        -String isbn
        -String patronId
        -LocalDate checkoutDate
        -LocalDate returnDate
        -String branchId
        +markReturned()
        +isReturned() boolean
    }

    class Reservation {
        -String reservationId
        -String isbn
        -String patronId
        -LocalDate reservationDate
        -ReservationStatus status
        +setStatus(ReservationStatus)
    }

    class ReservationStatus {
        <<enumeration>>
        PENDING
        FULFILLED
        CANCELLED
    }

    class Branch {
        -String branchId
        -String name
        -String address
    }

    Book --> BookStatus : has status
    Reservation --> ReservationStatus : has status
    LendingRecord ..> Book : references isbn
    LendingRecord ..> Patron : references patronId
    Reservation ..> Book : references isbn
    Reservation ..> Patron : references patronId
    Book ..> Branch : assigned to branchId

    %% ── Repositories ──────────────────────────────────────────────────────────

    class BookRepository {
        <<interface>>
        +save(Book)
        +delete(String)
        +findByIsbn(String) Optional~Book~
        +findByTitle(String) List~Book~
        +findByAuthor(String) List~Book~
        +findByBranch(String) List~Book~
        +findAll() List~Book~
    }

    class PatronRepository {
        <<interface>>
        +save(Patron)
        +delete(String)
        +findById(String) Optional~Patron~
        +findAll() List~Patron~
    }

    class LendingRepository {
        <<interface>>
        +save(LendingRecord)
        +findActiveByIsbn(String) Optional~LendingRecord~
        +findByPatron(String) List~LendingRecord~
        +findAll() List~LendingRecord~
    }

    class ReservationRepository {
        <<interface>>
        +save(Reservation)
        +findNextPendingByIsbn(String) Optional~Reservation~
        +findByPatron(String) List~Reservation~
        +findAll() List~Reservation~
    }

    class BranchRepository {
        <<interface>>
        +save(Branch)
        +findById(String) Optional~Branch~
        +findAll() List~Branch~
    }

    class InMemoryBookRepository {
        -Map~String,Book~ store
    }
    class InMemoryPatronRepository {
        -Map~String,Patron~ store
    }
    class InMemoryLendingRepository {
        -Map~String,LendingRecord~ store
    }
    class InMemoryReservationRepository {
        -Map~String,Reservation~ store
    }
    class InMemoryBranchRepository {
        -Map~String,Branch~ store
    }

    BookRepository <|.. InMemoryBookRepository : implements
    PatronRepository <|.. InMemoryPatronRepository : implements
    LendingRepository <|.. InMemoryLendingRepository : implements
    ReservationRepository <|.. InMemoryReservationRepository : implements
    BranchRepository <|.. InMemoryBranchRepository : implements

    %% ── Services ──────────────────────────────────────────────────────────────

    class BookService {
        -BookRepository bookRepository
        +addBook(Book)
        +removeBook(String)
        +updateBook(String, ...)
        +searchByIsbn(String) Optional~Book~
        +searchByTitle(String) List~Book~
        +searchByAuthor(String) List~Book~
        +countAvailable() long
        +countBorrowed() long
    }

    class PatronService {
        -PatronRepository patronRepository
        -LendingRepository lendingRepository
        +addPatron(Patron)
        +updatePatron(String, ...)
        +removePatron(String)
        +getBorrowingHistory(String) List~LendingRecord~
    }

    class LendingService {
        -BookRepository bookRepository
        -PatronRepository patronRepository
        -LendingRepository lendingRepository
        -ReservationRepository reservationRepository
        -List~LibraryEventObserver~ observers
        +checkoutBook(String, String) LendingRecord
        +returnBook(String, String) LendingRecord
        +addObserver(LibraryEventObserver)
        +removeObserver(LibraryEventObserver)
    }

    class BranchService {
        -BranchRepository branchRepository
        -BookRepository bookRepository
        +addBranch(Branch)
        +assignBookToBranch(String, String)
        +transferBook(String, String, String)
        +getBooksAtBranch(String) List~Book~
    }

    class ReservationService {
        -ReservationRepository reservationRepository
        -BookRepository bookRepository
        -PatronRepository patronRepository
        +reserveBook(String, String) Reservation
        +cancelReservation(String)
        +getReservationsForPatron(String) List~Reservation~
    }

    class RecommendationService {
        -BookRepository bookRepository
        -PatronRepository patronRepository
        -RecommendationStrategy strategy
        +setStrategy(RecommendationStrategy)
        +recommend(String, int) List~Book~
    }

    BookService --> BookRepository : depends on
    PatronService --> PatronRepository : depends on
    PatronService --> LendingRepository : depends on
    LendingService --> BookRepository : depends on
    LendingService --> PatronRepository : depends on
    LendingService --> LendingRepository : depends on
    LendingService --> ReservationRepository : depends on
    BranchService --> BranchRepository : depends on
    BranchService --> BookRepository : depends on
    ReservationService --> ReservationRepository : depends on
    ReservationService --> BookRepository : depends on
    ReservationService --> PatronRepository : depends on
    RecommendationService --> BookRepository : depends on
    RecommendationService --> PatronRepository : depends on

    %% ── Observer Pattern ──────────────────────────────────────────────────────

    class LibraryEventObserver {
        <<interface>>
        +onBookAvailable(Book, Patron)
        +onBookCheckedOut(Book, Patron)
        +onBookReturned(Book, Patron)
    }

    class LogNotificationObserver {
        +onBookAvailable(Book, Patron)
        +onBookCheckedOut(Book, Patron)
        +onBookReturned(Book, Patron)
    }

    class EmailNotificationObserver {
        +onBookAvailable(Book, Patron)
        +onBookCheckedOut(Book, Patron)
        +onBookReturned(Book, Patron)
    }

    LibraryEventObserver <|.. LogNotificationObserver : implements
    LibraryEventObserver <|.. EmailNotificationObserver : implements
    LendingService --> LibraryEventObserver : notifies

    %% ── Factory Pattern ───────────────────────────────────────────────────────

    class BookFactory {
        <<utility>>
        +create(String, String, String, int, String) Book$
        +createWithAutoIsbn(String, String, int, String) Book$
    }

    class PatronFactory {
        <<utility>>
        +create(String, String, String) Patron$
        +createWithId(String, String, String, String) Patron$
    }

    BookFactory ..> Book : creates
    PatronFactory ..> Patron : creates

    %% ── Strategy Pattern ──────────────────────────────────────────────────────

    class RecommendationStrategy {
        <<interface>>
        +recommend(Patron, List~Book~, int) List~Book~
    }

    class BorrowingHistoryStrategy {
        -Map~String,Book~ isbnIndex
        +recommend(Patron, List~Book~, int) List~Book~
    }

    class PopularityStrategy {
        +recommend(Patron, List~Book~, int) List~Book~
    }

    RecommendationStrategy <|.. BorrowingHistoryStrategy : implements
    RecommendationStrategy <|.. PopularityStrategy : implements
    RecommendationService --> RecommendationStrategy : delegates to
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
Book b = BookFactory.create("978-0-13-468599-1", "Clean Code", "Robert C. Martin", 2008, "Software Engineering");
Patron p = PatronFactory.createWithId("P001", "Anand", "anand@email.com", "555-0101");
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
