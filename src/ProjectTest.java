package src;

import java.util.Date;

/**
 * Test class for the Project class
 * Tests all functionality including constructors, getters, setters, and
 * business logic
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class ProjectTest {

    /**
     * Tests the default constructor
     */
    public static void testDefaultConstructor() {
        System.out.println("Testing Project default constructor...");
        Project project = new Project();

        // Test default values
        assert project.getId() == 0 : "Default ID should be 0";
        assert project.getProjectName() == null : "Default project name should be null";
        assert project.getStatus() == null : "Default status should be null";
        assert project.getTotalHours() == 0.0 : "Default total hours should be 0.0";
        assert project.getPaidHours() == 0.0 : "Default paid hours should be 0.0";
        assert project.getPercentageCompleted() == 0.0 : "Default percentage should be 0.0";

        // Test ArrayList initialization
        assert project.getClients() != null : "Clients list should be initialized";
        assert project.getNotes() != null : "Notes list should be initialized";
        assert project.getClients().size() == 0 : "Clients list should be empty";
        assert project.getNotes().size() == 0 : "Notes list should be empty";

        System.out.println("✓ Default constructor test passed");
    }

    /**
     * Tests the parameterized constructor
     */
    public static void testParameterizedConstructor() {
        System.out.println("Testing Project parameterized constructor...");
        Project project = new Project(100, "E-commerce Website", "Active");

        // Test constructor parameters
        assert project.getId() == 100 : "ID should be 100";
        assert "E-commerce Website".equals(project.getProjectName()) : "Project name should be 'E-commerce Website'";
        assert "Active".equals(project.getStatus()) : "Status should be 'Active'";

        // Test inherited default values
        assert project.getTotalHours() == 0.0 : "Total hours should be 0.0";
        assert project.getPaidHours() == 0.0 : "Paid hours should be 0.0";

        // Test constructor with negative ID (should throw exception)
        try {
            Project invalidProject = new Project(-1, "Invalid Project", "Active");
            assert false : "Should have thrown IllegalArgumentException for negative ID in constructor";
        } catch (IllegalArgumentException e) {
            // Expected behavior
            assert e.getMessage().contains("Project ID cannot be negative")
                    : "Exception message should mention negative Project ID";
        }

        System.out.println("✓ Parameterized constructor test passed");
    }

    /**
     * Tests basic getter and setter methods
     */
    public static void testBasicGettersSetters() {
        System.out.println("Testing basic getters and setters...");
        Project project = new Project();

        // Test valid positive ID
        project.setId(500);
        assert project.getId() == 500 : "ID should be 500";

        // Test zero ID (should be valid)
        project.setId(0);
        assert project.getId() == 0 : "Should accept zero ID";

        // Test negative ID (should throw exception)
        try {
            project.setId(-1);
            assert false : "Should have thrown IllegalArgumentException for negative ID";
        } catch (IllegalArgumentException e) {
            // Expected behavior
            assert e.getMessage().contains("Project ID cannot be negative")
                    : "Exception message should mention negative Project ID";
        }

        // Test project name
        project.setProjectName("Mobile Application");
        assert "Mobile Application".equals(project.getProjectName()) : "Project name should be 'Mobile Application'";

        // Test status
        project.setStatus("In Progress");
        assert "In Progress".equals(project.getStatus()) : "Status should be 'In Progress'";

        System.out.println("✓ Basic getters and setters test passed");
    }

    /**
     * Tests date methods
     */
    public static void testDateMethods() {
        System.out.println("Testing date methods...");
        Project project = new Project();

        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + 86400000); // Add one day

        // Test start date
        project.setStartDate(startDate);
        assert project.getStartDate().equals(startDate) : "Start date should match";

        // Test end date
        project.setEndDate(endDate);
        assert project.getEndDate().equals(endDate) : "End date should match";

        // Test null dates
        project.setStartDate(null);
        assert project.getStartDate() == null : "Should accept null start date";

        System.out.println("✓ Date methods test passed");
    }

    /**
     * Tests client management methods
     */
    public static void testClientMethods() {
        System.out.println("Testing client methods...");
        Project project = new Project();
        Client client1 = new Client();
        client1.setId(1);
        client1.setFirstName("Alice");

        Client client2 = new Client();
        client2.setId(2);
        client2.setFirstName("Bob");

        // Test adding clients
        project.addClient(client1);
        assert project.getClients().size() == 1 : "Should have 1 client";
        assert project.getClients().contains(client1) : "Should contain client1";

        project.addClient(client2);
        assert project.getClients().size() == 2 : "Should have 2 clients";

        // Test removing clients
        project.removeClient(client1);
        assert project.getClients().size() == 1 : "Should have 1 client after removal";
        assert !project.getClients().contains(client1) : "Should not contain removed client";
        assert project.getClients().contains(client2) : "Should still contain client2";

        System.out.println("✓ Client methods test passed");
    }

    /**
     * Tests note management methods
     */
    public static void testNoteMethods() {
        System.out.println("Testing note methods...");
        Project project = new Project();
        Note note1 = new Note();
        note1.updateNote("Initial project meeting completed");

        Note note2 = new Note();
        note2.updateNote("Requirements gathering phase started");

        // Test adding notes
        project.addNote(note1);
        assert project.getNotes().size() == 1 : "Should have 1 note";
        assert project.getNotes().contains(note1) : "Should contain note1";

        project.addNote(note2);
        assert project.getNotes().size() == 2 : "Should have 2 notes";

        // Test removing notes
        project.removeNote(note1);
        assert project.getNotes().size() == 1 : "Should have 1 note after removal";
        assert !project.getNotes().contains(note1) : "Should not contain removed note";

        System.out.println("✓ Note methods test passed");
    }

    /**
     * Tests hours management and calculation methods
     */
    public static void testHoursMethods() {
        System.out.println("Testing hours methods...");
        Project project = new Project();

        // Test setting total hours
        project.setTotalHours(100.0);
        assert project.getTotalHours() == 100.0 : "Total hours should be 100.0";

        // Test adding hours
        project.addTotalHours(25.0);
        assert project.getTotalHours() == 125.0 : "Total hours should be 125.0 after adding";

        // Test subtracting hours
        project.subtractTotalHours(15.0);
        assert project.getTotalHours() == 110.0 : "Total hours should be 110.0 after subtracting";

        // Test paid hours
        project.setPaidHours(50.0);
        assert project.getPaidHours() == 50.0 : "Paid hours should be 50.0";

        project.addPaidHours(20.0);
        assert project.getPaidHours() == 70.0 : "Paid hours should be 70.0 after adding";

        project.subtractPaidHours(10.0);
        assert project.getPaidHours() == 60.0 : "Paid hours should be 60.0 after subtracting";

        System.out.println("✓ Hours methods test passed");
    }

    /**
     * Tests percentage completion calculation
     */
    public static void testPercentageCalculation() {
        System.out.println("Testing percentage calculation...");
        Project project = new Project();

        // Test calculation with valid hours
        project.setTotalHours(100.0);
        project.setPaidHours(50.0);
        // calculateCompleted() should be called automatically by setPaidHours()
        assert project.getPercentageCompleted() == 50.0 : "Percentage should be 50.0%";

        // Test calculation with different values
        project.addPaidHours(25.0); // Now 75 paid hours
        assert project.getPercentageCompleted() == 75.0 : "Percentage should be 75.0%";

        // Test edge case: zero total hours
        project.setTotalHours(0.0);
        assert project.getPercentageCompleted() == 0.0 : "Percentage should be 0.0% when total hours is 0";

        // Test edge case: more paid hours than total
        project.setTotalHours(50.0);
        project.setPaidHours(75.0);
        assert project.getPercentageCompleted() == 150.0 : "Percentage should be 150.0% (over-budget)";

        System.out.println("✓ Percentage calculation test passed");
    }

    /**
     * Tests complete project lifecycle scenario
     */
    public static void testCompleteProjectScenario() {
        System.out.println("Testing complete project scenario...");

        // Create project with constructor
        Project project = new Project(1001, "Customer Portal", "Planning");

        // Set dates
        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + (30L * 24 * 60 * 60 * 1000)); // 30 days later
        project.setStartDate(startDate);
        project.setEndDate(endDate);

        // Add clients
        Client client = new Client();
        client.setId(5001);
        client.setFirstName("Jennifer");
        client.setLastName("Davis");
        project.addClient(client);

        // Add notes
        Note note = new Note();
        note.updateNote("Project kickoff meeting scheduled");
        project.addNote(note);

        // Set up hours and track progress
        project.setTotalHours(200.0);
        project.setPaidHours(0.0);

        // Simulate project progress
        project.setStatus("In Progress");
        project.addPaidHours(50.0); // 25% complete
        assert project.getPercentageCompleted() == 25.0 : "Should be 25% complete";

        project.addPaidHours(50.0); // 50% complete
        assert project.getPercentageCompleted() == 50.0 : "Should be 50% complete";

        // Complete project
        project.setPaidHours(200.0);
        project.setStatus("Completed");
        assert project.getPercentageCompleted() == 100.0 : "Should be 100% complete";

        // Verify final state
        assert project.getId() == 1001 : "ID should be 1001";
        assert "Customer Portal".equals(project.getProjectName()) : "Name should be 'Customer Portal'";
        assert "Completed".equals(project.getStatus()) : "Status should be 'Completed'";
        assert project.getClients().size() == 1 : "Should have 1 client";
        assert project.getNotes().size() == 1 : "Should have 1 note";

        System.out.println("✓ Complete project scenario test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== ProjectTest Suite ===");

        try {
            testDefaultConstructor();
            testParameterizedConstructor();
            testBasicGettersSetters();
            testDateMethods();
            testClientMethods();
            testNoteMethods();
            testHoursMethods();
            testPercentageCalculation();
            testCompleteProjectScenario();

            System.out.println("\n✅ All ProjectTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== ProjectTest Suite Complete ===\n");
    }
}