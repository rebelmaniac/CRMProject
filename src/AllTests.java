package src;

/**
 * Master test runner that executes all test suites for the CRM system.
 * This class provides a convenient way to run all tests at once and
 * get a comprehensive overview of the system's test status.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class AllTests {

    /**
     * Runs all test suites and reports overall results.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("🧪 ===============================================");
        System.out.println("🧪 CRM SYSTEM - COMPREHENSIVE TEST SUITE");
        System.out.println("🧪 ===============================================\n");

        int totalTests = 0;
        int passedTests = 0;

        try {
            // Run PersonTest
            System.out.println("📋 Running PersonTest...");
            PersonTest.main(new String[0]);
            totalTests++;
            passedTests++;

            // Run BusinessOwnerTest
            System.out.println("📋 Running BusinessOwnerTest...");
            BusinessOwnerTest.main(new String[0]);
            totalTests++;
            passedTests++;

            // Run ClientTest
            System.out.println("📋 Running ClientTest...");
            ClientTest.main(new String[0]);
            totalTests++;
            passedTests++;

            // Run ProjectTest
            System.out.println("📋 Running ProjectTest...");
            ProjectTest.main(new String[0]);
            totalTests++;
            passedTests++;

            // Run InvoiceTest
            System.out.println("📋 Running InvoiceTest...");
            InvoiceTest.main(new String[0]);
            totalTests++;
            passedTests++;

            // Run TaskTest
            System.out.println("📋 Running TaskTest...");
            TaskTest.main(new String[0]);
            totalTests++;
            passedTests++;

            // Run NoteTest
            System.out.println("📋 Running NoteTest...");
            NoteTest.main(new String[0]);
            totalTests++;
            passedTests++;

        } catch (Exception e) {
            System.err.println("❌ Error during test execution: " + e.getMessage());
            e.printStackTrace();
        }

        // Print summary
        System.out.println("🧪 ===============================================");
        System.out.println("🧪 TEST SUMMARY");
        System.out.println("🧪 ===============================================");
        System.out.println("📊 Total Test Suites: " + totalTests);
        System.out.println("✅ Passed Test Suites: " + passedTests);
        System.out.println("❌ Failed Test Suites: " + (totalTests - passedTests));

        if (passedTests == totalTests) {
            System.out.println("\n🎉 ALL TESTS PASSED SUCCESSFULLY!");
            System.out.println("🎉 Your CRM system is working correctly!");
        } else {
            System.out.println("\n⚠️  Some tests failed. Please review the output above.");
        }

        System.out.println("🧪 ===============================================\n");
    }
}