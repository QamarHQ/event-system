# Event Management System

My final project for the programming class. It's a JavaFX app for managing events where organizers can create events and customers can browse and buy tickets.

## How to Run

You need Java 21 and Maven installed.

Just run this from the project folder:

```bash
chmod +x run.sh
./run.sh
```

Or if that doesn't work:

```bash
mvn clean javafx:run
```

## What it does

- **Login/Register** - You can create an account as either a customer or organizer
- **Customer Side** - Browse events, view details, purchase tickets
- **Organizer Side** - Create and manage events, view analytics

## Project Structure

```
src/main/java/com/eventsystem/
├── EventInventoryApplication.java  (main app)
├── controller/                     (handles UI logic)
├── model/                          (data classes)
├── service/                        (business logic)
└── repository/                     (database stuff)

src/main/resources/
├── fxml/                           (UI layouts)
└── styles/                         (CSS styling)
```

## Database

Uses SQLite so everything is stored locally in `data/event_system.db`. The database gets set up automatically when you first run the app.

## Test Accounts

- **Customer:** username: `customer`, password: `password`
- **Organizer:** username: `organizer`, password: `password`