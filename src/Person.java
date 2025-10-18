import java.io.Serializable;

/**
 * Base class representing a person in the CRM system.
 * This class serves as the parent class for BusinessOwner and Client classes.
 * Contains basic personal information that is common to all people in the
 * system.
 *
 * @author CRM Development Team
 * @version 1.0
 */
public class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    /** Unique identifier for the person */
    protected int id;

    /** Person's first name */
    protected String firstName;

    /** Person's last name */
    protected String lastName;

    /** Person's email address for communication */
    protected String emailAddress;

    /**
     * Gets the unique identifier for this person.
     * 
     * @return the person's ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier for this person.
     * 
     * @param id the person's ID to set (must be non-negative)
     * @throws IllegalArgumentException if id is negative
     */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID cannot be negative. Provided ID: " + id);
        }
        this.id = id;
    }

    /**
     * Gets the person's first name.
     * 
     * @return the person's first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the person's first name.
     * 
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the person's last name.
     * 
     * @return the person's last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the person's last name.
     * 
     * @param lastName the last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the person's email address.
     * 
     * @return the person's email address
     */
    public String getEmailAddress() {
        return emailAddress;
    }

    /**
     * Sets the person's email address.
     * 
     * @param emailAddress the email address to set
     */
    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }
}