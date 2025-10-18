import java.util.ArrayList;
import java.util.Date;
import java.io.Serializable;

/**
 * Represents an invoice in the CRM system.
 * Contains tasks, dates, status, and calculates total worked hours.
 * Links to a specific project and tracks billing information.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;
    /** Unique identifier for this invoice */
    protected int id;

    /** ID of the project this invoice belongs to */
    protected int projectId;

    /** List of tasks included in this invoice */
    protected ArrayList<Task> tasks;

    /** Total hours worked across all tasks in this invoice */
    protected double workedHours;

    /** Start date for the billing period */
    protected Date startDate;

    /** End date for the billing period */
    protected Date endDate;

    /** Current status of the invoice (Draft, Pending, Sent, Paid, etc.) */
    protected String status;

    /**
     * Default constructor that initializes the tasks list.
     * All other fields are set to their default values.
     */
    public Invoice() {
        this.tasks = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public int getProjectId() {
        return projectId;
    }

    public ArrayList<Task> getTasks() {
        return tasks;
    }

    public void addTask(Task task) {
        tasks.add(task);
    }

    public void removeTask(Task task) {
        tasks.remove(task);
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Sets the unique identifier for this invoice.
     * 
     * @param id the invoice's ID to set (must be non-negative)
     * @throws IllegalArgumentException if id is negative
     */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Invoice ID cannot be negative. Provided ID: " + id);
        }
        this.id = id;
    }

    /**
     * Sets the project ID that this invoice belongs to.
     * 
     * @param projectId the project's ID to set (must be non-negative)
     * @throws IllegalArgumentException if projectId is negative
     */
    public void setProjectId(int projectId) {
        if (projectId < 0) {
            throw new IllegalArgumentException("Project ID cannot be negative. Provided ID: " + projectId);
        }
        this.projectId = projectId;
    }

    public double getWorkedHours() {
        return workedHours;
    }

    public double calculateWorkedHours() {
        double totalHours = 0.0;
        for (Task task : tasks) {
            totalHours += task.getWorkedHours();
        }
        this.workedHours = totalHours;
        return totalHours;
    }
}