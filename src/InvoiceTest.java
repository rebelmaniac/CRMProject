package src;

import java.util.Date;

public class InvoiceTest {

    /**
     * Tests the constructor and default values
     */
    public static void testConstructor() {
        System.out.println("Testing Invoice Constructor...");
        Invoice invoice = new Invoice();

        // Test default values
        assert invoice.getId() == 0 : "Default ID should be 0";
        assert invoice.getProjectId() == 0 : "Default project ID should be 0";
        assert invoice.getWorkedHours() == 0.0 : "Default worked hours should be 0.0";
        assert invoice.getStartDate() == null : "Default start date should be null";
        assert invoice.getEndDate() == null : "Default end date should be null";
        assert invoice.getStatus() == null : "Default status should be null";

        // Test ArrayList initialization
        assert invoice.getTasks() != null : "Tasks list should be initialized";
        assert invoice.getTasks().size() == 0 : "Tasks list should be empty";

        System.out.println("✓ Constructor test passed");
    }

    /**
     * Tests basic getter and setter methods
     */
    public static void testBasicGettersSetters() {
        System.out.println("Testing basic getters and setters...");
        Invoice invoice = new Invoice();

        // Test valid positive ID
        invoice.setId(1001);
        assert invoice.getId() == 1001 : "ID should be 1001";

        // Test zero ID (should be valid)
        invoice.setId(0);
        assert invoice.getId() == 0 : "Should accept zero ID";

        // Test negative ID (should throw exception)
        try {
            invoice.setId(-1);
            assert false : "Should have thrown IllegalArgumentException for negative ID";
        } catch (IllegalArgumentException e) {
            // Expected behavior
            assert e.getMessage().contains("Invoice ID cannot be negative")
                    : "Exception message should mention negative Invoice ID";
        }

        // Test valid positive project ID
        invoice.setProjectId(500);
        assert invoice.getProjectId() == 500 : "Project ID should be 500";

        // Test negative project ID (should throw exception)
        try {
            invoice.setProjectId(-100);
            assert false : "Should have thrown IllegalArgumentException for negative project ID";
        } catch (IllegalArgumentException e) {
            // Expected behavior
            assert e.getMessage().contains("Project ID cannot be negative")
                    : "Exception message should mention negative Project ID";
        }

        // Test status
        invoice.setStatus("Pending");
        assert "Pending".equals(invoice.getStatus()) : "Status should be 'Pending'";

        System.out.println("✓ Basic getters and setters test passed");
    }

    /**
     * Tests date methods
     */
    public static void testDateMethods() {
        System.out.println("Testing date methods...");
        Invoice invoice = new Invoice();

        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + 86400000); // Add one day

        // Test start date
        invoice.setStartDate(startDate);
        assert invoice.getStartDate().equals(startDate) : "Start date should match";

        // Test end date
        invoice.setEndDate(endDate);
        assert invoice.getEndDate().equals(endDate) : "End date should match";

        // Test null dates
        invoice.setStartDate(null);
        assert invoice.getStartDate() == null : "Should accept null start date";

        invoice.setEndDate(null);
        assert invoice.getEndDate() == null : "Should accept null end date";

        System.out.println("✓ Date methods test passed");
    }

    /**
     * Tests task management methods
     */
    public static void testTaskMethods() {
        System.out.println("Testing task methods...");
        Invoice invoice = new Invoice();

        // Create test tasks
        Task task1 = new Task();
        task1.setTitle("Database Design");
        task1.setWorkedHours(8.0);

        Task task2 = new Task();
        task2.setTitle("API Development");
        task2.setWorkedHours(12.0);

        // Test adding tasks
        invoice.addTask(task1);
        assert invoice.getTasks().size() == 1 : "Should have 1 task";
        assert invoice.getTasks().contains(task1) : "Should contain task1";

        invoice.addTask(task2);
        assert invoice.getTasks().size() == 2 : "Should have 2 tasks";

        // Test removing tasks
        invoice.removeTask(task1);
        assert invoice.getTasks().size() == 1 : "Should have 1 task after removal";
        assert !invoice.getTasks().contains(task1) : "Should not contain removed task";
        assert invoice.getTasks().contains(task2) : "Should still contain task2";

        System.out.println("✓ Task methods test passed");
    }

    /**
     * Tests worked hours calculation
     */
    public static void testWorkedHoursCalculation() {
        System.out.println("Testing worked hours calculation...");
        Invoice invoice = new Invoice();

        // Create tasks with different hours
        Task task1 = new Task();
        task1.setTitle("Frontend Development");
        task1.setWorkedHours(16.0);

        Task task2 = new Task();
        task2.setTitle("Backend Development");
        task2.setWorkedHours(24.0);

        Task task3 = new Task();
        task3.setTitle("Testing");
        task3.setWorkedHours(8.0);

        // Add tasks and calculate hours
        invoice.addTask(task1);
        invoice.addTask(task2);
        invoice.addTask(task3);

        // Test calculation
        double calculatedHours = invoice.calculateWorkedHours();
        assert calculatedHours == 48.0 : "Calculated hours should be 48.0";
        assert invoice.getWorkedHours() == 48.0 : "Invoice worked hours should be 48.0";

        // Test with empty task list
        Invoice emptyInvoice = new Invoice();
        double emptyHours = emptyInvoice.calculateWorkedHours();
        assert emptyHours == 0.0 : "Empty invoice should have 0 hours";

        // Test after removing a task
        invoice.removeTask(task3);
        double recalculatedHours = invoice.calculateWorkedHours();
        assert recalculatedHours == 40.0 : "Hours should be 40.0 after removing 8-hour task";

        System.out.println("✓ Worked hours calculation test passed");
    }

    /**
     * Tests invoice status transitions
     */
    public static void testStatusTransitions() {
        System.out.println("Testing status transitions...");
        Invoice invoice = new Invoice();

        // Test typical status flow
        invoice.setStatus("Draft");
        assert "Draft".equals(invoice.getStatus()) : "Status should be 'Draft'";

        invoice.setStatus("Pending");
        assert "Pending".equals(invoice.getStatus()) : "Status should be 'Pending'";

        invoice.setStatus("Sent");
        assert "Sent".equals(invoice.getStatus()) : "Status should be 'Sent'";

        invoice.setStatus("Paid");
        assert "Paid".equals(invoice.getStatus()) : "Status should be 'Paid'";

        // Test edge cases
        invoice.setStatus("");
        assert "".equals(invoice.getStatus()) : "Should accept empty status";

        invoice.setStatus(null);
        assert invoice.getStatus() == null : "Should accept null status";

        System.out.println("✓ Status transitions test passed");
    }

    /**
     * Tests complete invoice scenario
     */
    public static void testCompleteInvoiceScenario() {
        System.out.println("Testing complete invoice scenario...");
        Invoice invoice = new Invoice();

        // Set up invoice details
        invoice.setId(2001);
        invoice.setProjectId(1001);
        invoice.setStatus("Draft");

        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + (7L * 24 * 60 * 60 * 1000)); // 7 days later
        invoice.setStartDate(startDate);
        invoice.setEndDate(endDate);

        // Add multiple tasks representing a week's work
        Task task1 = new Task();
        task1.setTitle("Requirements Analysis");
        task1.setWorkedHours(6.0);

        Task task2 = new Task();
        task2.setTitle("System Design");
        task2.setWorkedHours(10.0);

        Task task3 = new Task();
        task3.setTitle("Implementation");
        task3.setWorkedHours(20.0);

        Task task4 = new Task();
        task4.setTitle("Code Review");
        task4.setWorkedHours(4.0);

        invoice.addTask(task1);
        invoice.addTask(task2);
        invoice.addTask(task3);
        invoice.addTask(task4);

        // Calculate total hours
        double totalHours = invoice.calculateWorkedHours();
        assert totalHours == 40.0 : "Total hours should be 40.0 (full work week)";

        // Simulate invoice processing
        invoice.setStatus("Pending");
        assert "Pending".equals(invoice.getStatus()) : "Status should be updated to 'Pending'";

        invoice.setStatus("Sent");
        assert "Sent".equals(invoice.getStatus()) : "Status should be updated to 'Sent'";

        // Final verification
        assert invoice.getId() == 2001 : "Invoice ID should be 2001";
        assert invoice.getProjectId() == 1001 : "Project ID should be 1001";
        assert invoice.getTasks().size() == 4 : "Should have 4 tasks";
        assert invoice.getWorkedHours() == 40.0 : "Should have 40 hours total";
        assert invoice.getStartDate() != null : "Should have start date";
        assert invoice.getEndDate() != null : "Should have end date";

        System.out.println("✓ Complete invoice scenario test passed");
    }

    /**
     * Tests edge cases and error conditions
     */
    public static void testEdgeCases() {
        System.out.println("Testing edge cases...");
        Invoice invoice = new Invoice();

        // Test adding null task (should not crash)
        try {
            invoice.addTask(null);
            // If implementation allows null, verify it's handled
            assert invoice.getTasks().contains(null) : "Null task should be in list if allowed";
        } catch (Exception e) {
            // If implementation rejects null, that's also valid
            System.out.println("  Implementation correctly rejects null tasks");
        }

        // Test large numbers
        invoice.setId(Integer.MAX_VALUE);
        assert invoice.getId() == Integer.MAX_VALUE : "Should handle large ID values";

        invoice.setProjectId(Integer.MAX_VALUE);
        assert invoice.getProjectId() == Integer.MAX_VALUE : "Should handle large project ID values";

        // Verify negative IDs are still rejected in edge cases
        try {
            invoice.setId(-999);
            assert false : "Should reject very negative ID";
        } catch (IllegalArgumentException e) {
            // Expected behavior
        }

        try {
            invoice.setProjectId(-999);
            assert false : "Should reject very negative project ID";
        } catch (IllegalArgumentException e) {
            // Expected behavior
        }

        System.out.println("✓ Edge cases test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== InvoiceTest Suite ===");

        try {
            testConstructor();
            testBasicGettersSetters();
            testDateMethods();
            testTaskMethods();
            testWorkedHoursCalculation();
            testStatusTransitions();
            testCompleteInvoiceScenario();
            testEdgeCases();

            System.out.println("\n✅ All InvoiceTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== InvoiceTest Suite Complete ===\n");
    }
}