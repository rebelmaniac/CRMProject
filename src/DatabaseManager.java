import java.sql.*;
import java.util.ArrayList;

/**
 * Manages database connections and operations for the CRM system.
 * Handles all CRUD operations for clients, projects, and invoices using MySQL.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/crm_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Connection connection;
    private boolean connected = false;

    /**
     * Checks if database is connected
     */
    public boolean isConnected() {
        return connected && connection != null;
    }

    /**
     * Establishes connection to MySQL database
     */
    public boolean connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            connected = true;
            System.out.println("Database connection established successfully.");
            return true;
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
            connected = false;
            return false;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            System.err.println("Make sure MySQL is running and the database 'crm_db' exists.");
            connected = false;
            return false;
        }
    }

    /**
     * Closes database connection
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connected = false;
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }

    /**
     * Creates database tables if they don't exist
     */
    public void initializeTables() {
        try (Statement stmt = connection.createStatement()) {
            // Create clients table
            stmt.execute("CREATE TABLE IF NOT EXISTS clients (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "first_name VARCHAR(100), " +
                "last_name VARCHAR(100), " +
                "email VARCHAR(100), " +
                "company_name VARCHAR(200), " +
                "address VARCHAR(300), " +
                "client_status VARCHAR(50), " +
                "hourly_rate DECIMAL(10,2), " +
                "hours_worked DECIMAL(10,2) DEFAULT 0" +
                ")");

            // Create projects table
            stmt.execute("CREATE TABLE IF NOT EXISTS projects (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "project_name VARCHAR(200), " +
                "status VARCHAR(50), " +
                "start_date DATE, " +
                "end_date DATE, " +
                "total_hours DECIMAL(10,2) DEFAULT 0, " +
                "paid_hours DECIMAL(10,2) DEFAULT 0" +
                ")");

            // Create invoices table
            stmt.execute("CREATE TABLE IF NOT EXISTS invoices (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "project_id INT, " +
                "status VARCHAR(50), " +
                "start_date DATE, " +
                "end_date DATE, " +
                "worked_hours DECIMAL(10,2) DEFAULT 0, " +
                "FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE" +
                ")");

            // Create tasks table
            stmt.execute("CREATE TABLE IF NOT EXISTS tasks (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "invoice_id INT, " +
                "title VARCHAR(200), " +
                "start_date DATE, " +
                "end_date DATE, " +
                "expected_hours DECIMAL(10,2) DEFAULT 0, " +
                "worked_hours DECIMAL(10,2) DEFAULT 0, " +
                "FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE" +
                ")");

            // Create project_clients junction table
            stmt.execute("CREATE TABLE IF NOT EXISTS project_clients (" +
                "project_id INT, " +
                "client_id INT, " +
                "PRIMARY KEY (project_id, client_id), " +
                "FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE" +
                ")");

            System.out.println("Database tables initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== Client Operations ====================

    /**
     * Saves a client to the database
     */
    public void saveClient(Client client) {
        String sql = "INSERT INTO clients (first_name, last_name, email, company_name, address, client_status, hourly_rate, hours_worked) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, client.getFirstName());
            pstmt.setString(2, client.getLastName());
            pstmt.setString(3, client.getEmailAddress());
            pstmt.setString(4, client.getCompanyName());
            pstmt.setString(5, client.getAddress());
            pstmt.setString(6, client.getClientStatus());
            pstmt.setDouble(7, client.getHourlyRate());
            pstmt.setDouble(8, client.getHoursWorked());

            pstmt.executeUpdate();

            // Get generated ID
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    client.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving client: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads all clients from the database
     */
    public ArrayList<Client> loadClients() {
        ArrayList<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Client client = new Client();
                client.setId(rs.getInt("id"));
                client.setFirstName(rs.getString("first_name"));
                client.setLastName(rs.getString("last_name"));
                client.setEmailAddress(rs.getString("email"));
                client.setCompanyName(rs.getString("company_name"));
                client.setAddress(rs.getString("address"));
                client.setClientStatus(rs.getString("client_status"));
                client.setHourlyRate(rs.getDouble("hourly_rate"));
                client.setHoursWorked(rs.getDouble("hours_worked"));
                clients.add(client);
            }
        } catch (SQLException e) {
            System.err.println("Error loading clients: " + e.getMessage());
            e.printStackTrace();
        }

        return clients;
    }

    // ==================== Project Operations ====================

    /**
     * Saves a project to the database
     */
    public void saveProject(Project project) {
        String sql = "INSERT INTO projects (project_name, status, start_date, end_date, total_hours, paid_hours) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, project.getProjectName());
            pstmt.setString(2, project.getStatus());
            pstmt.setDate(3, project.getStartDate() != null ? new java.sql.Date(project.getStartDate().getTime()) : null);
            pstmt.setDate(4, project.getEndDate() != null ? new java.sql.Date(project.getEndDate().getTime()) : null);
            pstmt.setDouble(5, project.getTotalHours());
            pstmt.setDouble(6, project.getPaidHours());

            pstmt.executeUpdate();

            // Get generated ID
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    project.setId(rs.getInt(1));
                }
            }

            // Save project-client associations
            for (Client client : project.getClients()) {
                saveProjectClient(project.getId(), client.getId());
            }
        } catch (SQLException e) {
            System.err.println("Error saving project: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Updates an existing project in the database
     */
    public void updateProject(Project project) {
        String sql = "UPDATE projects SET project_name=?, status=?, start_date=?, end_date=?, total_hours=?, paid_hours=? WHERE id=?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, project.getProjectName());
            pstmt.setString(2, project.getStatus());
            pstmt.setDate(3, project.getStartDate() != null ? new java.sql.Date(project.getStartDate().getTime()) : null);
            pstmt.setDate(4, project.getEndDate() != null ? new java.sql.Date(project.getEndDate().getTime()) : null);
            pstmt.setDouble(5, project.getTotalHours());
            pstmt.setDouble(6, project.getPaidHours());
            pstmt.setInt(7, project.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating project: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads all projects from the database
     */
    public ArrayList<Project> loadProjects() {
        ArrayList<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Project project = new Project();
                project.setId(rs.getInt("id"));
                project.setProjectName(rs.getString("project_name"));
                project.setStatus(rs.getString("status"));

                java.sql.Date startDate = rs.getDate("start_date");
                if (startDate != null) project.setStartDate(new java.util.Date(startDate.getTime()));

                java.sql.Date endDate = rs.getDate("end_date");
                if (endDate != null) project.setEndDate(new java.util.Date(endDate.getTime()));

                project.setTotalHours(rs.getDouble("total_hours"));
                project.setPaidHours(rs.getDouble("paid_hours"));
                projects.add(project);
            }
        } catch (SQLException e) {
            System.err.println("Error loading projects: " + e.getMessage());
            e.printStackTrace();
        }

        return projects;
    }

    /**
     * Saves project-client association
     */
    private void saveProjectClient(int projectId, int clientId) {
        String sql = "INSERT IGNORE INTO project_clients (project_id, client_id) VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, projectId);
            pstmt.setInt(2, clientId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving project-client association: " + e.getMessage());
        }
    }

    /**
     * Loads clients for a specific project
     */
    public ArrayList<Client> loadProjectClients(int projectId, ArrayList<Client> allClients) {
        ArrayList<Client> projectClients = new ArrayList<>();
        String sql = "SELECT client_id FROM project_clients WHERE project_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, projectId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int clientId = rs.getInt("client_id");
                    for (Client client : allClients) {
                        if (client.getId() == clientId) {
                            projectClients.add(client);
                            break;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading project clients: " + e.getMessage());
        }

        return projectClients;
    }

    // ==================== Invoice Operations ====================

    /**
     * Saves an invoice to the database
     */
    public void saveInvoice(Invoice invoice) {
        String sql = "INSERT INTO invoices (project_id, status, start_date, end_date, worked_hours) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, invoice.getProjectId());
            pstmt.setString(2, invoice.getStatus());
            pstmt.setDate(3, invoice.getStartDate() != null ? new java.sql.Date(invoice.getStartDate().getTime()) : null);
            pstmt.setDate(4, invoice.getEndDate() != null ? new java.sql.Date(invoice.getEndDate().getTime()) : null);
            pstmt.setDouble(5, invoice.getWorkedHours());

            pstmt.executeUpdate();

            // Get generated ID
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    invoice.setId(rs.getInt(1));
                }
            }

            // Save tasks
            for (Task task : invoice.getTasks()) {
                saveTask(task, invoice.getId());
            }
        } catch (SQLException e) {
            System.err.println("Error saving invoice: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Updates an existing invoice in the database
     */
    public void updateInvoice(Invoice invoice) {
        String sql = "UPDATE invoices SET project_id=?, status=?, start_date=?, end_date=?, worked_hours=? WHERE id=?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, invoice.getProjectId());
            pstmt.setString(2, invoice.getStatus());
            pstmt.setDate(3, invoice.getStartDate() != null ? new java.sql.Date(invoice.getStartDate().getTime()) : null);
            pstmt.setDate(4, invoice.getEndDate() != null ? new java.sql.Date(invoice.getEndDate().getTime()) : null);
            pstmt.setDouble(5, invoice.getWorkedHours());
            pstmt.setInt(6, invoice.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating invoice: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads all invoices from the database
     */
    public ArrayList<Invoice> loadInvoices() {
        ArrayList<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT * FROM invoices";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Invoice invoice = new Invoice();
                invoice.setId(rs.getInt("id"));
                invoice.setProjectId(rs.getInt("project_id"));
                invoice.setStatus(rs.getString("status"));

                java.sql.Date startDate = rs.getDate("start_date");
                if (startDate != null) invoice.setStartDate(new java.util.Date(startDate.getTime()));

                java.sql.Date endDate = rs.getDate("end_date");
                if (endDate != null) invoice.setEndDate(new java.util.Date(endDate.getTime()));

                // Load tasks for this invoice
                loadTasksForInvoice(invoice);
                invoice.calculateWorkedHours();

                invoices.add(invoice);
            }
        } catch (SQLException e) {
            System.err.println("Error loading invoices: " + e.getMessage());
            e.printStackTrace();
        }

        return invoices;
    }

    // ==================== Task Operations ====================

    /**
     * Saves a task to the database
     */
    private void saveTask(Task task, int invoiceId) {
        String sql = "INSERT INTO tasks (invoice_id, title, start_date, end_date, expected_hours, worked_hours) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, invoiceId);
            pstmt.setString(2, task.getTitle());
            pstmt.setDate(3, task.getStartDate() != null ? new java.sql.Date(task.getStartDate().getTime()) : null);
            pstmt.setDate(4, task.getEndDate() != null ? new java.sql.Date(task.getEndDate().getTime()) : null);
            pstmt.setDouble(5, task.getExpectedHours());
            pstmt.setDouble(6, task.getWorkedHours());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving task: " + e.getMessage());
        }
    }

    /**
     * Loads tasks for a specific invoice
     */
    private void loadTasksForInvoice(Invoice invoice) {
        String sql = "SELECT * FROM tasks WHERE invoice_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, invoice.getId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Task task = new Task();
                    task.setTitle(rs.getString("title"));

                    java.sql.Date startDate = rs.getDate("start_date");
                    if (startDate != null) task.setStartDate(new java.util.Date(startDate.getTime()));

                    java.sql.Date endDate = rs.getDate("end_date");
                    if (endDate != null) task.setEndDate(new java.util.Date(endDate.getTime()));

                    task.setExpectedHours(rs.getDouble("expected_hours"));
                    task.setWorkedHours(rs.getDouble("worked_hours"));

                    invoice.addTask(task);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
    }

    /**
     * Clears all data from database (useful for testing)
     */
    public void clearAllData() {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM tasks");
            stmt.execute("DELETE FROM invoices");
            stmt.execute("DELETE FROM project_clients");
            stmt.execute("DELETE FROM projects");
            stmt.execute("DELETE FROM clients");
            System.out.println("All data cleared from database.");
        } catch (SQLException e) {
            System.err.println("Error clearing data: " + e.getMessage());
        }
    }
}
