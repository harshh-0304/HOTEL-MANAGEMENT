import model.*;
import service.*;
import storage.DataPersistence;
import ui.ConsoleUI;
import util.InputValidator;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Main application coordinator for Hotel Management System.
 */
public class HotelManagement {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HotelService hotelService = new HotelServiceImpl();
    private static final BookingService bookingService = new BookingServiceImpl();
    private static final String DATA_FILE = "data/hotels.csv";

    public static void main(String[] args) {
        bootstrapSampleData();
        ConsoleUI.printBanner();

        int choice = -1;
        while (choice != 0) {
            ConsoleUI.printMainMenu();
            choice = InputValidator.readInt(scanner, "Enter your selection [0-6]: ", 0, 6);

            switch (choice) {
                case 1 -> handleHotelManagement();
                case 2 -> handleCheckIn();
                case 3 -> handleCheckOut();
                case 4 -> handleViewActiveBookings();
                case 5 -> handleAnalyticsReport();
                case 6 -> handleSaveData();
                case 0 -> System.out.println("\nThank you for using Enterprise Hotel Management System. Goodbye!");
            }
        }
    }

    private static void bootstrapSampleData() {
        try {
            List<Hotel> loaded = DataPersistence.loadHotelsFromCsv(DATA_FILE);
            if (!loaded.isEmpty()) {
                loaded.forEach(hotelService::addHotel);
                return;
            }
        } catch (IOException ignored) {}

        // Fallback sample properties
        hotelService.addHotel(new Hotel("HTL-101", "Grand Palace Resort", "Goa", 45, 120.00));
        hotelService.addHotel(new Hotel("HTL-102", "Skyline Business Hotel", "Mumbai", 60, 95.00));
        hotelService.addHotel(new Hotel("HTL-103", "Heritage Haveli Suites", "Jaipur", 30, 150.00));
        hotelService.addHotel(new Hotel("HTL-104", "Emerald Bay Retreat", "Kochi", 25, 110.00));
    }

    private static void handleHotelManagement() {
        System.out.println("""
        
        [HOTEL MANAGEMENT]
          1. View All Hotels
          2. Add New Hotel Property
          3. Remove Hotel Property
          4. Search Hotels by City / Name
          0. Return to Main Menu
        """);
        int sub = InputValidator.readInt(scanner, "Selection: ", 0, 4);
        switch (sub) {
            case 1 -> ConsoleUI.printHotelTable(hotelService.getAllHotels());
            case 2 -> {
                String id = "HTL-" + (100 + hotelService.getAllHotels().size() + 1);
                String name = InputValidator.readNonEmptyString(scanner, "Hotel Name: ");
                String city = InputValidator.readNonEmptyString(scanner, "City Location: ");
                int rooms = InputValidator.readInt(scanner, "Total Rooms: ", 1, 1000);
                double rate = InputValidator.readDouble(scanner, "Base Nightly Rate ($): ", 10.0);
                if (hotelService.addHotel(new Hotel(id, name, city, rooms, rate))) {
                    System.out.println("  [+] Hotel added successfully!");
                } else {
                    System.out.println("  [!] Hotel with that name already exists.");
                }
            }
            case 3 -> {
                ConsoleUI.printHotelTable(hotelService.getAllHotels());
                String id = InputValidator.readNonEmptyString(scanner, "Enter Hotel ID or Name to remove: ");
                if (hotelService.removeHotel(id)) {
                    System.out.println("  [+] Hotel removed successfully.");
                } else {
                    System.out.println("  [!] Hotel not found.");
                }
            }
            case 4 -> {
                String query = InputValidator.readNonEmptyString(scanner, "Search query (Name or City): ");
                List<Hotel> results = SearchService.searchHotels(hotelService.getAllHotels(), query);
                ConsoleUI.printHotelTable(results);
            }
        }
    }

    private static void handleCheckIn() {
        System.out.println("\n[GUEST RESERVATION & CHECK-IN]");
        List<Hotel> hotels = hotelService.getAllHotels();
        ConsoleUI.printHotelTable(hotels);

        String hotelName = InputValidator.readNonEmptyString(scanner, "Enter Hotel ID or Name: ");
        Optional<Hotel> optHotel = hotelService.findById(hotelName)
                .or(() -> hotelService.findByName(hotelName));

        if (optHotel.isEmpty()) {
            System.out.println("  [!] Selected hotel does not exist.");
            return;
        }

        Hotel hotel = optHotel.get();
        if (hotel.getAvailableRooms() == 0) {
            System.out.println("  [!] Hotel is fully booked.");
            return;
        }

        System.out.println("\nAvailable Room Tiers:");
        RoomType[] types = RoomType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("  %d. %s - $%.2f/night (%s)%n",
                    i + 1, types[i].getDisplayName(),
                    types[i].calculateRate(hotel.getBaseRoomRate()),
                    types[i].getAmenities());
        }
        int typeChoice = InputValidator.readInt(scanner, "Select Room Tier [1-4]: ", 1, 4);
        RoomType selectedTier = types[typeChoice - 1];

        int rooms = InputValidator.readInt(scanner, "Number of Rooms to Reserve: ", 1, hotel.getAvailableRooms());
        int nights = InputValidator.readInt(scanner, "Number of Nights: ", 1, 90);
        LocalDate checkInDate = InputValidator.readDate(scanner, "Check-in Date (YYYY-MM-DD): ");

        String guestName = InputValidator.readNonEmptyString(scanner, "Guest Full Name: ");
        String phone = InputValidator.readPhoneNumber(scanner, "Contact Phone: ");
        String email = InputValidator.readEmail(scanner, "Contact Email: ");

        Guest guest = new Guest("GST-" + (1000 + bookingService.getAllBookings().size() + 1),
                guestName, phone, email, "Passport", "Verified");

        Optional<Booking> optBooking = bookingService.createBooking(guest, hotel, selectedTier, rooms, nights, checkInDate);
        if (optBooking.isPresent()) {
            Booking booking = optBooking.get();
            System.out.print("Promo code (or press Enter to skip): ");
            String promo = scanner.nextLine().trim();
            double discount = BillingService.applyPromoCode(promo);
            if (discount > 0) {
                booking.calculateBill(BillingService.DEFAULT_TAX_RATE, discount);
                System.out.printf("  [+] Promo applied: %.0f%% discount!%n", discount);
            }
            System.out.println(BillingService.generateInvoice(booking));
        } else {
            System.out.println("  [!] Reservation failed. Insufficient inventory.");
        }
    }

    private static void handleCheckOut() {
        System.out.println("\n[GUEST CHECK-OUT & BILL SETTLEMENT]");
        List<Booking> active = bookingService.getActiveBookings();
        ConsoleUI.printBookingTable(active);

        if (active.isEmpty()) return;

        String bookingId = InputValidator.readNonEmptyString(scanner, "Enter Booking ID to check out: ");
        Optional<Booking> opt = bookingService.findById(bookingId);

        if (opt.isEmpty()) {
            System.out.println("  [!] Booking not found.");
            return;
        }

        Booking booking = opt.get();
        if (bookingService.checkOut(bookingId)) {
            System.out.println("  [+] Check-out processed successfully!");
            System.out.println(BillingService.generateInvoice(booking));
        } else {
            System.out.println("  [!] Could not process check-out (already checked out).");
        }
    }

    private static void handleViewActiveBookings() {
        System.out.println("\n[ACTIVE RESERVATIONS]");
        ConsoleUI.printBookingTable(bookingService.getActiveBookings());
    }

    private static void handleAnalyticsReport() {
        System.out.println("\n========================================================");
        System.out.println("           HOTEL MANAGEMENT ANALYTICS REPORT            ");
        System.out.println("========================================================");
        System.out.printf(" Total Properties Registered : %d%n", hotelService.getAllHotels().size());
        System.out.printf(" Total Room Capacity         : %d rooms%n", hotelService.getTotalRooms());
        System.out.printf(" Occupied Rooms              : %d rooms%n", hotelService.getTotalRooms() - hotelService.getAvailableRooms());
        System.out.printf(" Available Rooms             : %d rooms%n", hotelService.getAvailableRooms());
        System.out.printf(" Overall Occupancy Rate      : %.1f%%%n", hotelService.getOverallOccupancy());
        System.out.printf(" Total Reservations Handled  : %d%n", bookingService.getAllBookings().size());
        System.out.printf(" Active Checked-in Guests    : %d%n", bookingService.getActiveGuestCount());
        System.out.printf(" Cumulative System Revenue   : $%.2f%n", bookingService.getTotalRevenue());
        System.out.println("========================================================");
    }

    private static void handleSaveData() {
        try {
            DataPersistence.saveHotelsToCsv(hotelService.getAllHotels(), DATA_FILE);
            System.out.printf("  [+] Successfully saved %d hotels to %s%n", hotelService.getAllHotels().size(), DATA_FILE);
        } catch (IOException e) {
            System.out.println("  [!] Error writing data: " + e.getMessage());
        }
    }
}
