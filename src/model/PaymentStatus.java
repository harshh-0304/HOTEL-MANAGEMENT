package model;

/**
 * Payment lifecycle states for a booking.
 */
public enum PaymentStatus {
    PENDING("Payment Pending"),
    PAID("Paid in Full"),
    PARTIAL("Partially Paid"),
    REFUNDED("Refunded / Cancelled");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
