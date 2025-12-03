# Consistency Reference Guide

## Database Schema ↔ Model Class ↔ Repository Mapping

### Events Table

| Database Column | Model Field      | Repository Query Field | Notes                          |
|-----------------|------------------|------------------------|--------------------------------|
| `id`            | `id`             | `id`                   | Primary key                    |
| `organizer_id`  | `organizerId`    | `organizer_id`         | Foreign key to users           |
| `title`         | `name`           | `title`                | ⚠️ Different names in DB/Model |
| `category`      | `category`       | `category`             | ✅ Consistent                  |
| `description`   | `description`    | `description`          | ✅ Consistent                  |
| `location_name` | `location`       | `location_name`        | ⚠️ Different names in DB/Model |
| `event_date`    | `eventDate`      | `event_date`           | ✅ Consistent (snake_case→camelCase) |
| `latitude`      | `latitude`       | `latitude`             | ✅ Consistent                  |
| `longitude`     | `longitude`      | `longitude`            | ✅ Consistent                  |
| `is_active`     | `isActive`       | `is_active`            | ✅ Consistent (snake_case→camelCase) |

### Users Table

| Database Column | Model Field      | Repository Query Field | Notes                          |
|-----------------|------------------|------------------------|--------------------------------|
| `id`            | `id`             | `id`                   | Primary key                    |
| `full_name`     | `fullName`       | `full_name`            | ✅ Consistent (snake_case→camelCase) |
| `email`         | `email`          | `email`                | ✅ Consistent                  |
| `username`      | `username`       | `username`             | ✅ Consistent                  |
| `password_hash` | `passwordHash`   | `password_hash`        | ✅ Consistent (snake_case→camelCase) |
| `role`          | `role`           | `role`                 | ✅ Consistent                  |
| `created_at`    | `createdAt`      | `created_at`           | ✅ Consistent (snake_case→camelCase) |

### Purchases Table

| Database Column   | Model Field       | Repository Query Field | Notes                          |
|-------------------|-------------------|------------------------|--------------------------------|
| `id`              | `id`              | `id`                   | Primary key                    |
| `user_id`         | `customerId`      | `user_id`              | ⚠️ Different semantic names    |
| `event_id`        | `eventId`         | `event_id`             | ✅ Consistent (snake_case→camelCase) |
| `ticket_type_id`  | `ticketTypeId`    | `ticket_type_id`       | ✅ Consistent (snake_case→camelCase) |
| `quantity`        | `quantity`        | `quantity`             | ✅ Consistent                  |
| `total_price`     | `totalAmount`     | `total_price`          | ⚠️ Different semantic names    |
| `purchase_time`   | `purchasedAt`     | `purchase_time`        | ⚠️ Different semantic names    |
| `status`          | `status`          | `status`               | ✅ Consistent                  |
| N/A               | `eventName`       | N/A                    | Display field (not in DB)      |
| N/A               | `ticketTypeName`  | N/A                    | Display field (not in DB)      |

### Ticket Types Table

| Database Column | Model Field      | Repository Query Field | Notes                          |
|-----------------|------------------|------------------------|--------------------------------|
| `id`            | `id`             | `id`                   | Primary key                    |
| `event_id`      | `eventId`        | `event_id`             | ✅ Consistent (snake_case→camelCase) |
| `name`          | `name`           | `name`                 | ✅ Consistent                  |
| `price`         | `price`          | `price`                | ✅ Consistent                  |
| `capacity`      | `capacity`       | `capacity`             | ✅ Consistent                  |
| N/A             | `availableQuantity` | N/A                 | Calculated field (not in DB)   |

### Favorites Table

| Database Column | Model Field      | Repository Query Field | Notes                          |
|-----------------|------------------|------------------------|--------------------------------|
| `user_id`       | `customerId`     | `user_id`              | ⚠️ Different semantic names (composite PK) |
| `event_id`      | `eventId`        | `event_id`             | ✅ Consistent (composite PK)   |
| `created_at`    | `createdAt`      | `created_at`           | ✅ Consistent (snake_case→camelCase) |

---

## Key Patterns

### Naming Conventions:
1. **Database**: `snake_case` (e.g., `event_date`, `user_id`)
2. **Java Models**: `camelCase` (e.g., `eventDate`, `userId`)
3. **SQL Queries**: Always use database column names in `snake_case`

### Special Cases:
- Event: `name` (model) ↔ `title` (database)
- Event: `location` (model) ↔ `location_name` (database)
- Purchase: `customerId` (model) ↔ `user_id` (database)
- Purchase: `totalAmount` (model) ↔ `total_price` (database)
- Purchase: `purchasedAt` (model) ↔ `purchase_time` (database)

### Repository Mapping Pattern:
```java
// Always map from database columns to model fields
event.setName(resultSet.getString("title"));          // DB: title → Model: name
event.setLocation(resultSet.getString("location_name")); // DB: location_name → Model: location
purchase.setCustomerId(resultSet.getLong("user_id"));    // DB: user_id → Model: customerId
```

---

## Common Mistakes to Avoid

❌ **DON'T:**
```sql
SELECT name, location FROM events  -- Wrong! DB uses 'title' and 'location_name'
```

✅ **DO:**
```sql
SELECT title, location_name FROM events  -- Correct!
```

❌ **DON'T:**
```java
event.setTitle(resultSet.getString("title"));  // Wrong! Model uses 'name'
```

✅ **DO:**
```java
event.setName(resultSet.getString("title"));  // Correct!
```

---

## Verification Checklist

- [ ] Database schema uses `snake_case` for all columns
- [ ] Java models use `camelCase` for all fields
- [ ] Repository queries reference database column names
- [ ] Repository mapping code maps DB columns to correct model fields
- [ ] All foreign key relationships are properly defined
- [ ] Display-only fields (not in DB) are clearly marked in models
