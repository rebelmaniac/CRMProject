import java.util.ArrayList;
import java.io.Serializable;

/**
 * Represents a client in the CRM system.
 * Extends Person class and includes billing information and project assignments.
 * Tracks hourly rates, hours worked, and associated invoices.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class Client extends Person implements Serializable {
    private static final long serialVersionUID = 1L;
    /** The client's company name */
    protected String companyName;

    /** The client's business address */
    protected String address;

    /** Client status: Active, Prospect, or Former */
    protected String clientStatus;

    /** The client's hourly billing rate */
    protected double hourlyRate;

    /** Total hours worked by this client */
    protected double hoursWorked;

    /** List of projects this client is assigned to */
    protected ArrayList<Project> projects;

    /** List of invoices that have been paid by this client */
    protected ArrayList<Invoice> paidInvoices;

    /** List of invoices pending payment from this client */
    protected ArrayList<Invoice> pendingInvoices;

    /**
     * Default constructor that initializes all ArrayList fields.
     * Sets hourly rate and hours worked to 0.0 by default.
     */
    public Client() {
        this.projects = new ArrayList<>();
        this.paidInvoices = new ArrayList<>();
        this.pendingInvoices = new ArrayList<>();
        this.clientStatus = "Prospect"; // Default status
    }

    public void removePaidInvoice(Invoice invoice) {
        paidInvoices.remove(invoice);
    }

    public ArrayList<Invoice> getPaidInvoice() {
        return paidInvoices;
    }

    public void addPaidInvoice(Invoice invoice) {
        paidInvoices.add(invoice);
    }

    public void removePendingInvoice(Invoice invoice) {
        pendingInvoices.remove(invoice);
    }

    public ArrayList<Invoice> getPendingInvoice() {
        return pendingInvoices;
    }

    public void addPendingInvoice(Invoice invoice) {
        pendingInvoices.add(invoice);
    }

    public void removeProject(Project project) {
        projects.remove(project);
    }

    public void addProject(Project project) {
        projects.add(project);
    }

    public ArrayList<Project> getProjects() {
        return projects;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hours) {
        this.hourlyRate = hours;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hours) {
        this.hoursWorked = hours;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getClientStatus() {
        return clientStatus;
    }

    public void setClientStatus(String clientStatus) {
        this.clientStatus = clientStatus;
    }
}