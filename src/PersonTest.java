package src;

/**
 * Test class for the Person class
 * Tests all functionality including getters, setters, and edge cases
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class PersonTest {

    /**
     * Tests the basic constructor and default values
     */
    public static void testConstructor() {
        System.out.println("Testing Person Constructor...");
        Person person = new Person();

        // Test that new Person has default values
        assert person.getId() == 0 : "Default ID should be 0";
        assert person.getFirstName() == null : "Default first name should be null";
        assert person.getLastName() == null : "Default last name should be null";
        assert person.getEmailAddress() == null : "Default email should be null";

        System.out.println("✓ Constructor test passed");
    }

    /**
     * Tests the ID getter and setter methods
     */
    public static void testIdMethods() {
        System.out.println("Testing ID methods...");
        Person person = new Person();

        // Test setting and getting valid positive ID
        person.setId(12345);
        assert person.getId() == 12345 : "ID should be 12345";

        // Test zero ID (should be valid)
        person.setId(0);
        assert person.getId() == 0 : "Should accept zero ID";

        // Test negative ID (should throw exception)
        try {
            person.setId(-1);
            assert false : "Should have thrown IllegalArgumentException for negative ID";
        } catch (IllegalArgumentException e) {
            // Expected behavior
            assert e.getMessage().contains("ID cannot be negative") : "Exception message should mention negative ID";
        }

        // Test very large ID
        person.setId(Integer.MAX_VALUE);
        assert person.getId() == Integer.MAX_VALUE : "Should handle large ID values";

        System.out.println("✓ ID methods test passed");
    }

    /**
     * Tests the first name getter and setter methods
     */
    public static void testFirstNameMethods() {
        System.out.println("Testing first name methods...");
        Person person = new Person();

        // Test setting and getting first name
        person.setFirstName("John");
        assert "John".equals(person.getFirstName()) : "First name should be 'John'";

        // Test empty string
        person.setFirstName("");
        assert "".equals(person.getFirstName()) : "Should accept empty string";

        // Test null
        person.setFirstName(null);
        assert person.getFirstName() == null : "Should accept null";

        System.out.println("✓ First name methods test passed");
    }

    /**
     * Tests the last name getter and setter methods
     */
    public static void testLastNameMethods() {
        System.out.println("Testing last name methods...");
        Person person = new Person();

        // Test setting and getting last name
        person.setLastName("Doe");
        assert "Doe".equals(person.getLastName()) : "Last name should be 'Doe'";

        // Test empty string
        person.setLastName("");
        assert "".equals(person.getLastName()) : "Should accept empty string";

        // Test null
        person.setLastName(null);
        assert person.getLastName() == null : "Should accept null";

        System.out.println("✓ Last name methods test passed");
    }

    /**
     * Tests the email address getter and setter methods
     */
    public static void testEmailMethods() {
        System.out.println("Testing email methods...");
        Person person = new Person();

        // Test setting and getting email
        person.setEmailAddress("john.doe@example.com");
        assert "john.doe@example.com".equals(person.getEmailAddress()) : "Email should be 'john.doe@example.com'";

        // Test empty string
        person.setEmailAddress("");
        assert "".equals(person.getEmailAddress()) : "Should accept empty string";

        // Test null
        person.setEmailAddress(null);
        assert person.getEmailAddress() == null : "Should accept null";

        System.out.println("✓ Email methods test passed");
    }

    /**
     * Tests a complete person setup scenario
     */
    public static void testCompletePersonSetup() {
        System.out.println("Testing complete person setup...");
        Person person = new Person();

        // Set up a complete person
        person.setId(1001);
        person.setFirstName("Jane");
        person.setLastName("Smith");
        person.setEmailAddress("jane.smith@company.com");

        // Verify all values
        assert person.getId() == 1001 : "ID should be 1001";
        assert "Jane".equals(person.getFirstName()) : "First name should be 'Jane'";
        assert "Smith".equals(person.getLastName()) : "Last name should be 'Smith'";
        assert "jane.smith@company.com".equals(person.getEmailAddress()) : "Email should be correct";

        System.out.println("✓ Complete person setup test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== PersonTest Suite ===");

        try {
            testConstructor();
            testIdMethods();
            testFirstNameMethods();
            testLastNameMethods();
            testEmailMethods();
            testCompletePersonSetup();

            System.out.println("\n✅ All PersonTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== PersonTest Suite Complete ===\n");
    }
}