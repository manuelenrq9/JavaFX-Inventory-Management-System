# JavaFX Inventory Management System

A robust, enterprise-grade Desktop Inventory and Invoicing application built from scratch using pure JavaFX and native SQLite, adhering strictly to a 3-tier architectural pattern without external heavyweight frameworks.

## Tech Stack
- **Language:** Java 17
- **Build Tool:** Apache Maven
- **UI Framework:** JavaFX 21.0.2 (Managed via Maven)
- **Database:** SQLite (Accessed via JDBC 3.45.1.0 & DAO Pattern)
- **Architecture:** Layered 3-Tier (Controller -> Service -> DAO -> Entity)

---

## Architecture & Domain Model (UML Class Diagram)

The system is structured around 5 core domain entities (`User`, `Item`, `Customer`, `Invoice`, and `InvoiceItem`) with strict separation of concerns across layers.

![UML Class Diagram](assets/uml-class-diagram.svg)

---

## Package Structure
- `com.inventory.app.controllers` - JavaFX UI event handlers & screen coordinators
- `com.inventory.app.services`    - Business logic validation & transaction orchestration
- `com.inventory.app.dao`         - Database queries, JDBC mapping, and transactional safety
- `com.inventory.app.model`       - Core domain entities & business logic rules

---

## Database & Persistence
The application uses an embedded **SQLite** database (`inventory.db`).
- Tables and relational schemas (with enforced foreign key constraints via `PRAGMA foreign_keys = ON;`) are automatically generated on the first application launch.
- No manual SQL server installation or configuration is required.

---

## Getting Started
1. Clone the repository:
   ```bash
   git clone [https://github.com/manuelenrq9/JavaFX-Inventory-Management-System.git](https://github.com/manuelenrq9/JavaFX-Inventory-Management-System.git)

2. Build and run using Maven:
   ```bash
   mvn clean javafx:run