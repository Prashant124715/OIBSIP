# Online Reservation System

Oasis Infobyte Java Development Internship — Task 1

## Project Overview

The Online Reservation System is a beginner-friendly Java Swing desktop application for managing train reservations. It uses SQLite and JDBC for local persistence and separates the user interface, models, data-access objects, database connection, and utility logic.

## Objective

The objective is to provide a simple desktop workflow for authenticated users to:

- Log in with securely hashed credentials.
- Find trains by train number.
- Create reservations with validation and a generated PNR.
- Look up reservations by PNR.
- Confirm and cancel existing reservations.

## Technology Stack

- Java 17
- Java Swing
- Maven
- SQLite
- JDBC
- JUnit 5
- BCrypt (`at.favre.lib:bcrypt`)
- IntelliJ IDEA or another Java IDE

## Features Implemented

- Login window with username and password fields.
- BCrypt password hashing and verification.
- Environment-driven development-account creation.
- Dashboard navigation.
- Train lookup by numeric train number.
- Reservation form with passenger, train, class, date, and station fields.
- Validation for required fields, dates, past dates, numeric train numbers, and identical stations.
- Collision-resistant UUID-based PNR generation.
- Transactional reservation insertion with duplicate-PNR handling.
- Booking confirmation dialog with reservation details.
- Cancellation lookup by PNR.
- Confirmation dialog before cancellation.
- Reservation deletion through a parameterized DAO query.
- SQLite foreign-key enforcement.
- Sample train records for development testing.
- Automated validation, DAO, database, PNR, and integration tests.

## Project Structure

```text
Task-1-Online-Reservation-System/
├── pom.xml
├── README.md
├── .gitignore
├── data/
│   └── reservation.db             # Generated locally; excluded from Git
└── src/
    ├── main/
    │   ├── java/com/oibsip/reservation/
    │   │   ├── Main.java
    │   │   ├── dao/
    │   │   │   ├── UserDAO.java
    │   │   │   ├── TrainDAO.java
    │   │   │   └── ReservationDAO.java
    │   │   ├── database/
    │   │   │   └── DBConnection.java
    │   │   ├── model/
    │   │   │   ├── User.java
    │   │   │   ├── Train.java
    │   │   │   └── Reservation.java
    │   │   ├── ui/
    │   │   │   ├── LoginFrame.java
    │   │   │   ├── DashboardFrame.java
    │   │   │   ├── ReservationFrame.java
    │   │   │   └── CancellationFrame.java
    │   │   └── util/
    │   │       ├── PasswordHasher.java
    │   │       ├── PnrGenerator.java
    │   │       ├── ReservationValidator.java
    │   │       └── DevelopmentAccountSetup.java
    │   └── resources/
    └── test/java/com/oibsip/reservation/
        ├── dao/DaoIntegrationTest.java
        ├── database/DBConnectionTest.java
        ├── ui/LoginFrameValidationTest.java
        └── util/
            ├── PnrGeneratorTest.java
            └── ReservationValidatorTest.java
```

## Database Design

The application creates `data/reservation.db` automatically when it starts. The path is relative to the application working directory, which should be the project root.

### USERS

Stores application users.

| Column | Purpose |
| --- | --- |
| `user_id` | Auto-incrementing primary key |
| `username` | Unique login name |
| `password_hash` | BCrypt password hash; plaintext passwords are not stored |

### TRAINS

Stores train details used by the reservation form.

| Column | Purpose |
| --- | --- |
| `train_number` | Primary key used for train lookup |
| `train_name` | Display name of the train |
| `source` | Default origin station |
| `destination` | Default destination station |

### RESERVATIONS

Stores confirmed reservations.

| Column | Purpose |
| --- | --- |
| `pnr` | Text primary key for the reservation |
| `passenger_name` | Passenger name |
| `train_number` | Foreign key referencing `TRAINS(train_number)` |
| `class_type` | Selected class such as `SL` or `3AC` |
| `journey_date` | Journey date stored as ISO text (`yyyy-MM-dd`) |
| `source` | Reservation source station |
| `destination` | Reservation destination station |

SQLite foreign-key enforcement is enabled for every connection.

## Prerequisites

- JDK 17 or a later JDK capable of compiling with Java 17 release settings.
- Apache Maven 3.9 or later recommended.
- A desktop environment capable of running Java Swing.
- Internet access on the first Maven build to download dependencies.

Check the tools:

```bash
java -version
mvn -version
```

## Setup

From the project directory:

```bash
cd Task-1-Online-Reservation-System
mvn clean compile
```

The application creates the `data` directory and SQLite database automatically. Sample train records are inserted with duplicate-safe initialization.

## Run the Application

Initialize the database and open the login window with Maven:

```bash
mvn compile
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass="com.oibsip.reservation.Main"
```

This invokes the Maven Exec plugin directly without adding an unnecessary runtime plugin declaration to the project POM. Maven places SQLite and BCrypt on the runtime classpath.

## Create a Development Test Account

The project does not contain a default username or password. Create a development account using environment variables so credentials are not committed:

### PowerShell

```powershell
$env:ORS_DEV_USERNAME = "your-development-username"
$env:ORS_DEV_PASSWORD = "your-development-password"
mvn compile
```

Run the account utility through Maven with the same environment variables:

```powershell
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass="com.oibsip.reservation.util.DevelopmentAccountSetup"
```

The utility hashes the password with BCrypt before inserting it into `USERS`.

## Screenshots

Actual screenshots have not been fabricated or committed. Add screenshots here after capturing the running application:

```text
screenshots/login.png
screenshots/dashboard.png
screenshots/reservation-form.png
screenshots/booking-confirmation.png
screenshots/cancellation-form.png
screenshots/cancellation-confirmation.png
```

## Testing

Run the full test suite:

```bash
mvn clean test
```

The tests cover:

- Login validation and password verification.
- Reservation field validation.
- Train lookup.
- Reservation insertion, lookup, and deletion.
- Duplicate PNR handling.
- Foreign-key insertion failure.
- SQL-injection-style lookup input.
- Database table creation and foreign-key enforcement.
- PNR uniqueness and format.

The latest verified run completed with 19 passing tests and no failures.

## Limitations

- GUI modal interactions are not automated in the current test suite.
- Database-unavailable behavior is handled in application code but is not simulated by an automated test.
- The SQLite database is local to the working directory and is not intended for multi-user deployment.
- There is no production account-management, password-reset, or role-management workflow.
- Reservation and cancellation screens are desktop-only; there is no web or REST interface.
- The project does not include committed screenshots.

## Security and Repository Notes

- Do not commit passwords, password hashes created for personal use, environment files, or local database files.
- Do not commit `target/`, IDE metadata, or temporary files.
- Use the provided development-account utility with environment variables.
- Review `git diff` and `git status` before committing.

