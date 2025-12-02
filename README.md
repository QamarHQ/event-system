# Event Inventory Management System

This repository contains a JavaFX-based skeleton for an event inventory system (UI + services + JDBC repositories). The goal of the repo is to be a clear starting point for frontend and backend work with simple local-run instructions.

## Quick run (development)

Prerequisites: Java (JDK 21 recommended) and Maven.

From the project root you can use the included helper script which sets helpful JVM flags on macOS:

```bash
# make executable (one-time)
chmod +x run.sh

# run the app (script auto-detects platform)
./run.sh
```

Notes:
- The script auto-sets --add-opens and --enable-native-access to reduce internal-access warnings for JavaFX during development.
- If you hit native library architecture errors, clear the OpenJFX cache and re-run:

```bash
rm -rf ~/.openjfx/cache/*
./run.sh
```

If you prefer Maven directly:

```bash
mvn clean javafx:run -Djavafx.platform=mac-aarch64   # adjust platform flag for your machine
```

## Project layout (high-level)

src/main/java/com/eventsystem
- EventInventoryApplication.java   - JavaFX application entrypoint
- config/        - View navigation and database configuration
- controller/    - JavaFX controllers wired to FXML views
- model/         - Domain POJOs (User, Event, Purchase, etc.)
- repository/    - Repository interfaces and JDBC implementations
- service/       - Service interfaces + default implementations
- util/          - Helpers (validation, password hashing)

src/main/resources
- application.properties  - DB selection and connection settings
- fxml/                   - FXML scenes (use the *_view.fxml variants)
- sql/                    - schema.sql for bootstrapping DB
- styles/                 - CSS for JavaFX

## Local DB and configuration
- The app attempts to initialize a Postgres DB by default if `application.properties` says so. For quick local dev, either start Postgres or switch to SQLite in `application.properties`.
- The schema script is at `src/main/resources/sql/schema.sql`.

## Support and next steps
- If you want, I can switch the repo to use SQLite by default for developer convenience.
- I can also add a short `docs/` directory that maps files to responsibilities.

---

The next section of this README and the `docs/` additions explain architecture and file mapping.