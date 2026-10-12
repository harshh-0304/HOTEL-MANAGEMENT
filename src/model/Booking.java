package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents a reservation transaction linking a Guest, Hotel, Room Type, and Billing status.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String bookingId;
    private Guest guest;
    private Hotel hotel;
    private RoomType roomType;
    private int numberOfRooms;
    private int numberOfDays;
    private LocalDate checkInDate;
    private double baseAmount;
    private double taxAmount;
    private double discountAmount;
    private double finalTotal;
    private PaymentStatus paymentStatus;
    private boolean checkedOut;

    public Booking(String bookingId, Guest guest, Hotel hotel, RoomType roomType,
                   int numberOfRooms, int numberOfDays, LocalDate checkInDate) {
        if (numberOfRooms <= 0 || numberOfDays <= 0) {
            throw new IllegalArgumentException("Rooms and duration must be positive values.");
        }
        this.bookingId = bookingId;
        this.guest = guest;
        this.hotel = hotel;
        this.roomType = roomType;
        this.numberOfRooms = numberOfRooms;
        this.numberOfDays = numberOfDays;
        this.checkInDate = checkInDate;
        this.paymentStatus = PaymentStatus.PENDING;
        this.checkedOut = false;

        calculateBill(0.12, 0.0); // Default 12% tax, 0 discount
    }

    public void calculateBill(double taxRate, double discountPercent) {
        double nightlyRate = roomType.calculateRate(hotel.getBaseRoomRate());
        this.baseAmount = nightlyRate * numberOfRooms * numberOfDays;
        this.discountAmount = baseAmount * (discountPercent / 100.0);
        double subtotal = baseAmount - discountAmount;
        this.taxAmount = subtotal * taxRate;
        this.finalTotal = subtotal + taxAmount;
    }

    public void markAsCheckedOut() {
        this.checkedOut = true;
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public Guest getGuest() { return guest; }
    public Hotel getHotel() { return hotel; }
    public RoomType getRoomType() { return roomType; }
    public int getNumberOfRooms() { return numberOfRooms; }
    public int getNumberOfDays() { return numberOfDays; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkInDate.plusDays(numberOfDays); }
    public double getBaseAmount() { return baseAmount; }
    public double getTaxAmount() { return taxAmount; }
    public double getDiscountAmount() { return discountAmount; }
    public double getFinalTotal() { return finalTotal; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public boolean isCheckedOut() { return checkedOut; }

    @Override
    public String toString() {
        return String.format("[%s] Guest: %s | Hotel: %s (%s) | %d room(s) x %d day(s) | Total: $%.2f [%s] %s",
                bookingId, guest.getName(), hotel.getName(), roomType.getDisplayName(),
                numberOfRooms, numberOfDays, finalTotal, paymentStatus.getLabel(),
                checkedOut ? "(Checked Out)" : "(Active)");
    }
}
