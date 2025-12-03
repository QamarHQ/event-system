# Event Management System - Submission Package

## 📦 What to Submit

For your final class project submission, include the following:

### 1. The Complete Project Folder
**This entire folder** contains everything needed to run the application:
- Source code (`src/` directory)
- Configuration files (`pom.xml`)
- Database schema (`src/main/resources/db/schema.sql`)
- UI resources (FXML files and CSS)
- Documentation (all `.md` files)

### 2. The Compiled Application

#### Option A: Using the Launcher Script (Easiest)
The `launch.sh` file is a one-click solution:
```bash
./launch.sh
```

This script:
- Checks if Java 21+ is installed
- Automatically downloads dependencies
- Launches the application

#### Option B: Using Maven
If Maven is installed:
```bash
mvn javafx:run
```

#### Option C: Pre-compiled JAR (Limited)
The JAR file in `target/event-system-java-0.1.0-SNAPSHOT.jar` contains all dependencies but requires the Maven JavaFX plugin to run properly due to native library requirements.

## 📋 Submission Checklist

- [ ] Complete source code in `src/` folder
- [ ] `pom.xml` with all dependencies
- [ ] Documentation:
  - [ ] `README.md` - Project overview and setup
  - [ ] `DOCUMENTATION.md` - Feature documentation
  - [ ] `TECHNICAL_ARCHITECTURE.md` - OOP and architecture details
  - [ ] `UML_CLASS_DIAGRAM.md` - Class diagrams
- [ ] `launch.sh` - Executable launcher script
- [ ] `data/event_system.db` - Sample database (optional)
- [ ] Screenshots of the application (optional but recommended)

## 🎯 For the Instructor/Grader

### To Run the Application

1. **Requirements**:
   - Java 21 or higher ([Download](https://adoptium.net))
   - Maven 3.9+ ([Download](https://maven.apache.org/download.cgi))

2. **Quick Start**:
   ```bash
   cd event-system-java-2
   ./launch.sh
   ```
   
   OR
   
   ```bash
   cd event-system-java-2
   mvn javafx:run
   ```

3. **First Time Setup**:
   The application will automatically:
   - Create a `data/` directory
   - Initialize the SQLite database
   - Create the necessary tables

### Test Accounts

**Organizer Account**:
- Email: `organizer@test.com`
- Password: `password123`

**Customer Account**:
- Email: `customer@test.com`
- Password: `password123`

Or register a new account using the registration form.

## 📊 Project Structure

```
event-system-java-2/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/eventsystem/
│       │       ├── EventInventoryApplication.java  # Main entry point
│       │       ├── config/                         # Configuration classes
│       │       ├── controller/                     # JavaFX controllers (MVC)
│       │       ├── model/                          # Data models (POJOs)
│       │       ├── repository/                     # Data access layer
│       │       └── service/                        # Business logic layer
│       └── resources/
│           ├── fxml/                               # JavaFX UI layouts
│           ├── styles/                             # CSS stylesheets
│           └── db/                                 # Database schema
├── data/
│   └── event_system.db                             # SQLite database
├── target/
│   └── event-system-java-0.1.0-SNAPSHOT.jar       # Compiled JAR
├── pom.xml                                         # Maven configuration
├── launch.sh                                       # Launcher script
└── README.md                                       # Project documentation
```

## 🚀 Features Implemented

### Customer Features
- Browse all events
- Filter by category and date
- Search events
- View detailed event information
- Purchase tickets (multiple types)
- View purchase history
- Favorite events
- Interactive maps

### Organizer Features
- Create new events with multiple ticket types
- Edit existing events
- Delete events
- View sales analytics
- See tickets remaining
- Revenue tracking
- Transaction history

### Technical Features
- **MVC Architecture**: Clean separation of concerns
- **Repository Pattern**: Abstracted data access
- **Service Layer**: Business logic separation
- **Dependency Injection**: Loose coupling
- **BCrypt Password Hashing**: Secure authentication
- **SQLite Database**: Persistent data storage
- **JavaFX UI**: Modern, responsive interface
- **CSS Styling**: Apple-inspired design

## 📝 Grading Criteria Coverage

This project demonstrates:

1. **Object-Oriented Programming**:
   - Encapsulation (private fields, public methods)
   - Inheritance (service implementations)
   - Polymorphism (interface-based design)
   - Abstraction (service and repository interfaces)

2. **Design Patterns**:
   - MVC (Model-View-Controller)
   - Repository Pattern
   - Service Layer Pattern
   - Dependency Injection
   - Singleton (ServiceRegistry)

3. **Database Integration**:
   - CRUD operations
   - Complex queries with JOINs
   - Transaction management
   - Connection pooling (HikariCP)

4. **User Interface**:
   - JavaFX with FXML
   - Event handling
   - Data binding
   - Navigation between views
   - Responsive design

5. **Software Engineering Practices**:
   - Clean code organization
   - Separation of concerns
   - Documentation
   - Error handling
   - Input validation

## 🎓 Academic Integrity Note

This is my original work for [Course Name/Number]. All code was written by me, with the following external libraries used:
- JavaFX 21.0.2 (UI framework)
- SQLite 3.46.0.0 (database)
- HikariCP 5.0.1 (connection pooling)
- BCrypt 0.4 (password hashing)

## 📧 Contact

If you have any questions about running the application or the implementation:
- Name: [Your Name]
- Email: [Your Email]
- Course: [Course Name]
- Semester: Fall 2025
