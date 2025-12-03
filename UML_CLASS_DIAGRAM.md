# Event Ticketing System - UML Class Diagram

## Simplified Class Diagram

```plantuml
@startuml Event Ticketing System

' ===== MODELS =====
package "Models" #LightBlue {
    class User {
        - id: long
        - username: String
        - email: String
        - role: String
        --
        + getters/setters
    }

    class Event {
        - id: long
        - name: String
        - category: String
        - eventDate: LocalDate
        - location: String
        --
        + getters/setters
    }

    class TicketType {
        - id: long
        - name: String
        - price: BigDecimal
        - capacity: int
        --
        + getters/setters
    }

    class Purchase {
        - id: long
        - customerId: long
        - eventId: long
        - quantity: int
        - totalAmount: BigDecimal
        --
        + getters/setters
    }

    Event "1" *-- "*" TicketType
    User "1" -- "*" Event : organizes
    User "1" -- "*" Purchase : makes
    Event "1" -- "*" Purchase : for
}

' ===== REPOSITORIES =====
package "Repositories" #LightGreen {
    interface UserRepository {
        + create(User)
        + findById(long)
        + findByEmail(String)
    }

    interface EventRepository {
        + create(Event)
        + findAll()
        + findByOrganizer(long)
        + search(String, LocalDate)
    }

    interface PurchaseRepository {
        + create(Purchase)
        + findByUser(long)
        + findByEvent(long)
    }

    class JdbcUserRepository
    class JdbcEventRepository
    class JdbcPurchaseRepository

    UserRepository <|.. JdbcUserRepository
    EventRepository <|.. JdbcEventRepository
    PurchaseRepository <|.. JdbcPurchaseRepository
}

' ===== SERVICES =====
package "Services" #LightYellow {
    interface AuthService {
        + login(username, password)
        + register(user)
    }

    interface EventService {
        + createEvent(Event)
        + getAllEvents()
        + searchEvents(query)
    }

    interface PurchaseService {
        + createPurchase(user, event)
        + getPurchasesForUser(userId)
    }

    interface AnalyticsService {
        + loadSalesSummary(eventId)
        + getTotalRevenue(organizerId)
    }

    class DefaultAuthService
    class DefaultEventService
    class DefaultPurchaseService
    class DefaultAnalyticsService

    AuthService <|.. DefaultAuthService
    EventService <|.. DefaultEventService
    PurchaseService <|.. DefaultPurchaseService
    AnalyticsService <|.. DefaultAnalyticsService

    DefaultAuthService --> UserRepository
    DefaultEventService --> EventRepository
    DefaultPurchaseService --> PurchaseRepository
    DefaultAnalyticsService --> PurchaseRepository
}

' ===== CONTROLLERS =====
package "Controllers" #Salmon {
    class LoginController {
        + handleLogin()
        + handleRegister()
    }

    class CustomerMainController {
        + handleViewDetails()
        + handlePurchaseTickets()
    }

    class OrganizerDashboardController {
        + onAddEvent()
        + onEditEvent()
        + loadAnalytics()
    }

    class EventFormController {
        + handleSaveEvent()
        + handleAddTicketType()
    }

    LoginController --> AuthService
    CustomerMainController --> EventService
    CustomerMainController --> PurchaseService
    OrganizerDashboardController --> EventService
    OrganizerDashboardController --> AnalyticsService
    EventFormController --> EventService
}

' ===== CONFIGURATION =====
package "Configuration" #LightGray {
    class ServiceRegistry {
        + {static} eventService()
        + {static} purchaseService()
        + {static} authService()
    }

    class SessionManager {
        + {static} login(user)
        + {static} getCurrentUser()
        + {static} logout()
    }

    class ViewNavigator {
        + {static} navigateToLogin()
        + {static} navigateToCustomerDashboard()
        + {static} navigateToOrganizerDashboard()
    }
}

ServiceRegistry --> Services
Controllers --> ServiceRegistry
Controllers --> SessionManager
Controllers --> ViewNavigator

@enduml
```

---

## Architecture Overview

### 4-Layer Architecture

```
┌─────────────────────────────────────────┐
│         CONTROLLERS (UI Layer)          │  ← JavaFX Controllers
├─────────────────────────────────────────┤
│         SERVICES (Business Logic)       │  ← Business Rules
├─────────────────────────────────────────┤
│      REPOSITORIES (Data Access)         │  ← Database Operations
├─────────────────────────────────────────┤
│           MODELS (Domain)               │  ← Domain Objects
└─────────────────────────────────────────┘
```

### Key Relationships

**User to Event**: One-to-Many (Organizer creates multiple events)
**Event to TicketType**: One-to-Many (Event has multiple ticket types)
**User to Purchase**: One-to-Many (Customer makes multiple purchases)
**Event to Purchase**: One-to-Many (Event has multiple purchases)

### Core Components

- **Models**: Data structures (User, Event, Purchase, TicketType)
- **Repositories**: Database CRUD operations (JDBC implementations)
- **Services**: Business logic (Authentication, Event management, Purchases, Analytics)
- **Controllers**: UI logic (Login, Customer/Organizer dashboards, Event forms)
- **Configuration**: Dependency injection and navigation (ServiceRegistry, SessionManager)

---

## How to Use This Diagram

### For PlantUML Tools:
1. Copy the PlantUML code between the ```plantuml markers
2. Paste into:
   - **Online**: https://www.plantuml.com/plantuml/uml/
   - **VS Code**: Install "PlantUML" extension
   - **IntelliJ**: Built-in PlantUML support
3. Generate PNG/SVG for presentation

### For Presentation Slides:
- Take screenshot of generated diagram
- Or use the simplified text architecture overview
- Show the 4-layer architecture diagram
- Explain key relationships section

---

## Quick Reference

**Total Classes**: 25+
**Packages**: 5 (Models, Repositories, Services, Controllers, Config)
**Design Patterns**: Repository, Service Layer, MVC, Dependency Injection
**Database**: SQLite with JDBC
**UI Framework**: JavaFX with FXML
