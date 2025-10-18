# CRM System with MySQL Database

A JavaFX-based Customer Relationship Management (CRM) system with MySQL database persistence.

## Features

- **Client Management** - Track clients with contact info, hourly rates, and project assignments
- **Project Management** - Manage projects with status tracking and hour calculations
- **Invoice Management** - Create and track invoices with tasks and hours worked
- **2-Week Calendar View** - Visual calendar showing invoices color-coded by status:
  - 🟢 Green: Paid invoices
  - 🟡 Yellow: Draft invoices
  - 🟠 Orange: Pending invoices
  - 🔴 Red: Overdue invoices
- **Custom Date Selection** - Set custom start/end dates for invoices using DatePickers
- **MySQL Database** - All data persists automatically to MySQL database

## Prerequisites

- Java JDK 17 or higher
- JavaFX SDK 21 (located at `~/Desktop/javafx-sdk-21/lib`)
- MySQL/MariaDB (via XAMPP or standalone installation)
- MySQL Connector/J 9.4.0 JAR file

## Quick Start

### 1. Database Setup

Make sure XAMPP is running, then create the database:

```bash
/Applications/XAMPP/bin/mysql -u root < setup_database.sql
```

The database `crm_db` will be created. Tables will be created automatically on first run.

### 2. Compile

```bash
./compile.sh
```

### 3. Run

```bash
./run.sh
```

## Manual Build Commands

If you prefer to compile and run manually:

**Compile:**
```bash
cd src
javac -cp ".:/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar" \
  --module-path ~/Desktop/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml \
  DatabaseManager.java Person.java Client.java BusinessOwner.java \
  Project.java Note.java Task.java Invoice.java CRMManager.java \
  InvoiceCalendar.java Main.java
```

**Run:**
```bash
cd src
java -cp ".:/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar" \
  --module-path ~/Desktop/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml \
  Main
```

## Database Configuration

Default MySQL connection settings (configurable in `DatabaseManager.java`):
- **Host:** localhost:3306
- **Database:** crm_db
- **Username:** root
- **Password:** (empty)

## Project Structure

```
CRM/
├── src/
│   ├── Main.java              # Main JavaFX application
│   ├── CRMManager.java         # Business logic manager
│   ├── DatabaseManager.java    # MySQL database operations
│   ├── InvoiceCalendar.java    # 2-week calendar view
│   ├── Client.java            # Client model
│   ├── Project.java           # Project model
│   ├── Invoice.java           # Invoice model
│   ├── Task.java              # Task model
│   ├── Person.java            # Base person class
│   ├── BusinessOwner.java     # Business owner model
│   └── Note.java              # Note model
├── compile.sh                 # Compilation script
├── run.sh                     # Run script
├── setup_database.sql         # Database setup SQL
├── DATABASE_SETUP.md          # Detailed setup guide
└── README.md                  # This file

Database Schema:
├── clients                    # Client information
├── projects                   # Project details
├── invoices                   # Invoice records
├── tasks                      # Tasks within invoices
└── project_clients           # Project-client relationships
```

## Usage

1. **Add Clients** - Click "+ New Client" in the Clients tab
2. **Add Projects** - Click "+ New Project" in the Projects tab
3. **Create Invoices** - Click "+ New Invoice" in the Invoices tab
   - Select project from dropdown
   - Choose custom start/end dates with DatePickers
   - Add task details and hours worked
4. **Mark Invoices as Paid** - Click "Mark Paid" button on any pending invoice
5. **View Calendar** - Check the Dashboard to see invoices in the 2-week calendar view

## Data Persistence

- **Auto-save**: All changes are automatically saved to MySQL on every operation
- **No manual save needed**: Database updates happen in real-time
- **Fallback**: If database is unavailable, sample data loads automatically

## Troubleshooting

See [DATABASE_SETUP.md](DATABASE_SETUP.md) for detailed troubleshooting steps.

**Common Issues:**

- **"Failed to connect to database"** - Make sure XAMPP MySQL is running
- **"MySQL JDBC Driver not found"** - Check the mysql-connector JAR path in compile/run scripts
- **"Database crm_db does not exist"** - Run `setup_database.sql` to create it

## Development

This project is on the `feature/invoice-calendar` branch with the following recent commits:

- MySQL database integration with mysql-connector-j-9.4.0.jar
- DatePicker fields for custom invoice dates
- 2-week calendar view with color-coded invoices
- Scrollable dashboard layout
- Auto-save functionality

## License

Educational project for SDEV 200 course.
