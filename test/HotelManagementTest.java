package test;

import model.*;
import service.*;

import java.time.LocalDate;
import java.util.Optional;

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
}
