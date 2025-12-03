# Database Schema

A quick reference for the SQLite schema used by the Event Management System.

## E-R Diagram

```mermaid
erDiagram
    users ||--o{ events : organizes
    events ||--o{ ticket_types : has
    users ||--o{ purchases : makes
    events ||--o{ purchases : contains
    ticket_types ||--o{ purchases : chosen_for
    users ||--o{ favorites : bookmarks
    events ||--o{ favorites : bookmarked_in

    users {
        INTEGER id PK
        TEXT full_name
        TEXT email UNIQUE
        TEXT username UNIQUE
        TEXT password_hash
        TEXT role "CUSTOMER|ORGANIZER|ADMIN"
        TEXT created_at
        TEXT updated_at
    }

    events {
        INTEGER id PK
        INTEGER organizer_id FK
        TEXT title
        TEXT description
        TEXT category
        TEXT event_date
        TEXT location_name
        REAL latitude
        REAL longitude
        INTEGER is_active "1=active"
        TEXT created_at
    }

    ticket_types {
        INTEGER id PK
        INTEGER event_id FK
        TEXT name
        REAL price
        INTEGER capacity
    }

    purchases {
        INTEGER id PK
        INTEGER user_id FK
        INTEGER event_id FK
        INTEGER ticket_type_id FK
        INTEGER quantity
        REAL total_price
        TEXT purchase_time
        TEXT status "default CONFIRMED"
    }

    favorites {
        INTEGER user_id PK
        INTEGER event_id PK
        TEXT created_at
    }
```

## Notes
- All foreign keys cascade on delete (`organizer_id`, `event_id`, `ticket_type_id`, `user_id`).
- Indices exist on user identifiers (`email`, `username`, `role`), event filters (`organizer_id`, `event_date`, `category`, `is_active`), and access patterns for purchases and favorites (`user_id`, `event_id`, `purchase_time`).
