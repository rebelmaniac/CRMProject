import java.util.ArrayList;
import java.util.Date;

/**
 * Manages all CRM business logic and data operations.
 * This class serves as the central controller for clients, projects, and invoices.
 * Handles CRUD operations and provides data for the GUI.
 * Provides data persistence through MySQL database.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class CRMManager {
    private DatabaseManager dbManager;
    private ArrayList<Client> clients;
    private ArrayList<Project> projects;
    private ArrayList<Invoice> invoices;
    private BusinessOwner businessOwner;
    private int nextClientId;
    private int nextProjectId;
    private int nextInvoiceId;

    /**
     * Constructor initializes all data structures and database connection
     */
    public CRMManager() {
        this.clients = new ArrayList<>();
        this.projects = new ArrayList<>();
        this.invoices = new ArrayList<>();
        this.businessOwner = new BusinessOwner();
        this.nextClientId = 1;
        this.nextProjectId = 1;
        this.nextInvoiceId = 1;

        // Initialize business owner
        businessOwner.setId(1);
        businessOwner.setFirstName("John");
        businessOwner.setLastName("Doe");
        businessOwner.setEmailAddress("john.doe@business.com");

        // Initialize database connection
        this.dbManager = new DatabaseManager();
    }

    // ==================== Client Management ====================

    /**
     * Adds a new client to the system and saves to database
     */
    public void addClient(Client client) {
        clients.add(client);
        if (dbManager != null && dbManager.isConnected()) {
            dbManager.saveClient(client);
            // ID is set by database, update nextClientId
            if (client.getId() >= nextClientId) {
                nextClientId = client.getId() + 1;
            }
        } else {
            client.setId(nextClientId++);
        }
    }

    /**
     * Removes a client from the system
     */
    public void removeClient(Client client) {
        clients.remove(client);
    }

    /**
     * Gets all clients
     */
    public ArrayList<Client> getAllClients() {
        return clients;
    }

    /**
     * Finds a client by ID
     */
    public Client getClientById(int id) {
        for (Client client : clients) {
            if (client.getId() == id) {
                return client;
            }
        }
        return null;
    }

    // ==================== Project Management ====================

    /**
     * Adds a new project to the system and saves to database
     */
    public void addProject(Project project) {
        projects.add(project);
        businessOwner.addProject(project);
        if (dbManager != null && dbManager.isConnected()) {
            dbManager.saveProject(project);
            // ID is set by database, update nextProjectId
            if (project.getId() >= nextProjectId) {
                nextProjectId = project.getId() + 1;
            }
        } else {
            project.setId(nextProjectId++);
        }
    }

    /**
     * Removes a project from the system
     */
    public void removeProject(Project project) {
        projects.remove(project);
        businessOwner.removeProject(project);
    }

    /**
     * Gets all projects
     */
    public ArrayList<Project> getAllProjects() {
        return projects;
    }

    /**
     * Finds a project by ID
     */
    public Project getProjectById(int id) {
        for (Project project : projects) {
            if (project.getId() == id) {
                return project;
            }
        }
        return null;
    }

    // ==================== Invoice Management ====================

    /**
     * Adds a new invoice to the system and saves to database
     */
    public void addInvoice(Invoice invoice) {
        invoices.add(invoice);
        businessOwner.addTotalInvoice(invoice);

        // Add to pending invoices by default
        if (invoice.getStatus() == null || !invoice.getStatus().equals("Paid")) {
            businessOwner.addPendingInvoice(invoice);
        }

        if (dbManager != null && dbManager.isConnected()) {
            dbManager.saveInvoice(invoice);
            // ID is set by database, update nextInvoiceId
            if (invoice.getId() >= nextInvoiceId) {
                nextInvoiceId = invoice.getId() + 1;
            }
        } else {
            invoice.setId(nextInvoiceId++);
        }
    }

    /**
     * Marks an invoice as paid and updates database
     */
    public void markInvoicePaid(Invoice invoice) {
        invoice.setStatus("Paid");
        businessOwner.removePendingInvoice(invoice);
        businessOwner.addPaidInvoice(invoice);

        // Update project paid hours
        Project project = getProjectById(invoice.getProjectId());
        if (project != null) {
            project.addPaidHours(invoice.getWorkedHours());
            if (dbManager != null && dbManager.isConnected()) {
                dbManager.updateProject(project);
            }
        }

        if (dbManager != null && dbManager.isConnected()) {
            dbManager.updateInvoice(invoice);
        }
    }

    /**
     * Marks an invoice as pending and updates database
     */
    public void markInvoicePending(Invoice invoice) {
        invoice.setStatus("Pending");
        businessOwner.removePaidInvoice(invoice);
        businessOwner.addPendingInvoice(invoice);

        if (dbManager != null && dbManager.isConnected()) {
            dbManager.updateInvoice(invoice);
        }
    }

    /**
     * Gets all invoices
     */
    public ArrayList<Invoice> getAllInvoices() {
        return invoices;
    }

    /**
     * Gets paid invoices
     */
    public ArrayList<Invoice> getPaidInvoices() {
        return businessOwner.getPaidInvoice();
    }

    /**
     * Gets pending invoices
     */
    public ArrayList<Invoice> getPendingInvoices() {
        return businessOwner.getPendingInvoice();
    }

    /**
     * Finds an invoice by ID
     */
    public Invoice getInvoiceById(int id) {
        for (Invoice invoice : invoices) {
            if (invoice.getId() == id) {
                return invoice;
            }
        }
        return null;
    }

    // ==================== Business Owner ====================

    /**
     * Gets the business owner
     */
    public BusinessOwner getBusinessOwner() {
        return businessOwner;
    }

    // ==================== Statistics & Analytics ====================

    /**
     * Calculates total revenue from paid invoices
     */
    public double getTotalRevenue() {
        double total = 0.0;
        for (Invoice invoice : businessOwner.getPaidInvoice()) {
            // Would need hourly rate from client/project to calculate actual revenue
            total += invoice.getWorkedHours();
        }
        return total;
    }

    /**
     * Calculates total pending revenue
     */
    public double getTotalPendingRevenue() {
        double total = 0.0;
        for (Invoice invoice : businessOwner.getPendingInvoice()) {
            total += invoice.getWorkedHours();
        }
        return total;
    }

    /**
     * Gets count of active projects
     */
    public int getActiveProjectCount() {
        int count = 0;
        for (Project project : projects) {
            if ("Active".equalsIgnoreCase(project.getStatus())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Gets count of active clients
     */
    public int getActiveClientCount() {
        int count = 0;
        for (Client client : clients) {
            if ("Active".equalsIgnoreCase(client.getClientStatus())) {
                count++;
            }
        }
        return count;
    }

    // ==================== Sample Data ====================

    // ==================== Database Persistence ====================

    /**
     * Saves all CRM data to MySQL database
     * Note: Individual operations already save to database, this is a no-op
     */
    public void saveData() {
        // Data is automatically saved to database on each operation
        // This method is kept for backwards compatibility
        System.out.println("Data saved to database (auto-save on each operation).");
    }

    /**
     * Loads CRM data from MySQL database. If database is unavailable, loads sample data.
     * @return true if data was loaded from database, false if sample data was loaded
     */
    public boolean loadData() {
        if (dbManager.connect()) {
            dbManager.initializeTables();

            // Load data from database
            this.clients = dbManager.loadClients();
            this.projects = dbManager.loadProjects();
            this.invoices = dbManager.loadInvoices();

            // Link clients to projects
            for (Project project : projects) {
                ArrayList<Client> projectClients = dbManager.loadProjectClients(project.getId(), clients);
                for (Client client : projectClients) {
                    project.addClient(client);
                }
            }

            // Populate business owner collections
            businessOwner.getProjects().clear();
            businessOwner.getTotalInvoices().clear();
            businessOwner.getPaidInvoice().clear();
            businessOwner.getPendingInvoice().clear();

            for (Project project : projects) {
                businessOwner.addProject(project);
            }

            for (Invoice invoice : invoices) {
                businessOwner.addTotalInvoice(invoice);
                if ("Paid".equals(invoice.getStatus())) {
                    businessOwner.addPaidInvoice(invoice);
                } else if ("Pending".equals(invoice.getStatus())) {
                    businessOwner.addPendingInvoice(invoice);
                }
            }

            // Update ID counters
            if (!clients.isEmpty()) {
                nextClientId = clients.stream().mapToInt(Client::getId).max().orElse(0) + 1;
            }
            if (!projects.isEmpty()) {
                nextProjectId = projects.stream().mapToInt(Project::getId).max().orElse(0) + 1;
            }
            if (!invoices.isEmpty()) {
                nextInvoiceId = invoices.stream().mapToInt(Invoice::getId).max().orElse(0) + 1;
            }

            // If database is empty, load sample data
            if (clients.isEmpty() && projects.isEmpty() && invoices.isEmpty()) {
                System.out.println("Database is empty. Loading sample data.");
                loadSampleData();
                return false;
            }

            System.out.println("Data loaded successfully from database.");
            System.out.println("Loaded " + clients.size() + " clients, " + projects.size() + " projects, " + invoices.size() + " invoices.");
            return true;
        } else {
            System.out.println("Could not connect to database. Loading sample data.");
            loadSampleData();
            return false;
        }
    }

    /**
     * Closes database connection
     */
    public void closeDatabase() {
        if (dbManager != null) {
            dbManager.disconnect();
        }
    }

    /**
     * Loads sample data for testing
     */
    public void loadSampleData() {
        // Create sample clients
        Client client1 = new Client();
        client1.setFirstName("Alice");
        client1.setLastName("Smith");
        client1.setEmailAddress("alice@techcorp.com");
        client1.setCompanyName("TechCorp Solutions");
        client1.setAddress("123 Tech Street, San Francisco, CA");
        client1.setClientStatus("Active");
        client1.setHourlyRate(150.0);
        addClient(client1);

        Client client2 = new Client();
        client2.setFirstName("Bob");
        client2.setLastName("Johnson");
        client2.setEmailAddress("bob@designstudio.com");
        client2.setCompanyName("Design Studio Inc");
        client2.setAddress("456 Creative Ave, New York, NY");
        client2.setClientStatus("Active");
        client2.setHourlyRate(120.0);
        addClient(client2);

        Client client3 = new Client();
        client3.setFirstName("Carol");
        client3.setLastName("Williams");
        client3.setEmailAddress("carol@startup.io");
        client3.setCompanyName("Startup Innovations");
        client3.setAddress("789 Innovation Blvd, Austin, TX");
        client3.setClientStatus("Prospect");
        client3.setHourlyRate(100.0);
        addClient(client3);

        // Create sample projects
        Project project1 = new Project(0, "Website Redesign", "Active");
        project1.setStartDate(new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000)); // 30 days ago
        project1.setTotalHours(100.0);
        project1.addClient(client1);
        addProject(project1);

        Project project2 = new Project(0, "Mobile App Development", "Active");
        project2.setStartDate(new Date(System.currentTimeMillis() - 15L * 24 * 60 * 60 * 1000)); // 15 days ago
        project2.setTotalHours(200.0);
        project2.addClient(client2);
        addProject(project2);

        Project project3 = new Project(0, "Brand Identity", "Completed");
        project3.setStartDate(new Date(System.currentTimeMillis() - 60L * 24 * 60 * 60 * 1000)); // 60 days ago
        project3.setEndDate(new Date(System.currentTimeMillis() - 10L * 24 * 60 * 60 * 1000)); // 10 days ago
        project3.setTotalHours(50.0);
        // Don't set paid hours manually - let markInvoicePaid handle it
        project3.addClient(client1);
        addProject(project3);

        // Create sample invoices
        Invoice invoice1 = new Invoice();
        invoice1.setProjectId(project1.getId());
        invoice1.setStatus("Paid");
        invoice1.setStartDate(new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000));
        invoice1.setEndDate(new Date(System.currentTimeMillis() - 23L * 24 * 60 * 60 * 1000));

        Task task1 = new Task();
        task1.setTitle("Homepage Design");
        task1.setExpectedHours(20.0);
        task1.setWorkedHours(25.0);
        invoice1.addTask(task1);
        invoice1.calculateWorkedHours();
        addInvoice(invoice1);
        markInvoicePaid(invoice1);

        Invoice invoice2 = new Invoice();
        invoice2.setProjectId(project1.getId());
        invoice2.setStatus("Pending");
        invoice2.setStartDate(new Date(System.currentTimeMillis() - 14L * 24 * 60 * 60 * 1000));
        invoice2.setEndDate(new Date(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000));

        Task task2 = new Task();
        task2.setTitle("Product Pages");
        task2.setExpectedHours(30.0);
        task2.setWorkedHours(28.0);
        invoice2.addTask(task2);
        invoice2.calculateWorkedHours();
        addInvoice(invoice2);

        Invoice invoice3 = new Invoice();
        invoice3.setProjectId(project2.getId());
        invoice3.setStatus("Pending");
        invoice3.setStartDate(new Date(System.currentTimeMillis() - 10L * 24 * 60 * 60 * 1000));
        invoice3.setEndDate(new Date(System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000));

        Task task3 = new Task();
        task3.setTitle("UI Implementation");
        task3.setExpectedHours(40.0);
        task3.setWorkedHours(42.0);
        invoice3.addTask(task3);
        invoice3.calculateWorkedHours();
        addInvoice(invoice3);

        Invoice invoice4 = new Invoice();
        invoice4.setProjectId(project3.getId());
        invoice4.setStatus("Paid");
        invoice4.setStartDate(new Date(System.currentTimeMillis() - 60L * 24 * 60 * 60 * 1000));
        invoice4.setEndDate(new Date(System.currentTimeMillis() - 45L * 24 * 60 * 60 * 1000));

        Task task4 = new Task();
        task4.setTitle("Logo Design");
        task4.setExpectedHours(25.0);
        task4.setWorkedHours(25.0);
        invoice4.addTask(task4);

        Task task5 = new Task();
        task5.setTitle("Brand Guidelines");
        task5.setExpectedHours(25.0);
        task5.setWorkedHours(25.0);
        invoice4.addTask(task5);

        invoice4.calculateWorkedHours();
        addInvoice(invoice4);
        markInvoicePaid(invoice4);
    }
}
