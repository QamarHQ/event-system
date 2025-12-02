# Files map (quick reference)

Top-level
- `pom.xml` — Maven build config, dependencies and plugins (JavaFX plugin + shade plugin).
- `run.sh` — Helper script to run `mvn javafx:run` with platform detection and JVM flags.
- `README.md` — Quick start and project overview (this file).

src/main/java/com/eventsystem
- `EventInventoryApplication.java` — JavaFX `Application` entrypoint; sets up `ViewNavigator`.
- `config/` — `ViewNavigator`, `DatabaseConfig`, `ControllerInjector` (wiring & DB init).
- `controller/` — JavaFX controllers for each screen (look for `*Controller.java`).
- `model/` — Domain objects (User, Event, Purchase, Favorite, Role, TicketType).
- `repository/` — Repository interfaces; `repository/jdbc/` contains JDBC implementations.
- `service/` — Service interfaces and `impl/` contains default implementations.
- `util/` — Utils like `ValidationUtils`, `PasswordHasher`.

src/main/resources
- `application.properties` — DB host, port, credentials, and selected DB engine.
- `fxml/` — Scene layouts used by controllers. Use `*_view.fxml` variants as canonical names.
- `sql/schema.sql` — SQL to initialize schema (run with your DB or adapt for SQLite).
- `styles/app.css` — Application CSS.

target/
- Build artifacts. This folder is gitignored and should not be committed.

How to find things quickly
- To find which controller loads a view: `grep -R "getResource(\"/fxml/" src/main/java`.
- To find repository implementations: look in `repository/jdbc` and search for `Jdbc` prefixes.

If anything here is surprising or you'd like a different organization (for example split `fxml` into `fxml/customer`, `fxml/organizer`), tell me which layout you prefer and I will refactor the files and update the docs and `ViewNavigator` accordingly.