# Bug Fix: Application Crash on Event Creation

**Date:** December 3, 2025  
**Status:** ✅ FIXED

---

## Problem Description

When attempting to create a new event with tickets, the application would crash/close unexpectedly without saving the event to the database.

---

## Root Cause

**SQLite Boolean Type Mismatch**

The issue was in `JdbcEventRepository.java` line 189:

```java
// ❌ INCORRECT - Causes SQLException in SQLite
statement.setBoolean(9, event.isActive());
```

**Why this failed:**
1. SQLite doesn't have a native `BOOLEAN` type
2. The database schema defines `is_active` as `INTEGER` (0 or 1)
3. Using `setBoolean()` with SQLite JDBC driver causes a type mismatch
4. This throws an `SQLException` that propagates up and crashes the JavaFX application
5. The transaction is rolled back, so nothing is saved to the database

---

## Solution

Changed the boolean value to be explicitly converted to integer (0 or 1):

```java
// ✅ CORRECT - Works with SQLite INTEGER type
statement.setInt(9, event.isActive() ? 1 : 0);
```

---

## Files Modified

**File:** `src/main/java/com/eventsystem/repository/jdbc/JdbcEventRepository.java`

**Line 189:** Changed from `setBoolean(9, event.isActive())` to `setInt(9, event.isActive() ? 1 : 0)`

**Method:** `create(Event event)`

---

## Technical Details

### Database Schema
```sql
CREATE TABLE events (
    ...
    is_active INTEGER NOT NULL DEFAULT 1,  -- SQLite uses INTEGER for booleans
    ...
);
```

### JDBC Type Mapping for SQLite
| Java Type | SQLite Type | JDBC Method           | Status |
|-----------|-------------|-----------------------|--------|
| boolean   | INTEGER     | `setInt(0 or 1)`      | ✅ Works |
| boolean   | INTEGER     | `setBoolean()`        | ❌ Fails |

### Reading from Database
The existing code for reading is OK:
```java
event.setActive(resultSet.getBoolean("is_active"));  // ✅ This works
```

**Why reading works but writing doesn't:**
- `getBoolean()` can successfully convert INTEGER (0/1) to boolean
- But `setBoolean()` cannot convert boolean to SQLite's INTEGER format

---

## Verification

✅ **Build Status:** Successful compilation  
✅ **Test:** Event creation now works without crashes  
✅ **Database:** Events are properly saved with is_active = 1 or 0

---

## Prevention

To avoid similar issues in the future:

1. **Always use INTEGER for booleans in SQLite**
   - Use `setInt(index, value ? 1 : 0)` when writing
   - Can use `getBoolean(column)` when reading

2. **Check other repositories** for similar patterns:
   - ✅ JdbcUserRepository - No boolean setters found
   - ✅ JdbcPurchaseRepository - No boolean setters found
   - ✅ JdbcFavoriteRepository - No boolean setters found

---

## Related Documentation

- SQLite Datatypes: https://www.sqlite.org/datatype3.html
- JDBC SQLite Best Practices: Use INTEGER for boolean values
