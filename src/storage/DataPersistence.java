package storage;

import model.Hotel;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles CSV persistence for hotels inventory.
 */
public class DataPersistence {
    private static final String CSV_HEADER = "id,name,city,totalRooms,availableRooms,baseRoomRate";

    public static void saveHotelsToCsv(List<Hotel> hotels, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Hotel hotel : hotels) {
                writer.write(String.format("%s,%s,%s,%d,%d,%.2f",
                        escapeCsv(hotel.getId()),
                        escapeCsv(hotel.getName()),
                        escapeCsv(hotel.getCity()),
                        hotel.getTotalRooms(),
                        hotel.getAvailableRooms(),
                        hotel.getBaseRoomRate()));
                writer.newLine();
            }
        }
    }

    public static List<Hotel> loadHotelsFromCsv(String filePath) throws IOException {
        List<Hotel> list = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String city = parts[2].trim();
                    int totalRooms = Integer.parseInt(parts[3].trim());
                    int availableRooms = Integer.parseInt(parts[4].trim());
                    double rate = Double.parseDouble(parts[5].trim());

                    Hotel hotel = new Hotel(id, name, city, totalRooms, rate);
                    hotel.setAvailableRooms(availableRooms);
                    list.add(hotel);
                }
            }
        }
        return list;
    }

    private static String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace(",", ";");
    }
}
