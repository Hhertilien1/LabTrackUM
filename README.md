# LabTrack UM - Local TA Lab Inventory System

A desktop application for tracking, organizing, and checking out lab equipment used by Teaching Assistants at the University of Miami. It runs entirely on one computer; no cloud service is required.

## Features

- Equipment inventory: add, edit, delete, and view items
- Check-out and check-in, assigned to a user
- Condition tracking: functional, broken, or in repair
- Locations by building, room, and cabinet
- Transaction log of every check-out and check-in, with filters
- Login with BCrypt-hashed passwords
- Role-based permissions for admins, teachers, TAs, and students
- First-run setup screen that creates the initial admin account

## Technology Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Data JPA / Hibernate
- **Database:** MySQL 8
- **Desktop UI:** Java Swing, calling the backend through a REST API
- **Build tool:** Maven

## Project Structure

```
src/main/java/com/um/labtrack/
├── ApplicationLauncher.java   # Starts the backend, then opens the desktop UI
├── config/                    # Security, database setup, startup error messages
├── controller/                # REST endpoints
├── dto/                       # Request and response objects
├── entity/                    # Equipment, Location, Transaction, User
├── repository/                # Data access
├── service/                   # Business logic and permission checks
└── ui/                        # Swing window, panels, and API client
```

Project documents, including the proposal, architecture, ERD, and test report, are in [`docs/`](docs).

## Setup

**You need:** Java 17 or later, Maven 3.6 or later, and MySQL 8 running on `localhost:3306`.

1. Copy `.env.example` to `.env` in the project folder.
2. In `.env`, set `DB_PASSWORD` to your MySQL password. Set `DB_USERNAME` too if it isn't `root`.
3. From the project folder, run:
   ```bash
   mvn spring-boot:run
   ```

The app creates the `labtrack_db` database and its tables, then opens the desktop window. On first run, it asks you to create an admin account.

## Known Limitations

This is an academic project built to run on a single machine.

- After login, the desktop UI identifies the user to the API with a username header. The API therefore only accepts connections from the same computer. Before any shared or networked use, this should be replaced with signed session tokens.
- There are no automated tests yet. Manual test results are in `docs/architecture`.

## Troubleshooting

- **Could not resolve placeholder 'DB_PASSWORD':** create `.env` as described above and start the app from the project folder.
- **MySQL connection failed:** check that MySQL is running and the values in `.env` are correct.
- **Port 8080 already in use:** stop the other program using port 8080.

## Author

Herby K. Hertilien, University of Miami
