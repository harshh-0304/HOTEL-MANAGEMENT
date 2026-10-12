package service;

import model.Booking;
import model.Hotel;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Provides search and dynamic filtering operations across hotels and bookings.
 */
public class SearchService {

    public static List<Hotel> filterHotelsByMaxRate(List<Hotel> hotels, double maxRate) {
        return hotels.stream()
                .filter(h -> h.getBaseRoomRate() <= maxRate)
                .collect(Collectors.toList());
    }

    public static List<Hotel> filterHotelsWithAvailableRooms(List<Hotel> hotels, int requiredRooms) {
        return hotels.stream()
                .filter(h -> h.getAvailableRooms() >= requiredRooms)
                .collect(Collectors.toList());
    }

    public static List<Hotel> searchHotels(List<Hotel> hotels, String query) {
        String q = query.toLowerCase().trim();
        return hotels.stream()
                .filter(h -> h.getName().toLowerCase().contains(q) || h.getCity().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public static List<Booking> searchBookingsByGuest(List<Booking> bookings, String query) {
        String q = query.toLowerCase().trim();
        return bookings.stream()
                .filter(b -> b.getGuest().getName().toLowerCase().contains(q) ||
                             b.getGuest().getContactNumber().contains(q) ||
                             b.getBookingId().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
}
