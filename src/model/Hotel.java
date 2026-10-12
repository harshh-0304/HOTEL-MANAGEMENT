package model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a Hotel property with room inventory and pricing configuration.
 */
public class Hotel implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String city;
    private int totalRooms;
    private int availableRooms;
    private double baseRoomRate;

    public Hotel(String id, String name, String city, int totalRooms, double baseRoomRate) {
        if (totalRooms <= 0) {
            throw new IllegalArgumentException("Total rooms must be greater than zero.");
        }
        if (baseRoomRate < 0) {
            throw new IllegalArgumentException("Base room rate cannot be negative.");
        }
        this.id = id;
        this.name = name;
        this.city = city;
        this.totalRooms = totalRooms;
        this.availableRooms = totalRooms;
        this.baseRoomRate = baseRoomRate;
    }

    public Hotel(String name, int totalRooms, double baseRoomRate) {
        this("HTL-" + System.currentTimeMillis() % 10000, name, "Standard City", totalRooms, baseRoomRate);
    }

    public synchronized boolean bookRooms(int count) {
        if (count > 0 && availableRooms >= count) {
            availableRooms -= count;
            return true;
        }
        return false;
    }

    public synchronized void releaseRooms(int count) {
        if (count > 0) {
            availableRooms = Math.min(totalRooms, availableRooms + count);
        }
    }

    public int getOccupiedRooms() {
        return totalRooms - availableRooms;
    }

    public double getOccupancyRate() {
        return totalRooms > 0 ? ((double) getOccupiedRooms() / totalRooms) * 100.0 : 0.0;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public int getTotalRooms() { return totalRooms; }
    public void setTotalRooms(int totalRooms) { this.totalRooms = totalRooms; }

    public int getAvailableRooms() { return availableRooms; }
    public void setAvailableRooms(int availableRooms) { this.availableRooms = availableRooms; }

    public double getBaseRoomRate() { return baseRoomRate; }
    public void setBaseRoomRate(double baseRoomRate) { this.baseRoomRate = baseRoomRate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Hotel hotel = (Hotel) o;
        return Objects.equals(name.toLowerCase(), hotel.name.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Rooms: %d/%d Avail | Rate: $%.2f/night | Occupancy: %.1f%%",
                id, name, city, availableRooms, totalRooms, baseRoomRate, getOccupancyRate());
    }
}
