package ui;

import model.Booking;
import model.Hotel;

import java.util.List;

/**
 * Handles presentation and formatted terminal display for the system.
 */
public class ConsoleUI {

    public static void printBanner() {
        System.out.println("""
        ========================================================================
           _   _       _       _   __  __                                   _   
          | | | | ___ | |_ ___| | |  \\/  | __ _ _ __   __ _  __ _  ___ _ __ | |_ 
          | |_| |/ _ \\| __/ _ \\ | | |\\/| |/ _` | '_ \\ / _` |/ _` |/ _ \\ '_ \\| __|
          |  _  | (_) | ||  __/ | | |  | | (_| | | | | (_| | (_| |  __/ | | | |_ 
          |_| |_|\\___/ \\__\\___|_| |_|  |_|\\__,_|_| |_|\\__,_|\\__, |\\___|_| |_|\\__|
                                                            |___/                
                       Enterprise Hotel Management System v2.0                  
        ========================================================================""");
    }

    public static void printMainMenu() {
        System.out.println("""
        
        [MAIN MENU]
          1. Hotel Management (Add, Remove, View, Search)
          2. Guest Check-in & Reservations
          3. Guest Check-out & Billing
          4. View Active Guests & Bookings
          5. System Analytics & Revenue Report
          6. Save Data to CSV
          0. Exit System
        """);
    }

    public static void printHotelTable(List<Hotel> hotels) {
        if (hotels.isEmpty()) {
            System.out.println("  [i] No hotel properties registered.");
            return;
        }

        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("| %-9s | %-24s | %-14s | %-10s | %-10s | %-8s |%n",
                "ID", "Hotel Name", "City", "Total Rms", "Avail Rms", "Rate ($)");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Hotel h : hotels) {
            System.out.printf("| %-9s | %-24s | %-14s | %-10d | %-10d | $%-7.2f |%n",
                    h.getId(), truncate(h.getName(), 24), truncate(h.getCity(), 14),
                    h.getTotalRooms(), h.getAvailableRooms(), h.getBaseRoomRate());
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    public static void printBookingTable(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            System.out.println("  [i] No active bookings found.");
            return;
        }

        System.out.println("----------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-10s | %-18s | %-18s | %-14s | %-6s | %-9s | %-10s |%n",
                "Booking ID", "Guest Name", "Hotel", "Room Tier", "Nights", "Total ($)", "Status");
        System.out.println("----------------------------------------------------------------------------------------------------------");
        for (Booking b : bookings) {
            System.out.printf("| %-10s | %-18s | %-18s | %-14s | %-6d | $%-8.2f | %-10s |%n",
                    b.getBookingId(), truncate(b.getGuest().getName(), 18),
                    truncate(b.getHotel().getName(), 18), truncate(b.getRoomType().getDisplayName(), 14),
                    b.getNumberOfDays(), b.getFinalTotal(), b.getPaymentStatus().getLabel());
        }
        System.out.println("----------------------------------------------------------------------------------------------------------");
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 2) + "..";
    }
}
