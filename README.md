# JavaFX Inventory Management System

## Tech Stack
- **IDE:** IntelliJIDEA
- **Language:** Java
- **Build Tool:** Apache Maven
- **UI Framework:** JavaFX (Managed via Maven)
- **Database:** SQLite (Accessed via JDBC & DAO Pattern)
- **Architecture:** Layered 3-Tier (Controller -> Service -> DAO -> Entity)
- **Coding AI assistant:** OpenCode

## Package Structure
- `com.inventory.app.controllers` - JavaFX UI event handlers
- `com.inventory.app.services`    - Business logic & coordination
- `com.inventory.app.dao`         - Database queries & JDBC mapping
- `com.inventory.app.model`       - Domain entities (User, Item, Customer, Invoice, InvoiceItem)
