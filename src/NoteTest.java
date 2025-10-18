package src;

/**
 * Test class for the Note class
 * Tests all functionality including note creation, updating, and retrieval
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class NoteTest {

    /**
     * Tests the constructor and default values
     */
    public static void testConstructor() {
        System.out.println("Testing Note Constructor...");
        Note note = new Note();

        // Test default value
        assert note.getNote() == null : "Default note info should be null";

        System.out.println("✓ Constructor test passed");
    }

    /**
     * Tests the updateNote method with various inputs
     */
    public static void testUpdateNote() {
        System.out.println("Testing updateNote method...");
        Note note = new Note();

        // Test setting normal note
        note.updateNote("This is a test note");
        assert "This is a test note".equals(note.getNote()) : "Note should be 'This is a test note'";

        // Test updating with different content
        note.updateNote("Updated note content");
        assert "Updated note content".equals(note.getNote()) : "Note should be updated to 'Updated note content'";

        // Test empty string
        note.updateNote("");
        assert "".equals(note.getNote()) : "Should accept empty string";

        // Test null
        note.updateNote(null);
        assert note.getNote() == null : "Should accept null";

        System.out.println("✓ updateNote method test passed");
    }

    /**
     * Tests the getNote method
     */
    public static void testGetNote() {
        System.out.println("Testing getNote method...");
        Note note = new Note();

        // Test getting null (default state)
        assert note.getNote() == null : "Should return null initially";

        // Test getting after setting
        note.updateNote("Sample note content");
        assert "Sample note content".equals(note.getNote()) : "Should return the set note content";

        // Test getting after multiple updates
        note.updateNote("First update");
        note.updateNote("Second update");
        note.updateNote("Final update");
        assert "Final update".equals(note.getNote()) : "Should return the most recent update";

        System.out.println("✓ getNote method test passed");
    }

    /**
     * Tests note content with special characters and formatting
     */
    public static void testSpecialCharacters() {
        System.out.println("Testing special characters...");
        Note note = new Note();

        // Test with special characters
        String specialNote = "Note with special chars: !@#$%^&*()_+-=[]{}|;':\",./<>?";
        note.updateNote(specialNote);
        assert specialNote.equals(note.getNote()) : "Should handle special characters";

        // Test with line breaks and formatting
        String multiLineNote = "Line 1\nLine 2\nLine 3";
        note.updateNote(multiLineNote);
        assert multiLineNote.equals(note.getNote()) : "Should handle multiline content";

        // Test with tabs and spaces
        String spacedNote = "\tTabbed content with    multiple spaces";
        note.updateNote(spacedNote);
        assert spacedNote.equals(note.getNote()) : "Should handle tabs and multiple spaces";

        // Test with unicode characters
        String unicodeNote = "Unicode test: é, ñ, 中文, 🚀, ∆";
        note.updateNote(unicodeNote);
        assert unicodeNote.equals(note.getNote()) : "Should handle unicode characters";

        System.out.println("✓ Special characters test passed");
    }

    /**
     * Tests notes with various lengths
     */
    public static void testNoteLengths() {
        System.out.println("Testing note lengths...");
        Note note = new Note();

        // Test very short note
        note.updateNote("Hi");
        assert "Hi".equals(note.getNote()) : "Should handle very short notes";

        // Test single character
        note.updateNote("A");
        assert "A".equals(note.getNote()) : "Should handle single character";

        // Test medium length note
        String mediumNote = "This is a medium length note that contains several words and provides some meaningful content for testing purposes.";
        note.updateNote(mediumNote);
        assert mediumNote.equals(note.getNote()) : "Should handle medium length notes";

        // Test very long note
        StringBuilder longNoteBuilder = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longNoteBuilder.append("This is sentence ").append(i + 1).append(". ");
        }
        String longNote = longNoteBuilder.toString();
        note.updateNote(longNote);
        assert longNote.equals(note.getNote()) : "Should handle very long notes";

        System.out.println("✓ Note lengths test passed");
    }

    /**
     * Tests realistic note usage scenarios
     */
    public static void testRealisticScenarios() {
        System.out.println("Testing realistic scenarios...");

        // Project status note
        Note statusNote = new Note();
        statusNote.updateNote(
                "Project milestone reached: Database schema completed successfully. All tables created and relationships established.");
        assert statusNote.getNote().contains("Project milestone") : "Status note should contain project milestone info";

        // Bug tracking note
        Note bugNote = new Note();
        bugNote.updateNote(
                "BUG-001: Login form validation not working properly. Steps to reproduce: 1) Enter invalid email 2) Click submit 3) No error message displayed. Priority: High");
        assert bugNote.getNote().contains("BUG-001") : "Bug note should contain bug identifier";

        // Meeting notes
        Note meetingNote = new Note();
        meetingNote.updateNote(
                "Meeting with client on 2024-01-15. Discussed new feature requirements: user dashboard, reporting module, and data export functionality. Next meeting scheduled for 2024-01-22.");
        assert meetingNote.getNote().contains("Meeting with client") : "Meeting note should contain meeting info";

        // Time tracking note
        Note timeNote = new Note();
        timeNote.updateNote(
                "Time spent: 4.5 hours on frontend development. Completed user registration form and validation logic. Remaining work: password reset functionality.");
        assert timeNote.getNote().contains("Time spent") : "Time note should contain time tracking info";

        // Technical note
        Note techNote = new Note();
        techNote.updateNote(
                "Technical decision: Chose PostgreSQL over MySQL for better JSON support and advanced indexing capabilities. Will improve query performance for reporting features.");
        assert techNote.getNote().contains("Technical decision") : "Technical note should contain decision info";

        System.out.println("✓ Realistic scenarios test passed");
    }

    /**
     * Tests note lifecycle and updates
     */
    public static void testNoteLifecycle() {
        System.out.println("Testing note lifecycle...");
        Note note = new Note();

        // Initial state
        assert note.getNote() == null : "Note should start as null";

        // Create initial note
        note.updateNote("Initial task analysis completed");
        String firstNote = note.getNote();
        assert "Initial task analysis completed".equals(firstNote) : "First note should be set correctly";

        // Update with progress
        note.updateNote("Development in progress - 50% complete");
        String secondNote = note.getNote();
        assert "Development in progress - 50% complete".equals(secondNote) : "Note should be updated";
        assert !firstNote.equals(secondNote) : "Note should have changed from first version";

        // Add more detail
        note.updateNote("Development in progress - 50% complete. Frontend forms implemented, working on backend API.");
        String thirdNote = note.getNote();
        assert thirdNote.contains("Frontend forms implemented") : "Note should contain detailed information";

        // Final update
        note.updateNote("Task completed successfully. All requirements met and tested.");
        String finalNote = note.getNote();
        assert "Task completed successfully. All requirements met and tested.".equals(finalNote)
                : "Final note should be set correctly";

        // Verify only latest note is stored
        assert !finalNote.equals(firstNote) : "Final note should be different from first note";
        assert !finalNote.equals(secondNote) : "Final note should be different from second note";
        assert !finalNote.equals(thirdNote) : "Final note should be different from third note";

        System.out.println("✓ Note lifecycle test passed");
    }

    /**
     * Tests edge cases and boundary conditions
     */
    public static void testEdgeCases() {
        System.out.println("Testing edge cases...");
        Note note = new Note();

        // Test multiple updates with same content
        note.updateNote("Same content");
        note.updateNote("Same content");
        assert "Same content".equals(note.getNote()) : "Should handle identical updates";

        // Test alternating between content and null
        note.updateNote("Content");
        note.updateNote(null);
        assert note.getNote() == null : "Should handle null after content";
        note.updateNote("Content again");
        assert "Content again".equals(note.getNote()) : "Should handle content after null";

        // Test empty string variations
        note.updateNote("");
        assert "".equals(note.getNote()) : "Should handle empty string";
        note.updateNote("   ");
        assert "   ".equals(note.getNote()) : "Should handle whitespace-only string";

        // Test rapid updates
        for (int i = 0; i < 100; i++) {
            note.updateNote("Update " + i);
        }
        assert "Update 99".equals(note.getNote()) : "Should handle rapid successive updates";

        System.out.println("✓ Edge cases test passed");
    }

    /**
     * Tests note immutability (if applicable)
     */
    public static void testNoteImmutability() {
        System.out.println("Testing note immutability...");
        Note note = new Note();

        String originalContent = "Original content that should not be modified externally";
        note.updateNote(originalContent);

        // Get the note content
        String retrievedContent = note.getNote();
        assert originalContent.equals(retrievedContent) : "Retrieved content should match original";

        // Verify that modifying the returned string doesn't affect the note
        // (This is automatically true for strings in Java due to immutability)
        String modifiedContent = retrievedContent + " - MODIFIED";
        assert !modifiedContent.equals(note.getNote()) : "Original note should be unchanged";
        assert originalContent.equals(note.getNote()) : "Note should still contain original content";

        System.out.println("✓ Note immutability test passed");
    }

    /**
     * Main method to run all tests
     */
    public static void main(String[] args) {
        System.out.println("=== NoteTest Suite ===");

        try {
            testConstructor();
            testUpdateNote();
            testGetNote();
            testSpecialCharacters();
            testNoteLengths();
            testRealisticScenarios();
            testNoteLifecycle();
            testEdgeCases();
            testNoteImmutability();

            System.out.println("\n✅ All NoteTest tests passed successfully!");

        } catch (AssertionError e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during testing: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== NoteTest Suite Complete ===\n");
    }
}