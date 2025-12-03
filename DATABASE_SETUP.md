# 📊 Database Setup Guide

## Overview
This project uses **SQLite** for local database storage. The database file is automatically created when you run the application for the first time.

---

## 🚀 Quick Start

### Option 1: Automatic (Recommended)
Just run the application! The database will be created automatically:
```bash
./run.sh
```

### Option 2: Manual Setup
If you want to manually initialize the database:
```bash
# 1. Create data directory
mkdir -p data

# 2. Initialize database with schema
sqlite3 data/event_system.db < src/main/resources/db/schema.sql
```

---

## 📁 Database Location

The database file is stored at:
```
event-system-java/
├── data/
│   └── event_system.db  ← Database file
├── src/
├── pom.xml
└── ...
```

**⚠️ Important:** The `data/` folder is in `.gitignore` and won't be committed to Git.

---

## 📖 How to View the Database

### Step 1: Download DB Browser
1. Go to: **https://sqlitebrowser.org/**
2. Click **"Download"**
3. Choose your operating system:
   - **Mac:** Download the `.dmg` file
   - **Windows:** Download the `.msi` installer
4. Install like any normal application

### Step 2: Find the Database File
1. Open your project folder
2. Navigate to: `event-system-java/data/`
3. Look for: **`event_system.db`**

**Note:** This file only exists AFTER running the app at least once!

### Step 3: Open the Database
1. Open **DB Browser for SQLite**
2. Click **"Open Database"**
3. Navigate to `event-system-java/data/`
4. Select **`event_system.db`**
5. Click **"Open"**

### Step 4: Browse Data
1. Click the **"Browse Data"** tab
2. Use the "Table:" dropdown to select:
   - **`users`** - User accounts
   - **`events`** - All events
   - **`ticket_types`** - Ticket options per event
   - **`purchases`** - Purchase history
   - **`favorites`** - Saved/favorited events

---

## 🔐 Test Login Credentials

The database comes pre-loaded with test accounts:

### Organizer Account
- **Username:** `organizer`
- **Password:** `organizer123`
- **Email:** organizer@events.com

### Customer Accounts
**Customer 1:**
- **Username:** `customer`
- **Password:** `customer123`
- **Email:** customer@events.com

**Customer 2:**
- **Username:** `bobsmith`
- **Password:** `customer123`
- **Email:** bob@example.com

---

## 📊 Database Schema

### Tables Overview

#### `users`
- Stores user accounts (customers and organizers)
- Columns: `id`, `full_name`, `email`, `username`, `password_hash`, `role`, `created_at`

#### `events`
- Stores event information
- Columns: `id`, `organizer_id`, `title`, `description`, `category`, `event_date`, `location_name`, `latitude`, `longitude`, `is_active`

#### `ticket_types`
- Different ticket options for each event
- Columns: `id`, `event_id`, `name`, `price`, `capacity`

#### `purchases`
- Purchase transaction records
- Columns: `id`, `user_id`, `event_id`, `ticket_type_id`, `quantity`, `total_price`, `purchase_time`, `status`

#### `favorites`
- Events saved by customers
- Columns: `user_id`, `event_id`, `created_at`

---

## 🛠️ For Your Teammates

When your teammates clone/pull the project, they should:

### Option A: Just Run the App
```bash
./run.sh
```
The database will be created automatically!

### Option B: Manual Initialization
```bash
# Create data directory
mkdir -p data

# Initialize database
sqlite3 data/event_system.db < src/main/resources/db/schema.sql
```

---

## 🔍 Useful SQLite Commands

### View All Tables
```bash
sqlite3 data/event_system.db ".tables"
```

### View Table Schema
```bash
sqlite3 data/event_system.db ".schema users"
```

### Query Data (Example)
```bash
sqlite3 data/event_system.db "SELECT * FROM users;"
```

### Reset Database (Delete All Data)
```bash
rm data/event_system.db
./run.sh  # Run app to recreate
```

---

## ⚠️ Important Notes

- ✅ Database is created automatically on first run
- ✅ `data/` folder is in `.gitignore` (not tracked by Git)
- ✅ Passwords are encrypted with BCrypt (you'll see hashed values)
- ✅ Schema includes sample data for testing
- ⚠️ Be careful editing data directly - use the app instead
- ⚠️ If database gets corrupted, delete `event_system.db` and restart the app

---

## 🐛 Troubleshooting

### Problem: "Database not found"
**Solution:** Run the application once to create it automatically.

### Problem: "No such table" error
**Solution:** Delete `data/event_system.db` and run the app again to reinitialize.

### Problem: Can't see the database in DB Browser
**Solution:** Make sure you've run the app at least once. The file must exist first!

### Problem: Teammates don't have data folder
**Solution:** This is normal! The `data/` folder is not in Git. Just run the app and it will be created.

---

## 📚 Additional Resources

- **SQLite Documentation:** https://www.sqlite.org/docs.html
- **DB Browser for SQLite:** https://sqlitebrowser.org/
- **Schema File Location:** `src/main/resources/db/schema.sql`

---

**That's it!** 🎉 Your database is ready to use!
