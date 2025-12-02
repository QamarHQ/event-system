# Architecture Overview

This document gives a quick, high-level view of the application architecture and the responsibilities of each layer.

1) UI Layer (JavaFX)
- Location: `src/main/resources/fxml` + `src/main/java/com/eventsystem/controller`
- Responsibilities: Present screens (FXML), handle user actions, and forward commands to services.
- Controllers are lightweight: validate user input, call service methods, and update UI bindings.

2) Service Layer
- Location: `src/main/java/com/eventsystem/service` and `service/impl`
- Responsibilities: Business logic, validation, orchestration across repositories, and simple transaction boundaries.
- Interfaces define contracts for controllers. `Default*Service` classes are simple implementations intended to be replaced or extended.

3) Repository Layer
- Location: `src/main/java/com/eventsystem/repository` and `repository/jdbc`
- Responsibilities: Persist domain objects, run SQL queries, and map ResultSets to model objects.
- There are simple JDBC implementations provided (`Jdbc*Repository`) but they are intentionally minimal; extend them to suit production SQL and performance needs.

4) Model / DTOs
- Location: `src/main/java/com/eventsystem/model` and `dto`
- Responsibilities: Plain data holders (POJOs) representing Users, Events, Purchases, TicketTypes, etc.
- DTOs used for analytics summaries are in `dto`.

5) Configuration
- Location: `src/main/java/com/eventsystem/config` and `src/main/resources/application.properties`
- Responsibilities: Database connections, initialization (schema), and navigation (`ViewNavigator`).
- Database initialization currently attempts to run the bundled SQL schema; update connection settings in `application.properties`.

6) Utilities
- Location: `src/main/java/com/eventsystem/util`
- Responsibilities: Validation helpers, password hashing utilities, and other small shared functions.

7) Build and runtime
- Build: Maven (`pom.xml`) with `javafx-maven-plugin` and `maven-shade-plugin` for packaging.
- Runtime: JavaFX modules (OpenJFX) are used. `run.sh` helps select the correct platform classifier and sets temporary JVM options to reduce warnings.

Notes
- The project is intentionally modular in code layout; dependency injection is light (simple factory via `ViewNavigator` and `ControllerInjector`).
- For local development it's often easier to run with SQLite. I can switch to that default if you'd like.

Security & Stability
- Some third-party libraries call internal JVM APIs (Unsafe). This is currently surfaced as a runtime warning; it is a concern for future JDK compatibility and should be tracked with OpenJFX updates.

Contact
- If you'd like changes to the architecture (introduce a DI framework, change persistence strategy, or add tests), tell me which area and I will scaffold it.