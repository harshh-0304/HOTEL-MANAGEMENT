package model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a registered guest profile in the system.
 */
public class Guest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String guestId;
    private String name;
    private String contactNumber;
    private String email;
    private String idProofType;
    private String idProofNumber;

    public Guest(String guestId, String name, String contactNumber, String email, String idProofType, String idProofNumber) {
        this.guestId = guestId;
        this.name = name;
        this.contactNumber = contactNumber;
        this.email = email;
        this.idProofType = idProofType;
        this.idProofNumber = idProofNumber;
    }

    public Guest(String name, String contactNumber) {
        this("GST-" + System.currentTimeMillis() % 100000, name, contactNumber, "guest@hotel.com", "National ID", "N/A");
    }

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIdProofType() { return idProofType; }
    public void setIdProofType(String idProofType) { this.idProofType = idProofType; }

    public String getIdProofNumber() { return idProofNumber; }
    public void setIdProofNumber(String idProofNumber) { this.idProofNumber = idProofNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Guest guest = (Guest) o;
        return Objects.equals(contactNumber, guest.contactNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contactNumber);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Phone: %s | Email: %s", guestId, name, contactNumber, email);
    }
}
