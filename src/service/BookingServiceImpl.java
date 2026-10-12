package service;

import model.Booking;
import model.Guest;
import model.Hotel;
import model.PaymentStatus;
import model.RoomType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Thread-safe implementation of BookingService.
 */
public class BookingServiceImpl implements BookingService {
    private final List<Booking> bookings = new CopyOnWriteArrayList<>();
    private final AtomicInteger bookingSequence = new AtomicInteger(1001);

    @Override
    public Optional<Booking> createBooking(Guest guest, Hotel hotel, RoomType roomType,
                                           int numberOfRooms, int numberOfDays, LocalDate checkInDate) {
        if (guest == null || hotel == null || roomType == null) {
            return Optional.empty();
        }

        // Synchronize on the hotel to guarantee atomicity of room reservation
        synchronized (hotel) {
            if (!hotel.bookRooms(numberOfRooms)) {
                return Optional.empty(); // Insufficient room inventory
            }

            String bookingId = "BKG-" + bookingSequence.getAndIncrement();
            Booking booking = new Booking(bookingId, guest, hotel, roomType, numberOfRooms, numberOfDays, checkInDate);
            bookings.add(booking);
            return Optional.of(booking);
        }
    }

    @Override
    public boolean checkOut(String bookingId) {
        Optional<Booking> opt = findById(bookingId);
        if (opt.isEmpty()) {
            return false;
        }

        Booking booking = opt.get();
        if (booking.isCheckedOut()) {
            return false; // Already checked out
        }

        synchronized (booking.getHotel()) {
            booking.getHotel().releaseRooms(booking.getNumberOfRooms());
            booking.markAsCheckedOut();
            booking.setPaymentStatus(PaymentStatus.PAID);
            return true;
        }
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        return bookings.stream()
                .filter(b -> b.getBookingId().equalsIgnoreCase(bookingId.trim()))
                .findFirst();
    }

    @Override
    public List<Booking> getActiveBookings() {
        return bookings.stream()
                .filter(b -> !b.isCheckedOut())
                .collect(Collectors.toList());
    }

    @Override
    public List<Booking> getAllBookings() {
        return Collections.unmodifiableList(new ArrayList<>(bookings));
    }

    @Override
    public List<Booking> findByGuestPhone(String phone) {
        return bookings.stream()
                .filter(b -> b.getGuest().getContactNumber().contains(phone.trim()))
                .collect(Collectors.toList());
    }

    @Override
    public double getTotalRevenue() {
        return bookings.stream()
                .mapToDouble(Booking::getFinalTotal)
                .sum();
    }

    @Override
    public int getActiveGuestCount() {
        return getActiveBookings().size();
    }
}
