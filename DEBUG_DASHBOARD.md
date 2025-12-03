# Dashboard Event Loading Debug

## Issue
Events are not showing up on the organizer dashboard after login.

## What We Fixed
1. Added `PropertyValueFactory` to bind table columns to Event model properties:
   - `eventNameColumn` → `name`
   - `categoryColumn` → `category`
   - `dateColumn` → `eventDate`

2. Ensured `loadEvents()` is called in `initialize()`

3. Changed from hardcoded organizerId=0 to `SessionManager.getCurrentUser().getId()`

## Current Database State
```
Organizer ID 1 (username: organizer):
  - Event 1: Summer Music Festival (CONCERT)
  - Event 2: Tech Conference 2024 (CONFERENCE)
  - Event 3: Food & Wine Expo (OTHER)

Organizer ID 4 (username: girl):
  - Event 4: hey (CONCERTS)
  - Event 5: test (CONFERENCES)
  - Event 6: ieugf (CONCERTS)
  - Event 7: hey (SPORTS)
  - Event 8: girl (SPORTS)
```

## Debug Output Added
The controller now prints detailed debug information:
1. When initialize() is called
2. When loadEvents() is called
3. EventService status
4. Current user ID
5. Number of events returned
6. Size of observable list
7. Size of table items

## How to Test
1. Run the application: `./run.sh`
2. Log in as either:
   - Username: `organizer`, Password: `password`
   - Username: `girl`, Password: (whatever you set)
3. Watch the console output for debug messages
4. Check if events appear in the table on the left side

## Expected Behavior
- The console should show the initialize and loadEvents debug output
- Events should appear in the TableView on the left
- The number of events should match the organizer's events in the database
