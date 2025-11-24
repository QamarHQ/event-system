# Event Inventory Management System Skeleton

This repository contains the foundational skeleton for the Event Inventory Management System described in the project proposal. It wires together the agreed-upon architecture, technology stack, and feature partitions so each teammate can work independently while staying aligned.

## Project Structure

```
src/main/java/com/eventsystem
├── EventInventoryApplication.java   # JavaFX entry point
├── config                           # Navigation + database configuration
├── controller                       # FXML controllers grouped by scene
├── dto                              # Transport objects for analytics
├── model                            # Domain entities (User, Event, Purchase...)
├── repository                       # Repository contracts + JDBC implementations
├── service                          # Service contracts and default implementations
└── util                             # Shared helpers (validation, hashing)

src/main/resources
├── application.properties           # DB selection (SQLite default, PostgreSQL option)
├── fxml                             # Scene Builder friendly FXML layouts
├── sql                              # Schema bootstrap scripts
└── styles                           # Base JavaFX stylesheet
```

## Getting Started

1. Install Java 21 and Maven.
2. Run `mvn clean javafx:run` to launch the login screen using the SQLite file database.
3. Adjust `src/main/resources/application.properties` to point to PostgreSQL when deploying.
4. Apply `src/main/resources/sql/schema.sql` to initialize tables (SQLite executes automatically once migrations are added).

## Workstream Ownership

The codebase mirrors the agreed team breakdown:

- **Frontend (JavaFX GUI):** FXML layouts, controllers, scene navigation, live search hooks, table bindings.
- **Backend / Business Logic:** Models, service contracts, validation, and service implementations.
- **Database:** JDBC repositories, schema scripts, and connection configuration.
- **Analytics / Visualization:** DTOs, charts in organizer dashboard + analytics scene.
- **API Integration:** `MapService` with Google Maps placeholder implementation (`GoogleMapsService`).
- **Documentation & Presentation:** This README, UML/ERD placeholders, and future presentation materials.

Each scene and service method includes TODO comments where detailed logic, validation, or API calls still need to be implemented.

## Next Steps

- Implement concrete repository queries that join ticket types and purchases for analytics.
- Wire dependency injection (e.g., with a simple factory) so controllers receive services at runtime.
- Build dialogs/forms for ticket type management and purchasing workflow.
- Integrate Google Maps API key securely via environment variables or secrets management.
- Add automated tests for validation, repositories, and services.