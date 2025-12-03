# Running the Event Management System Application

## Quick Start

### Option 1: Using the Launch Script (Recommended)
Simply double-click or run:
```bash
./run-app.sh
```

### Option 2: Direct JAR Execution
Run the JAR file directly with Java:
```bash
java -jar target/event-system-java-0.1.0-SNAPSHOT.jar
```

### Option 3: From Anywhere
You can copy the JAR file to any location and run it:
```bash
# Copy the JAR to your desired location
cp target/event-system-java-0.1.0-SNAPSHOT.jar ~/Desktop/EventManagement.jar

# Run it from there
cd ~/Desktop
java -jar EventManagement.jar
```

## Requirements
- **Java 21 or higher** must be installed on your system
- The JAR file includes all dependencies (52MB), so nothing else needs to be installed

## What's Included
The `event-system-java-0.1.0-SNAPSHOT.jar` file is a "fat JAR" that contains:
- ✅ All application code
- ✅ JavaFX runtime libraries
- ✅ SQLite database driver
- ✅ All other dependencies (HikariCP, BCrypt, etc.)
- ✅ FXML views and CSS stylesheets
- ✅ Database schema

## Database
The application will automatically create a `data/event_system.db` file in the same directory where you run the JAR. This file stores all events, users, and purchases.

## Distributing Your Application

To share your application with others:

1. **Copy the JAR file**:
   ```bash
   cp target/event-system-java-0.1.0-SNAPSHOT.jar EventManagementSystem.jar
   ```

2. **Share it** along with instructions to:
   - Install Java 21+ from [java.com](https://www.java.com) or [adoptium.net](https://adoptium.net)
   - Run: `java -jar EventManagementSystem.jar`

3. **Optional**: Create a desktop shortcut or batch file for easier launching

## Troubleshooting

### "Command not found: java"
Install Java 21 or higher. Check installation with:
```bash
java -version
```

### "No graphics environment available"
Make sure you're running in a desktop environment with a display. The application requires a GUI.

### Database errors
Make sure the application has write permissions in the directory where it's running to create the `data/` folder.

## For Development

To rebuild the JAR after making code changes:
```bash
mvn clean package
```

This will create a fresh JAR file in the `target/` directory.
