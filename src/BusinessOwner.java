import java.util.ArrayList;
import java.io.Serializable;

/**
 * Represents a business owner in the CRM system.
 * Extends Person class and manages projects and invoices.
 * Responsible for overseeing multiple projects and tracking financial
 * information.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class BusinessOwner extends Person implements Serializable {
    private static final long serialVersionUID = 1L;
    /** List of all projects managed by this business owner */
    protected ArrayList<Project> projects;

    /** List of all invoices (both paid and pending) */
    protected ArrayList<Invoice> totalInvoices;

    /** List of invoices that have been paid */
    protected ArrayList<Invoice> paidInvoices;

    /** List of invoices that are still pending payment */
    protected ArrayList<Invoice> pendingInvoices;

    /**
     * Default constructor that initializes all ArrayList fields.
     * Creates empty lists for projects and invoice management.
     */
    public BusinessOwner() {
        this.projects = new ArrayList<>();
        this.totalInvoices = new ArrayList<>();
        this.paidInvoices = new ArrayList<>();
        this.pendingInvoices = new ArrayList<>();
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

    public void removeTotalInvoice(Invoice invoice) {
        totalInvoices.remove(invoice);
    }

    public void addTotalInvoice(Invoice invoice) {
        totalInvoices.add(invoice);
    }

    public ArrayList<Invoice> getTotalInvoices() {
        return totalInvoices;
    }
}