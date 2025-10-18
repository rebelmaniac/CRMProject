package src;

import java.util.Date;

/**
 * Test class for the Task class
 * Tests all functionality including dates, hours tracking, and note management
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class TaskTest {

    /**
     * Tests the constructor and default values
     */
    public static void testConstructor() {
        System.out.println("Testing Task Constructor...");
        Task task = new Task();

        // Test default values
        assert task.getTitle() == null : "Default title should be null";
        assert task.getStartDate() == null : "Default start date should be null";
        assert task.getEndDate() == null : "Default end date should be null";
        assert task.getExpectedHours() == 0.0 : "Default expected hours should be 0.0";
        assert task.getWorkedHours() == 0.0 : "Default worked hours should be 0.0";

        // Test ArrayList initialization
        assert task.getNotes() != null : "Notes list should be initialized";
        assert task.getNotes().size() == 0 : "Notes list should be empty";

        System.out.println("✓ Constructor test passed");
    }

    /**
     * Tests title getter and setter methods
     */
    public static void testTitleMethods() {
        System.out.println("Testing title methods...");
        Task task = new Task();

        // Test setting and getting title
        task.setTitle("Database Schema Design");
        assert "Database Schema Design".equals(task.getTitle()) : "Title should be 'Database Schema Design'";

        // Test empty string
        task.setTitle("");
        assert "".equals(task.getTitle()) : "Should accept empty string";

        // Test null
        task.setTitle(null);
        assert task.getTitle() == null : "Should accept null";

        // Test long title
        String longTitle = "Very Long Task Title That Exceeds Normal Length To Test String Handling";
        task.setTitle(longTitle);
        assert longTitle.equals(task.getTitle()) : "Should handle long titles";

        System.out.println("✓ Title methods test passed");
    }

    /**
     * Tests date methods
     */
    public static void testDateMethods() {
        System.out.println("Testing date methods...");
        Task task = new Task();

        Date startDate = new Date();
        Date endDate = new Date(startDate.getTime() + (2L * 24 * 60 * 60 * 1000)); // 2 days later

        // Test start date
        task.setStartDate(startDate);
        assert task.getStartDate().equals(startDate) : "Start date should match";

        // Test end date
        task.setEndDate(endDate);
        assert task.getEndDate().equals(endDate) : "End date should match";

        // Test null dates
        task.setStartDate(null);
        assert task.getStartDate() == null : "Should accept null start date";

        task.setEndDate(null);
        assert task.getEndDate() == null : "Should accept null end date";

        // Test same start and end date
        Date sameDate = new Date();
        task.setStartDate(sameDate);
        task.setEndDate(sameDate);
        assert task.getStartDate().equals(task.getEndDate()) : "Start and end dates can be the same";

        System.out.println("✓ Date methods test passed");
    }

    /**
     * Tests expected hours methods
     */
    public static void testExpectedHoursMethods() {
        System.out.println("Testing expected hours methods...");
        Task task = new Task();

        // Test setting positive hours
        task.setExpectedHours(8.0);
        assert task.getExpectedHours() == 8.0 : "Expected hours should be 8.0";

        // Test fractional hours
        task.setExpectedHours(4.5);
        assert task.getExpectedHours() == 4.5 : "Expected hours should be 4.5";

        // Test zero hours
        task.setExpectedHours(0.0);
        assert task.getExpectedHours() == 0.0 : "Expected hours should be 0.0";

        // Test large number
        task.setExpectedHours(100.75);
        assert task.getExpectedHours() == 100.75 : "Expected hours should be 100.75";

        // Test negative hours (edge case)
        task.setExpectedHours(-1.0);
        assert task.getExpectedHours() == -1.0 : "Should accept negative hours";

        System.out.println("✓ Expected hours methods test passed");
    }

    /**
     * Tests worked hours methods
     */
    public static void testWorkedHoursMethods() {
        System.out.println("Testing worked hours methods...");
        Task task = new Task();

        // Test setting positive hours
        task.setWorkedHours(6.0);
        assert task.getWorkedHours() == 6.0 : "Worked hours should be 6.0";

        // Test fractional hours
        task.setWorkedHours(2.25);
        assert task.getWorkedHours() == 2.25 : "Worked hours should be 2.25";

        // Test zero hours
        task.setWorkedHours(0.0);
        assert task.getWorkedHours() == 0.0 : "Worked hours should be 0.0";

        // Test precise decimal
        task.setWorkedHours(3.33);
        assert Math.abs(task.getWorkedHours() - 3.33) < 0.001 : "Worked hours should be approximately 3.33";

        System.out.println("✓ Worked hours methods test passed");
    }

    /**
     * Tests note management methods
     */
    public static void testNoteMethods() {
        System.out.println("Testing note methods...");
        Task task = new Task();

        // Create test notes
        Note note1 = new Note();
        note1.updateNote("Initial task setup completed");

        Note note2 = new Note();
        note2.updateNote("Encountered database connection issue");

        Note note3 = new Note();
        note3.updateNote("Issue resolved, proceeding with development");

        // Test adding notes
        task.addNote(note1);
        assert task.getNotes().size() == 1 : "Should have 1 note";
        assert task.getNotes().contains(note1) : "Should contain note1";

        task.addNote(note2);
        assert task.getNotes().size() == 2 : "Should have 2 notes";

        task.addNote(note3);
        assert task.getNotes().size() == 3 : "Should have 3 notes";

        // Test removing notes
        task.removeNote(note2);
        assert task.getNotes().size() == 2 : "Should have 2 notes after removal";
        assert !task.getNotes().contains(note2) : "Should not contain removed note";
        assert task.getNotes().contains(note1) : "Should still contain note1";
        assert task.getNotes().contains(note3) : "Should still contain note3";

        // Test removing non-existent note
        Note nonExistentNote = new Note();
        nonExistentNote.updateNote("This note was never added");
        task.removeNote(nonExistentNote);
        assert task.getNotes().size() == 2 : "Size should remain 2 after removing non-existent note";

        System.out.println("✓ Note methods test passed");
    }

    /**
     * Tests task progress tracking scenario
     */
    public static void testTaskProgressScenario() {
        System.out.println("Testing task progress scenario...");
        Task task = new Task();

        // Set up task
        task.setTitle("User Authentication Module");
        task.setExpectedHours(16.0);

        Date startDate = new Date();
        task.setStartDate(startDate);

        // Add initial note
        Note startNote = new Note();
        startNote.updateNote("Started authentication module development");
        task.addNote(startNote);

        // Simulate daily progress
        // Day 1: 4 hours
        task.setWorkedHours(4.0);
        Note day1Note = new Note();
        day1Note.updateNote("Completed login form UI");
        task.addNote(day1Note);

        // Day 2: Additional 6 hours (total 10)
        task.setWorkedHours(10.0);
        Note day2Note = new Note();
        day2Note.updateNote("Implemented password validation");
        task.addNote(day2Note);

        // Day 3: Additional 8 hours (total 18, over estimate)
        task.setWorkedHours(18.0);
        Note day3Note = new Note();
        day3Note.updateNote("Added two-factor authentication - took longer than expected");
        task.addNote(day3Note);

        // Complete task
        Date endDate = new Date(startDate.getTime() + (3L * 24 * 60 * 60 * 1000)); // 3 days later
        task.setEndDate(endDate);

        Note completionNote = new Note();
        completionNote.updateNote("Task completed successfully");
        task.addNote(completionNote);

        // Verify final state
        assert "User Authentication Module".equals(task.getTitle()) : "Title should be correct";
        assert task.getExpectedHours() == 16.0 : "Expected hours should remain 16.0";
        assert task.getWorkedHours() == 18.0 : "Worked hours should be 18.0";
        assert task.getNotes().size() == 5 : "Should have 5 notes total";
        assert task.getStartDate() != null : "Should have start date";
        assert task.getEndDate() != null : "Should have end date";

        // Verify task went over estimate
        assert task.getWorkedHours() > task.getExpectedHours() : "Task went over estimated hours";

        System.out.println("✓ Task progress scenario test passed");
    }

    /**
     * Tests task comparison scenarios
     */
    public static void testTaskComparison() {
        System.out.println("Testing task comparison scenarios...");

        // Create tasks with different characteristics
        Task quickTask = new Task();
        quickTask.setTitle("Quick Bug Fix");
        quickTask.setExpectedHours(2.0);
        quickTask.setWorkedHours(1.5);

        Task longTask = new Task();
        longTask.setTitle("Complete System Refactor");
        longTask.setExpectedHours(80.0);
        longTask.setWorkedHours(95.0);

        Task perfectTask = new Task();
        perfectTask.setTitle("API Documentation");
        perfectTask.setExpectedHours(12.0);
        perfectTask.setWorkedHours(12.0);

        // Verify task characteristics
        assert quickTask.getWorkedHours() < quickTask.getExpectedHours() : "Quick task finished under estimate";
        assert longTask.getWorkedHours() > longTask.getExpectedHours() : "Long task went over estimate";
        assert perfectTask.getWorkedHours() == perfectTask.getExpectedHours() : "Perfect task matched estimate exactly";

        // Test efficiency calculations (hours worked vs expected)
        double quickEfficiency = quickTask.getWorkedHours() / quickTask.getExpectedHours();
        double longEfficiency = longTask.getWorkedHours() / longTask.getExpectedHours();
        double perfectEfficiency = perfectTask.getWorkedHours() / perfectTask.getExpectedHours();

        assert quickEfficiency < 1.0 : "Quick task should be under 100% of estimate";
        assert longEfficiency > 1.0 : "Long task should be over 100% of estimate";
        assert perfectEfficiency == 1.0 : "Perfect task should be exactly 100% of estimate";

        System.out.println("✓ Task comparison scenarios test passed");
    }

    /**
     * Tests edge cases and boundary conditions
     */
    public static void testEdgeCases() {
        System.out.println("Testing edge cases...");
        Task task = new Task();

        // Test very small hours
        task.setExpectedHours(0.1);
        task.setWorkedHours(0.05);
        assert task.getExpectedHours() == 0.1 : "Should handle small expected hours";
        assert task.getWorkedHours() == 0.05 : "Should handle small worked hours";

        // Test very large hours
        task.setExpectedHours(1000.0);
        task.setWorkedHours(999.99);
        assert task.getExpectedHours() == 1000.0 : "Should handle large expected hours";
        assert task.getWorkedHours() == 999.99 : "Should handle large worked hours";

        // Test date edge cases
        Date veryOldDate = new Date(0); // January 1, 1970
        Date futureDate = new Date(Long.MAX_VALUE / 2); // Far future date

        task.setStartDate(veryOldDate);
        task.setEndDate(futureDate);
        assert task.getStartDate().equals(veryOldDate) : "Should handle old dates";
        assert task.getEndDate().equals(futureDate) : "Should handle future dates";

        System.out.println("✓ Edge cases test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== TaskTest Suite ===");

        try {
            testConstructor();
            testTitleMethods();
            testDateMethods();
            testExpectedHoursMethods();
            testWorkedHoursMethods();
            testNoteMethods();
            testTaskProgressScenario();
            testTaskComparison();
            testEdgeCases();

            System.out.println("\n✅ All TaskTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== TaskTest Suite Complete ===\n");
    }
}