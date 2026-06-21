# Car Rental System

A Java console application for managing car rental operations — registering customers, maintaining a vehicle fleet, and booking vehicles by type and duration with **conflict-free scheduling** backed by a MySQL database.

## Features

- Register customers with email and driving-license validation
- Add vehicles to the fleet (hatchback, sedan, SUV, luxury, van, truck)
- Search for available vehicles by type and date range
- Book a vehicle for a given date range, with automatic overlap detection so the same vehicle can never be double-booked
- Automatic price calculation based on daily rate and rental duration
- View bookings by customer or view all bookings
- Cancel an existing booking

## Tech Stack

- Java 17
- MySQL 8 (via JDBC)
- Maven (build and dependency management)
- JUnit 5 (unit tests)

## Project Structure

```
car-rental-system/
├── pom.xml
├── database/
│   ├── schema.sql          # table definitions
│   └── sample_data.sql     # sample vehicles, customers, and one booking
├── src/
│   ├── main/
│   │   ├── java/com/carrental/
│   │   │   ├── model/      # Customer, Vehicle, Booking + enums
│   │   │   ├── dao/        # JDBC data access (CustomerDAO, VehicleDAO, BookingDAO)
│   │   │   ├── service/    # business logic & validation
│   │   │   ├── exception/  # ValidationException, BookingConflictException
│   │   │   ├── util/       # DateUtil, DBConnectionUtil
│   │   │   └── main/       # CarRentalApp (console entry point)
│   │   └── resources/
│   │       └── db.properties
│   └── test/
│       └── java/com/carrental/service/BookingServiceTest.java
└── README.md
```

## Database Design

```mermaid
erDiagram
    CUSTOMERS ||--o{ BOOKINGS : places
    VEHICLES ||--o{ BOOKINGS : "is booked in"

    CUSTOMERS {
        int customer_id PK
        varchar full_name
        varchar email
        varchar phone
        varchar license_number
        varchar address
    }

    VEHICLES {
        int vehicle_id PK
        enum vehicle_type
        varchar brand
        varchar model
        varchar registration_number
        decimal daily_rate
        enum status
    }

    BOOKINGS {
        int booking_id PK
        int customer_id FK
        int vehicle_id FK
        date start_date
        date end_date
        decimal total_amount
        enum status
    }
```

## Conflict-Free Scheduling — How It Works

Preventing double bookings is the core requirement, so it is enforced at two levels:

1. **Service-level pre-check** — before attempting a booking, `BookingService` runs a fast read query to catch obvious conflicts early and fail with a clear message.
2. **Transactional guarantee at the DAO level** — `BookingDAO.createBooking()` wraps the real insert in a database transaction that:
   - Locks the target vehicle's row with `SELECT ... FOR UPDATE`
   - Re-checks for any `CONFIRMED` booking whose date range overlaps the requested range
   - Only then inserts the new booking and commits

This means that even if two users tried to book the same vehicle for overlapping dates at the exact same moment, the row lock serializes the two attempts so only one can succeed — there is no race condition. Date ranges are treated as inclusive, so a booking ending on the 9th and another starting on the 9th are still considered a conflict (the vehicle needs to be returned and re-prepared), while a booking ending on the 9th and the next starting on the 10th is allowed.

## Setup

### Prerequisites
- JDK 17+
- MySQL 8+ running locally (or reachable)
- Maven 3.8+

### 1. Create the database
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql   # optional sample data
```

### 2. Configure database credentials
Edit `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/car_rental_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=your_password_here
```

### 3. Build
```bash
mvn clean package
```
This produces an executable fat jar at `target/car-rental-system.jar`.

### 4. Run
```bash
java -jar target/car-rental-system.jar
```

Alternatively, run directly with Maven during development:
```bash
mvn compile exec:java -Dexec.mainClass=com.carrental.main.CarRentalApp
```

## Running the Tests
```bash
mvn test
```
The test suite covers the overlap-detection algorithm and the price calculation logic without requiring a database connection.

## Usage Walkthrough

1. Start the app — it verifies the database connection on launch.
2. Choose option **1** to register a customer, and option **2** to add vehicles (or rely on the sample data).
3. Choose option **4** to search for available vehicles of a given type within a date range.
4. Choose option **5** to book a vehicle — provide the customer ID, vehicle ID, and date range. If the dates overlap an existing confirmed booking for that vehicle, the booking is rejected with an explanatory message instead of being created.
5. Use options **6**/**7** to review bookings, and **8** to cancel a booking, freeing it up for that period.

## Future Enhancements

- REST API layer (Spring Boot) on top of the existing service layer
- Web or JavaFX front end
- Payment integration
- Email/SMS booking confirmations
- Role-based access for staff vs. customers
