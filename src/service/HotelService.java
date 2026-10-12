package service;

import model.Hotel;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for hotel operations.
 */
public interface HotelService {
    boolean addHotel(Hotel hotel);
    boolean removeHotel(String identifier);
    Optional<Hotel> findById(String id);
    Optional<Hotel> findByName(String name);
    List<Hotel> getAllHotels();
    List<Hotel> findByCity(String city);
    int getTotalRooms();
    int getAvailableRooms();
    double getOverallOccupancy();
}
