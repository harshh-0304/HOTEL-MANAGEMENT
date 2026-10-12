package service;

import model.Booking;
import model.Guest;
import model.Hotel;
import model.RoomType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service managing reservation transactions, check-ins, and check-outs.
 */
public interface BookingService {
    Optional<Booking> createBooking(Guest guest, Hotel hotel, RoomType roomType,
                                    int numberOfRooms, int numberOfDays, LocalDate checkInDate);
    boolean checkOut(String bookingId);
    Optional<Booking> findById(String bookingId);
    List<Booking> getActiveBookings();
    List<Booking> getAllBookings();
    List<Booking> findByGuestPhone(String phone);
    double getTotalRevenue();
    int getActiveGuestCount();
}
