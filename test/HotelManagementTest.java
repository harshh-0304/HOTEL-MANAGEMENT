package test;

import model.*;
import service.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Self-contained unit and integration test runner for Hotel Management System.
 */
public class HotelManagementTest {

    public static void main(String[] args) {
        System.out.println("Running Hotel Management System Test Suite...\n");
        int passed = 0;
        int failed = 0;

        try { testHotelRoomAllocation(); passed++; System.out.println("  ✓ testHotelRoomAllocation passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testHotelRoomAllocation failed: " + e.getMessage()); }

        try { testRoomTypeMultiplier(); passed++; System.out.println("  ✓ testRoomTypeMultiplier passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testRoomTypeMultiplier failed: " + e.getMessage()); }

        try { testBookingLifecycle(); passed++; System.out.println("  ✓ testBookingLifecycle passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testBookingLifecycle failed: " + e.getMessage()); }

        try { testBillingAndPromoCode(); passed++; System.out.println("  ✓ testBillingAndPromoCode passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testBillingAndPromoCode failed: " + e.getMessage()); }

        try { testGuestModel(); passed++; System.out.println("  ✓ testGuestModel passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testGuestModel failed: " + e.getMessage()); }

        try { testHotelService(); passed++; System.out.println("  ✓ testHotelService passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testHotelService failed: " + e.getMessage()); }

        try { testBillingInvoice(); passed++; System.out.println("  ✓ testBillingInvoice passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testBillingInvoice failed: " + e.getMessage()); }

        try { testInputValidator(); passed++; System.out.println("  ✓ testInputValidator passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testInputValidator failed: " + e.getMessage()); }

        try { testSearchService(); passed++; System.out.println("  ✓ testSearchService passed"); }
        catch (AssertionError | Exception e) { failed++; System.out.println("  ✗ testSearchService failed: " + e.getMessage()); }

        System.out.printf("%nTest Results: %d Passed, %d Failed.%n", passed, failed);
        if (failed > 0) System.exit(1);
    }

    private static void testHotelRoomAllocation() {
        Hotel h = new Hotel("H1", "Test Hotel", "Mumbai", 10, 100.0);
        assert h.getAvailableRooms() == 10;
        assert h.bookRooms(4);
        assert h.getAvailableRooms() == 6;
        assert !h.bookRooms(7); // Over capacity
        assert h.getAvailableRooms() == 6;
        h.releaseRooms(2);
        assert h.getAvailableRooms() == 8;
    }

    private static void testRoomTypeMultiplier() {
        double base = 100.0;
        assert RoomType.STANDARD.calculateRate(base) == 100.0;
        assert RoomType.DELUXE.calculateRate(base) == 140.0;
        assert RoomType.SUITE.calculateRate(base) == 200.0;
        assert RoomType.PRESIDENTIAL.calculateRate(base) == 350.0;
    }

    private static void testBookingLifecycle() {
        HotelService hs = new HotelServiceImpl();
        BookingService bs = new BookingServiceImpl();

        Hotel hotel = new Hotel("H2", "Grand Palms", "Goa", 5, 200.0);
        hs.addHotel(hotel);

        Guest guest = new Guest("G1", "Harsh Jadav", "+91 84019 60169", "harsh@example.com", "Passport", "P123");
        Optional<Booking> opt = bs.createBooking(guest, hotel, RoomType.DELUXE, 2, 3, LocalDate.now());

        assert opt.isPresent();
        Booking b = opt.get();
        assert hotel.getAvailableRooms() == 3;
        assert !b.isCheckedOut();

        assert bs.checkOut(b.getBookingId());
        assert b.isCheckedOut();
        assert hotel.getAvailableRooms() == 5; // Released rooms
    }

    private static void testBillingAndPromoCode() {
        assert BillingService.applyPromoCode("WELCOME10") == 10.0;
        assert BillingService.applyPromoCode("VIP20") == 20.0;
        assert BillingService.applyPromoCode("INVALID") == 0.0;

        Hotel hotel = new Hotel("H3", "City Inn", "Delhi", 10, 100.0);
        Guest guest = new Guest("Guest Two", "9876543210");
        Booking booking = new Booking("BKG-99", guest, hotel, RoomType.STANDARD, 1, 1, LocalDate.now());

        // Base: 100.0, 12% tax = 12.0, total = 112.0
        assert booking.getBaseAmount() == 100.0;
        assert booking.getTaxAmount() == 12.0;
        assert booking.getFinalTotal() == 112.0;
    }

    private static void testGuestModel() {
        Guest g1 = new Guest("G1", "Alice", "+91 99999 99999", "alice@example.com", "Passport", "P1");
        assert "G1".equals(g1.getGuestId());
        assert "Alice".equals(g1.getName());
        g1.setName("Alice Smith");
        assert "Alice Smith".equals(g1.getName());
        g1.setContactNumber("+91 88888 88888");
        assert "+91 88888 88888".equals(g1.getContactNumber());

        Guest g2 = new Guest("G1", "Alice", "+91 99999 99999", "alice@example.com", "Passport", "P1");
        assert g1.equals(g2) : "Guests with same contact should be equal";
        assert g1.hashCode() == g2.hashCode();

        Guest g3 = new Guest("Bob", "+91 77777 77777");
        assert g3.getGuestId().startsWith("GST-");
        assert "Bob".equals(g3.getName());
        assert "+91 77777 77777".equals(g3.getContactNumber());
        assert g3.getEmail().equals("guest@hotel.com");

        assert g1.toString().contains("Alice Smith");
        assert g1.toString().contains("+91 88888 88888");
    }

    private static void testHotelService() {
        HotelServiceImpl hs = new HotelServiceImpl();
        Hotel h1 = new Hotel("S1", "Sunrise Hotel", "Pune", 20, 150.0);
        Hotel h2 = new Hotel("S2", "Sunset Hotel", "Pune", 15, 120.0);
        Hotel h3 = new Hotel("S3", "Ocean View", "Goa", 10, 200.0);

        assert hs.addHotel(h1);
        assert hs.addHotel(h2);
        assert hs.addHotel(h3);
        assert !hs.addHotel(new Hotel("S4", "Sunrise Hotel", "Mumbai", 5, 100.0));

        assert hs.getAllHotels().size() == 3;
        assert hs.findById("S1").isPresent();
        assert hs.findById("S1").get().getName().equals("Sunrise Hotel");
        assert hs.findByName("sunset hotel").isPresent();
        assert hs.findByName("Nonexistent").isEmpty();

        assert hs.findByCity("Pune").size() == 2;

        assert hs.removeHotel("S2");
        assert hs.getAllHotels().size() == 2;
        assert hs.findById("S2").isEmpty();

        assert hs.getTotalRooms() == 30;
        assert hs.getAvailableRooms() == 30;
    }

    private static void testBillingInvoice() {
        Hotel hotel = new Hotel("I1", "Invoice Hotel", "Delhi", 10, 100.0);
        Guest guest = new Guest("I-G1", "Invoice Guest", "9999999999", "inv@example.com", "ID", "1");
        Booking booking = new Booking("BKG-INV", guest, hotel, RoomType.DELUXE, 1, 2, LocalDate.now());
        String invoice = BillingService.generateInvoice(booking);
        assert invoice.contains("BKG-INV");
        assert invoice.contains("Invoice Hotel");
        assert invoice.contains("Delhi");
        assert invoice.contains("Invoice Guest");
        assert invoice.contains("Deluxe Room");
        assert invoice.contains("FINAL TOTAL");
    }

    private static void testInputValidator() {
        assert InputValidator.readInt(new Scanner("7\n"), "Prompt: ", 1, 10) == 7;
        assert InputValidator.readInt(new Scanner("0\n15\n5\n"), "Prompt: ", 1, 10) == 5;
        assert InputValidator.readDouble(new Scanner("49.99\n"), "Prompt: ", 0.0) == 49.99;
        assert InputValidator.readNonEmptyString(new Scanner("\n   \nValid Name\n"), "Prompt: ").equals("Valid Name");
        assert InputValidator.readPhoneNumber(new Scanner("bad\n+91 9876543210\n"), "Prompt: ").equals("+91 9876543210");
        assert InputValidator.readEmail(new Scanner("not-email\nuser@domain.com\n"), "Prompt: ").equals("user@domain.com");
        assert InputValidator.readDate(new Scanner("bad\n2026-12-25\n"), "Prompt: ").equals(LocalDate.of(2026, 12, 25));
    }

    private static void testSearchService() {
        Hotel h1 = new Hotel("X1", "Alpha Resort", "Mumbai", 10, 100.0);
        Hotel h2 = new Hotel("X2", "Beta Hotel", "Goa", 20, 250.0);
        Hotel h3 = new Hotel("X3", "Gamma Inn", "Mumbai", 5, 80.0);
        List<Hotel> hotels = List.of(h1, h2, h3);

        assert SearchService.filterHotelsByMaxRate(hotels, 150.0).size() == 2;
        assert SearchService.filterHotelsWithAvailableRooms(hotels, 10).size() == 2;
        assert SearchService.searchHotels(hotels, "mumbai").size() == 2;
        assert SearchService.searchHotels(hotels, "alpha").size() == 1;

        Guest g = new Guest("S-G1", "Search User", "9998887776", "s@example.com", "ID", "1");
        Booking b1 = new Booking("BKG-S1", g, h1, RoomType.STANDARD, 1, 1, LocalDate.now());
        Booking b2 = new Booking("BKG-S2", g, h2, RoomType.STANDARD, 1, 1, LocalDate.now());
        List<Booking> bookings = List.of(b1, b2);
        assert SearchService.searchBookingsByGuest(bookings, "Search User").size() == 2;
        assert SearchService.searchBookingsByGuest(bookings, "BKG-S1").size() == 1;
    }
}
