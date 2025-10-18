package src;

import java.util.ArrayList;

/**
 * Test class for the BusinessOwner class
 * Tests inheritance from Person and all BusinessOwner-specific functionality
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class BusinessOwnerTest {

    /**
     * Tests the constructor and inheritance from Person
     */
    public static void testConstructor() {
        System.out.println("Testing BusinessOwner Constructor...");
        BusinessOwner owner = new BusinessOwner();

        // Test inheritance from Person
        assert owner.getId() == 0 : "Inherited ID should be 0";
        assert owner.getFirstName() == null : "Inherited first name should be null";

        // Test ArrayList initialization
        assert owner.getProjects() != null : "Projects list should be initialized";
        assert owner.getTotalInvoices() != null : "Total invoices list should be initialized";
        assert owner.getPaidInvoice() != null : "Paid invoices list should be initialized";
        assert owner.getPendingInvoice() != null : "Pending invoices list should be initialized";

        // Test empty lists
        assert owner.getProjects().size() == 0 : "Projects list should be empty";
        assert owner.getTotalInvoices().size() == 0 : "Total invoices list should be empty";

        System.out.println("✓ Constructor test passed");
    }

    /**
     * Tests project management methods
     */
    public static void testProjectMethods() {
        System.out.println("Testing project methods...");
        BusinessOwner owner = new BusinessOwner();
        Project project1 = new Project(1, "Website Development", "Active");
        Project project2 = new Project(2, "Mobile App", "Planning");

        // Test adding projects
        owner.addProject(project1);
        assert owner.getProjects().size() == 1 : "Should have 1 project";
        assert owner.getProjects().contains(project1) : "Should contain project1";

        owner.addProject(project2);
        assert owner.getProjects().size() == 2 : "Should have 2 projects";

        // Test removing projects
        owner.removeProject(project1);
        assert owner.getProjects().size() == 1 : "Should have 1 project after removal";
        assert !owner.getProjects().contains(project1) : "Should not contain removed project";
        assert owner.getProjects().contains(project2) : "Should still contain project2";

        System.out.println("✓ Project methods test passed");
    }

    /**
     * Tests paid invoice management methods
     */
    public static void testPaidInvoiceMethods() {
        System.out.println("Testing paid invoice methods...");
        BusinessOwner owner = new BusinessOwner();
        Invoice invoice1 = new Invoice();
        invoice1.setId(1);
        invoice1.setStatus("Paid");

        Invoice invoice2 = new Invoice();
        invoice2.setId(2);
        invoice2.setStatus("Paid");

        // Test adding paid invoices
        owner.addPaidInvoice(invoice1);
        assert owner.getPaidInvoice().size() == 1 : "Should have 1 paid invoice";

        owner.addPaidInvoice(invoice2);
        assert owner.getPaidInvoice().size() == 2 : "Should have 2 paid invoices";

        // Test removing paid invoices
        owner.removePaidInvoice(invoice1);
        assert owner.getPaidInvoice().size() == 1 : "Should have 1 paid invoice after removal";
        assert !owner.getPaidInvoice().contains(invoice1) : "Should not contain removed invoice";

        System.out.println("✓ Paid invoice methods test passed");
    }

    /**
     * Tests pending invoice management methods
     */
    public static void testPendingInvoiceMethods() {
        System.out.println("Testing pending invoice methods...");
        BusinessOwner owner = new BusinessOwner();
        Invoice invoice1 = new Invoice();
        invoice1.setId(3);
        invoice1.setStatus("Pending");

        Invoice invoice2 = new Invoice();
        invoice2.setId(4);
        invoice2.setStatus("Pending");

        // Test adding pending invoices
        owner.addPendingInvoice(invoice1);
        assert owner.getPendingInvoice().size() == 1 : "Should have 1 pending invoice";

        owner.addPendingInvoice(invoice2);
        assert owner.getPendingInvoice().size() == 2 : "Should have 2 pending invoices";

        // Test removing pending invoices
        owner.removePendingInvoice(invoice1);
        assert owner.getPendingInvoice().size() == 1 : "Should have 1 pending invoice after removal";
        assert !owner.getPendingInvoice().contains(invoice1) : "Should not contain removed invoice";

        System.out.println("✓ Pending invoice methods test passed");
    }

    /**
     * Tests total invoice management methods
     */
    public static void testTotalInvoiceMethods() {
        System.out.println("Testing total invoice methods...");
        BusinessOwner owner = new BusinessOwner();
        Invoice invoice1 = new Invoice();
        invoice1.setId(5);

        Invoice invoice2 = new Invoice();
        invoice2.setId(6);

        // Test adding total invoices
        owner.addTotalInvoice(invoice1);
        assert owner.getTotalInvoices().size() == 1 : "Should have 1 total invoice";

        owner.addTotalInvoice(invoice2);
        assert owner.getTotalInvoices().size() == 2 : "Should have 2 total invoices";

        // Test removing total invoices
        owner.removeTotalInvoice(invoice1);
        assert owner.getTotalInvoices().size() == 1 : "Should have 1 total invoice after removal";
        assert !owner.getTotalInvoices().contains(invoice1) : "Should not contain removed invoice";

        System.out.println("✓ Total invoice methods test passed");
    }

    /**
     * Tests complete business owner scenario
     */
    public static void testCompleteBusinessOwnerScenario() {
        System.out.println("Testing complete business owner scenario...");
        BusinessOwner owner = new BusinessOwner();

        // Set up person details
        owner.setId(2001);
        owner.setFirstName("Sarah");
        owner.setLastName("Johnson");
        owner.setEmailAddress("sarah.johnson@business.com");

        // Add projects
        Project project = new Project(101, "E-commerce Platform", "Active");
        owner.addProject(project);

        // Add invoices to different categories
        Invoice paidInvoice = new Invoice();
        paidInvoice.setId(1001);
        paidInvoice.setStatus("Paid");
        owner.addPaidInvoice(paidInvoice);
        owner.addTotalInvoice(paidInvoice);

        Invoice pendingInvoice = new Invoice();
        pendingInvoice.setId(1002);
        pendingInvoice.setStatus("Pending");
        owner.addPendingInvoice(pendingInvoice);
        owner.addTotalInvoice(pendingInvoice);

        // Verify all data
        assert "Sarah".equals(owner.getFirstName()) : "First name should be Sarah";
        assert owner.getProjects().size() == 1 : "Should have 1 project";
        assert owner.getPaidInvoice().size() == 1 : "Should have 1 paid invoice";
        assert owner.getPendingInvoice().size() == 1 : "Should have 1 pending invoice";
        assert owner.getTotalInvoices().size() == 2 : "Should have 2 total invoices";

        System.out.println("✓ Complete business owner scenario test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== BusinessOwnerTest Suite ===");

        try {
            testConstructor();
            testProjectMethods();
            testPaidInvoiceMethods();
            testPendingInvoiceMethods();
            testTotalInvoiceMethods();
            testCompleteBusinessOwnerScenario();

            System.out.println("\n✅ All BusinessOwnerTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== BusinessOwnerTest Suite Complete ===\n");
    }
}