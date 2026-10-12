package service;

import model.Hotel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Thread-safe implementation of HotelService using CopyOnWriteArrayList.
 */
public class HotelServiceImpl implements HotelService {
    private final List<Hotel> hotels = new CopyOnWriteArrayList<>();

    @Override
    public boolean addHotel(Hotel hotel) {
        if (hotel == null) return false;
        if (findByName(hotel.getName()).isPresent()) {
            return false; // Prevent duplicate hotel names
        }
        return hotels.add(hotel);
    }

    @Override
    public boolean removeHotel(String identifier) {
        return hotels.removeIf(h -> 
            h.getId().equalsIgnoreCase(identifier) || 
            h.getName().equalsIgnoreCase(identifier)
        );
    }

    @Override
    public Optional<Hotel> findById(String id) {
        return hotels.stream()
                .filter(h -> h.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    @Override
    public Optional<Hotel> findByName(String name) {
        return hotels.stream()
                .filter(h -> h.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    @Override
    public List<Hotel> getAllHotels() {
        return Collections.unmodifiableList(new ArrayList<>(hotels));
    }

    @Override
    public List<Hotel> findByCity(String city) {
        return hotels.stream()
                .filter(h -> h.getCity().equalsIgnoreCase(city.trim()))
                .collect(Collectors.toList());
    }

    @Override
    public int getTotalRooms() {
        return hotels.stream().mapToInt(Hotel::getTotalRooms).sum();
    }

    @Override
    public int getAvailableRooms() {
        return hotels.stream().mapToInt(Hotel::getAvailableRooms).sum();
    }

    @Override
    public double getOverallOccupancy() {
        int total = getTotalRooms();
        if (total == 0) return 0.0;
        int occupied = total - getAvailableRooms();
        return (double) occupied / total * 100.0;
    }
}
