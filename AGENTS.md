# AGENTS.md

Guidance for AI coding agents working in this repository.

## Project Overview

JavaFX desktop application for inventory and invoicing management. Pure Java 17 + JavaFX 21, SQLite persistence via JDBC — no Spring, no FXML, no external DI framework.

- **Build tool:** Maven (`pom.xml`)
- **Entry point:** `com.inventory.app.Main` (launches JavaFX `Application`)
- **Database:** embedded SQLite file `inventory.db` in the project root, auto-created on first launch
- **Tests:** JUnit 5 (`src/test/java`)

## Layered Architecture

The codebase follows a strict layered architecture built on the **Single Responsibility Principle** and **Dependency Inversion Principle**. Each layer has exactly one responsibility and only depends on layers below it — never the reverse.

```
View (JavaFX UI)  →  Controller  →  Service  →  DAO  →  Database
                        ↓              ↓
                     Entities      Entities
```

### Package Layout

| Package | Layer | Responsibility |
|---|---|---|
| `com.inventory.app.view` | View | Pure JavaFX UI. Renders graphical elements, collects user input, delegates all logic to controllers. **Must not contain business logic or service calls.** |
| `com.inventory.app.controller` | Controller | Handles user interactions: wires view events to service calls and manages navigation between views. Knows about services and views, never DAOs. |
| `com.inventory.app.service` | Service | Contains the main business operations/use cases of the system. Orchestrates DAOs and entities. **Only depends on DAOs and entities — never on controllers or views.** |
| `com.inventory.app.dao` | DAO | Handles all database interactions (SQL, JDBC). Maps database rows into entity objects and vice versa. **Only depends on entities and `DatabaseConnection`.** |
| `com.inventory.app.model` | Entity | Domain entities of the business. Hold attributes and entity-specific behavior/methods. **No database or UI code.** |

### Layer Rules

- **Entities (`model`)** — `Item`, `Customer`, `Invoice`, `InvoiceItem`, `User`. Hold the main attributes and entity-specific behavior (e.g., `Item.add_stock()`, `Item.substract_stock()`). Plain data + domain methods only.
- **DAOs (`dao`)** — `ItemDAO`, `CustomerDAO`, `InvoiceDAO`, `UserDAO`, `DatabaseConnection`. Execute SQL and map rows ↔ entities. No business rules.
- **Services (`service`)** — `ItemService`, `CustomerService`, `InvoiceService`, `UserService`. Implement use cases (e.g., `AddItem`, `FetchItems`, `SaveInvoice`, `Authenticate`). Depend only on DAOs and entities.
- **Controllers (`controller`)** — `LoginController`, `RegisterController`, etc. Handle UI interaction logic: call services and trigger view transitions via `ViewNavigator`. Views stay dumb — no logic, only GUI.
- **Views (`view`)** — `MainLayout`, `ViewNavigator`, `view/nodes/*`. Pure graphical user interface. All behavior is delegated upward.

### Communication Flow

1. User interacts with a **View** → event is handled by a **Controller**.
2. Controller calls a **Service** method for the business operation.
3. Service uses **DAOs** to persist/fetch **Entities**.
4. Service returns results (entities or primitives) to the Controller.
5. Controller updates the View or navigates to another view via `ViewNavigator`.

### Dependency Rules (enforce when writing code)

- Views never import services, DAOs, or entities for logic — only for display data passed by controllers.
- Controllers never touch DAOs or `DatabaseConnection` directly.
- Services never import controllers or views.
- DAOs never contain business rules — validation/behavior belongs in services or entities.
- New features should follow this flow: Entity → DAO → Service → Controller → View.

## Build & Run

```bash
mvn clean javafx:run    # run the app
mvn test                # run tests
mvn clean package       # build
```