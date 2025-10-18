import java.util.ArrayList;
import java.util.Date;
import java.io.Serializable;

/**
 * Represents a task within the CRM system.
 * Tasks are the smallest unit of work and can be assigned to invoices.
 * Tracks estimated vs actual hours and maintains notes for progress tracking.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    /** Descriptive title of the task */
    protected String title;

    /** Date when the task was started */
    protected Date startDate;

    /** Date when the task was completed */
    protected Date endDate;

    /** Estimated hours required to complete this task */
    protected double expectedHours;

    /** Actual hours worked on this task */
    protected double workedHours;

    /** List of notes documenting progress and issues */
    protected ArrayList<Note> notes;

    /**
     * Default constructor that initializes the notes list.
     * All other fields are set to their default values.
     */
    public Task() {
        this.notes = new ArrayList<>();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public ArrayList<Note> getNotes() {
        return notes;
    }

    public void removeNote(Note note) {
        notes.remove(note);
    }

    public void addNote(Note note) {
        notes.add(note);
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public double getWorkedHours() {
        return workedHours;
    }

    public void setWorkedHours(double hours) {
        this.workedHours = hours;
    }

    public double getExpectedHours() {
        return expectedHours;
    }

    public void setExpectedHours(double hours) {
        this.expectedHours = hours;
    }
}