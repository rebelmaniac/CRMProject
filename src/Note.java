import java.io.Serializable;

/**
 * Represents a note in the CRM system.
 * Notes can be attached to projects and tasks for documentation purposes.
 * Provides a simple way to store and retrieve textual information.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class Note implements Serializable {
    private static final long serialVersionUID = 1L;
    /** The textual content of the note */
    protected String info;

    /**
     * Gets the content of this note.
     * 
     * @return the note's textual content
     */
    public String getNote() {
        return info;
    }

    /**
     * Updates the content of this note.
     * 
     * @param note the new content for the note
     */
    public void updateNote(String note) {
        this.info = note;
    }
}