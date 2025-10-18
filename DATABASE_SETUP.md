# CRM Database Setup Guide

## Prerequisites
- MySQL Server installed and running
- MySQL Connector/J JAR file: `mysql-connector-j-9.4.0.jar`

## Database Configuration

The application is configured to connect to MySQL with the following default settings:

- **Host:** localhost
- **Port:** 3306
- **Database:** crm_db
- **Username:** root
- **Password:** (empty)

### Changing Database Credentials

If you need to use different credentials, edit the `DatabaseManager.java` file:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/crm_db";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

## Setup Steps

### 1. Start MySQL Server

**For XAMPP Users:**
Make sure XAMPP is running. You can start it from the XAMPP Control Panel.

Check if MySQL is running:
```bash
ps aux | grep mysql | grep -v grep
```

**Test MySQL connection:**
```bash
/Applications/XAMPP/bin/mysql -u root
```

### 2. Create the Database

**For XAMPP Users:**
```bash
/Applications/XAMPP/bin/mysql -u root < setup_database.sql
```

**For standard MySQL installations:**
```bash
mysql -u root -p < setup_database.sql
```

Or manually create it in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS crm_db;
```

### 3. Compile the Application

Compile with the MySQL connector in the classpath:

```bash
cd src
javac -cp ".:/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar" \
  --module-path ~/Desktop/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml \
  DatabaseManager.java Person.java Client.java BusinessOwner.java \
  Project.java Note.java Task.java Invoice.java CRMManager.java \
  InvoiceCalendar.java Main.java
```

### 4. Run the Application

Run with both the MySQL connector and JavaFX in the classpath:

```bash
java -cp ".:/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar" \
  --module-path ~/Desktop/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml \
  Main
```

## Database Tables

The application will automatically create the following tables on first run:

1. **clients** - Stores client information
2. **projects** - Stores project details
3. **invoices** - Stores invoice records
4. **tasks** - Stores tasks within invoices
5. **project_clients** - Junction table linking projects to clients

## First Run Behavior

- If the database is empty, the application will automatically load sample data
- All subsequent data will be saved to the MySQL database
- Data persists automatically with every create/update operation

## Troubleshooting

### "Failed to connect to database"
- Ensure MySQL server is running
- Check that the database `crm_db` exists
- Verify username and password in `DatabaseManager.java`

### "MySQL JDBC Driver not found"
- Ensure the mysql-connector-j-9.4.0.jar path is correct in the compile/run commands
- The JAR file should be at: `/Users/rebelmaniac/Documents/Repos/Ivytech/SDEV 200/mysql-connector-j-9.4.0.jar`

### Connection refused
- Check if MySQL is running: `sudo systemctl status mysql` (Linux) or check Activity Monitor (Mac)
- Verify MySQL is listening on port 3306

## Data Management

### Viewing Data

**For XAMPP Users:**
```bash
/Applications/XAMPP/bin/mysql -u root -e "USE crm_db; SELECT * FROM clients;"
```

Or connect interactively:
```bash
/Applications/XAMPP/bin/mysql -u root
```

Then run SQL queries:
```sql
USE crm_db;
SELECT * FROM clients;
SELECT * FROM projects;
SELECT * FROM invoices;
```

### Clearing All Data

To reset the database (useful for testing):

```sql
USE crm_db;
DELETE FROM tasks;
DELETE FROM invoices;
DELETE FROM project_clients;
DELETE FROM projects;
DELETE FROM clients;
```

Or use the application's clearAllData() method (if exposed in the UI).
