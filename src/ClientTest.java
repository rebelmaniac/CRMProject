package src;

/**
 * Test class for the Client class
 * Tests inheritance from Person and all Client-specific functionality
 *
 */
public class ClientTest {

    /**
     * Tests the constructor and inheritance from Person
     */
    public static void testConstructor() {
        System.out.println("Testing Client Constructor...");
        Client client = new Client();

        // Test inheritance from Person
        assert client.getId() == 0 : "Inherited ID should be 0";
        assert client.getFirstName() == null : "Inherited first name should be null";

        // Test default values for Client-specific fields
        assert client.getHourlyRate() == 0.0 : "Default hourly rate should be 0.0";
        assert client.getHoursWorked() == 0.0 : "Default hours worked should be 0.0";

        // Test ArrayList initialization
        assert client.getProjects() != null : "Projects list should be initialized";
        assert client.getPaidInvoice() != null : "Paid invoices list should be initialized";
        assert client.getPendingInvoice() != null : "Pending invoices list should be initialized";

        // Test empty lists
        assert client.getProjects().size() == 0 : "Projects list should be empty";
        assert client.getPaidInvoice().size() == 0 : "Paid invoices list should be empty";
        assert client.getPendingInvoice().size() == 0 : "Pending invoices list should be empty";

        System.out.println("✓ Constructor test passed");
    }

    /**
     * Tests hourly rate getter and setter methods
     */
    public static void testHourlyRateMethods() {
        System.out.println("Testing hourly rate methods...");
        Client client = new Client();

        // Test setting positive hourly rate
        client.setHourlyRate(75.50);
        assert client.getHourlyRate() == 75.50 : "Hourly rate should be 75.50";

        // Test setting zero hourly rate
        client.setHourlyRate(0.0);
        assert client.getHourlyRate() == 0.0 : "Hourly rate should be 0.0";

        // Test setting negative hourly rate (edge case)
        client.setHourlyRate(-10.0);
        assert client.getHourlyRate() == -10.0 : "Should accept negative hourly rate";

        System.out.println("✓ Hourly rate methods test passed");
    }

    /**
     * Tests hours worked getter and setter methods
     */
    public static void testHoursWorkedMethods() {
        System.out.println("Testing hours worked methods...");
        Client client = new Client();

        // Test setting positive hours
        client.setHoursWorked(40.5);
        assert client.getHoursWorked() == 40.5 : "Hours worked should be 40.5";

        // Test setting zero hours
        client.setHoursWorked(0.0);
        assert client.getHoursWorked() == 0.0 : "Hours worked should be 0.0";

        // Test setting fractional hours
        client.setHoursWorked(8.25);
        assert client.getHoursWorked() == 8.25 : "Hours worked should be 8.25";

        System.out.println("✓ Hours worked methods test passed");
    }

    /**
     * Tests project management methods
     */
    public static void testProjectMethods() {
        System.out.println("Testing project methods...");
        Client client = new Client();
        Project project1 = new Project(1, "Database Design", "Active");
        Project project2 = new Project(2, "API Development", "Planning");

        // Test adding projects
        client.addProject(project1);
        assert client.getProjects().size() == 1 : "Should have 1 project";
        assert client.getProjects().contains(project1) : "Should contain project1";

        client.addProject(project2);
        assert client.getProjects().size() == 2 : "Should have 2 projects";

        // Test removing projects
        client.removeProject(project1);
        assert client.getProjects().size() == 1 : "Should have 1 project after removal";
        assert !client.getProjects().contains(project1) : "Should not contain removed project";
        assert client.getProjects().contains(project2) : "Should still contain project2";

        System.out.println("✓ Project methods test passed");
    }

    /**
     * Tests paid invoice management methods
     */
    public static void testPaidInvoiceMethods() {
        System.out.println("Testing paid invoice methods...");
        Client client = new Client();
        Invoice invoice1 = new Invoice();
        invoice1.setId(1);
        invoice1.setStatus("Paid");

        Invoice invoice2 = new Invoice();
        invoice2.setId(2);
        invoice2.setStatus("Paid");

        // Test adding paid invoices
        client.addPaidInvoice(invoice1);
        assert client.getPaidInvoice().size() == 1 : "Should have 1 paid invoice";

        client.addPaidInvoice(invoice2);
        assert client.getPaidInvoice().size() == 2 : "Should have 2 paid invoices";

        // Test removing paid invoices
        client.removePaidInvoice(invoice1);
        assert client.getPaidInvoice().size() == 1 : "Should have 1 paid invoice after removal";
        assert !client.getPaidInvoice().contains(invoice1) : "Should not contain removed invoice";

        System.out.println("✓ Paid invoice methods test passed");
    }

    /**
     * Tests pending invoice management methods
     */
    public static void testPendingInvoiceMethods() {
        System.out.println("Testing pending invoice methods...");
        Client client = new Client();
        Invoice invoice1 = new Invoice();
        invoice1.setId(3);
        invoice1.setStatus("Pending");

        Invoice invoice2 = new Invoice();
        invoice2.setId(4);
        invoice2.setStatus("Pending");

        // Test adding pending invoices
        client.addPendingInvoice(invoice1);
        assert client.getPendingInvoice().size() == 1 : "Should have 1 pending invoice";

        client.addPendingInvoice(invoice2);
        assert client.getPendingInvoice().size() == 2 : "Should have 2 pending invoices";

        // Test removing pending invoices
        client.removePendingInvoice(invoice1);
        assert client.getPendingInvoice().size() == 1 : "Should have 1 pending invoice after removal";
        assert !client.getPendingInvoice().contains(invoice1) : "Should not contain removed invoice";

        System.out.println("✓ Pending invoice methods test passed");
    }

    /**
     * Tests complete client scenario with billing calculations
     */
    public static void testCompleteClientScenario() {
        System.out.println("Testing complete client scenario...");
        Client client = new Client();

        // Set up client details
        client.setId(3001);
        client.setFirstName("Michael");
        client.setLastName("Brown");
        client.setEmailAddress("michael.brown@client.com");
        client.setHourlyRate(85.00);
        client.setHoursWorked(160.0); // Full month

        // Add projects
        Project project = new Project(201, "Mobile App Development", "Active");
        client.addProject(project);

        // Add invoices
        Invoice paidInvoice = new Invoice();
        paidInvoice.setId(2001);
        paidInvoice.setStatus("Paid");
        client.addPaidInvoice(paidInvoice);

        Invoice pendingInvoice = new Invoice();
        pendingInvoice.setId(2002);
        pendingInvoice.setStatus("Pending");
        client.addPendingInvoice(pendingInvoice);

        // Verify all data
        assert "Michael".equals(client.getFirstName()) : "First name should be Michael";
        assert client.getHourlyRate() == 85.00 : "Hourly rate should be 85.00";
        assert client.getHoursWorked() == 160.0 : "Hours worked should be 160.0";
        assert client.getProjects().size() == 1 : "Should have 1 project";
        assert client.getPaidInvoice().size() == 1 : "Should have 1 paid invoice";
        assert client.getPendingInvoice().size() == 1 : "Should have 1 pending invoice";

        // Calculate potential earnings (this would be a business logic method)
        double potentialEarnings = client.getHourlyRate() * client.getHoursWorked();
        assert potentialEarnings == 13600.0 : "Potential earnings should be 13600.0";

        System.out.println("✓ Complete client scenario test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== ClientTest Suite ===");

        try {
            testConstructor();
            testHourlyRateMethods();
            testHoursWorkedMethods();
            testProjectMethods();
            testPaidInvoiceMethods();
            testPendingInvoiceMethods();
            testCompleteClientScenario();

            System.out.println("\n✅ All ClientTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== ClientTest Suite Complete ===\n");
    }
}