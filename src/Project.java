import java.util.ArrayList;
import java.util.Date;
import java.io.Serializable;

public class Project implements Serializable {
  private static final long serialVersionUID = 1L;
  protected int id;
  protected ArrayList<Client> clients;
  protected String projectName;
  protected String status;
  protected Date startDate;
  protected Date endDate;
  protected double totalHours;
  protected double paidHours;
  protected double percentageCompleted;
  protected ArrayList<Note> notes;

  // Constructor
  public Project() {
    this.clients = new ArrayList<>();
    this.notes = new ArrayList<>();
    this.totalHours = 0.0;
    this.paidHours = 0.0;
    this.percentageCompleted = 0.0;
  }

  // Constructor with parameters
  public Project(int id, String projectName, String status) {
    this();
    setId(id); // Use setter to enforce validation
    this.projectName = projectName;
    this.status = status;
  }

  // Note methods
  public ArrayList<Note> getNotes() {
    return notes;
  }

  public void addNote(Note note) {
    this.notes.add(note);
  }

  public void removeNote(Note note) {
    this.notes.remove(note);
  }

  // ID methods
  public int getId() {
    return id;
  }

  /**
   * Sets the unique identifier for this project.
   * 
   * @param id the project's ID to set (must be non-negative)
   * @throws IllegalArgumentException if id is negative
   */
  public void setId(int id) {
    if (id < 0) {
      throw new IllegalArgumentException("Project ID cannot be negative. Provided ID: " + id);
    }
    this.id = id;
  }

  // Date methods
  public Date getStartDate() {
    return startDate;
  }

  public void setStartDate(Date startDate) {
    this.startDate = startDate;
  }

  public Date getEndDate() {
    return endDate;
  }

  public void setEndDate(Date endDate) {
    this.endDate = endDate;
  }

  // Status methods
  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  // Client methods
  public ArrayList<Client> getClients() {
    return clients;
  }

  public void addClient(Client client) {
    this.clients.add(client);
  }

  public void removeClient(Client client) {
    this.clients.remove(client);
  }

  // Project name methods
  public String getProjectName() {
    return projectName;
  }

  public void setProjectName(String projectName) {
    this.projectName = projectName;
  }

  // Total hours methods
  public double getTotalHours() {
    return totalHours;
  }

  public void addTotalHours(double hours) {
    this.totalHours += hours;
    calculateCompleted();
  }

  public void subtractTotalHours(double hours) {
    this.totalHours -= hours;
    calculateCompleted();
  }

  public void setTotalHours(double hours) {
    this.totalHours = hours;
    calculateCompleted();
  }

  // Paid hours methods
  public double getPaidHours() {
    return paidHours;
  }

  public void addPaidHours(double hours) {
    this.paidHours += hours;
    calculateCompleted();
  }

  public void subtractPaidHours(double hours) {
    this.paidHours -= hours;
    calculateCompleted();
  }

  public void setPaidHours(double hours) {
    this.paidHours = hours;
    calculateCompleted();
  }

  // Percentage completed methods
  public double getPercentageCompleted() {
    return percentageCompleted;
  }

  public void calculateCompleted() {
    if (totalHours > 0) {
      this.percentageCompleted = (paidHours / totalHours) * 100.0;
    } else {
      this.percentageCompleted = 0.0;
    }
  }
}