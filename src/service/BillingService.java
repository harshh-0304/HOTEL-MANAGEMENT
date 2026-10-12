package service;

import model.Booking;

/**
 * Handles tax, discount codes, and invoice generation.
 */
public class BillingService {
    public static final double DEFAULT_TAX_RATE = 0.12; // 12% Hospitality Tax

    public static double applyPromoCode(String promoCode) {
        if (promoCode == null) return 0.0;
        return switch (promoCode.trim().toUpperCase()) {
            case "WELCOME10" -> 10.0;
            case "VIP20" -> 20.0;
            case "LONGSTAY15" -> 15.0;
            default -> 0.0;
        };
    }

    public static String generateInvoice(Booking booking) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======================================================\n");
        sb.append("                 HOTEL INVOICE / RECEIPT              \n");
        sb.append("======================================================\n");
        sb.append(String.format(" Booking ID    : %s%n", booking.getBookingId()));
        sb.append(String.format(" Hotel Name    : %s (%s)%n", booking.getHotel().getName(), booking.getHotel().getCity()));
        sb.append(String.format(" Guest Name    : %s%n", booking.getGuest().getName()));
        sb.append(String.format(" Contact Phone : %s%n", booking.getGuest().getContactNumber()));
        sb.append(String.format(" Room Type     : %s%n", booking.getRoomType().getDisplayName()));
        sb.append(String.format(" Check-in Date : %s%n", booking.getCheckInDate()));
        sb.append(String.format(" Check-out Date: %s (%d nights)%n", booking.getCheckOutDate(), booking.getNumberOfDays()));
        sb.append(String.format(" Rooms Booked  : %d room(s)%n", booking.getNumberOfRooms()));
        sb.append("------------------------------------------------------\n");
        sb.append(String.format(" Base Amount   : $%.2f%n", booking.getBaseAmount()));
        if (booking.getDiscountAmount() > 0) {
            sb.append(String.format(" Discount      : -$%.2f%n", booking.getDiscountAmount()));
        }
        sb.append(String.format(" Tax (12%%)     : +$%.2f%n", booking.getTaxAmount()));
        sb.append("------------------------------------------------------\n");
        sb.append(String.format(" FINAL TOTAL   : $%.2f%n", booking.getFinalTotal()));
        sb.append(String.format(" Payment Status: %s%n", booking.getPaymentStatus().getLabel()));
        sb.append("======================================================\n");
        return sb.toString();
    }
}
