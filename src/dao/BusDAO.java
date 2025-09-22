package dao;

import model.Bus;
import java.sql.*;
import java.util.*;

public class BusDAO {

    public static List<Bus> getAllBuses() {
        List<Bus> buses = new ArrayList<>();
        String sql = "SELECT * FROM buses";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Bus b = new Bus();
                b.setBusId(rs.getInt("busId"));
                b.setBusName(rs.getString("busName"));
                b.setBusType(rs.getString("busType"));
                b.setSeats(rs.getInt("seats"));
                b.setRoute(rs.getString("route"));
                // ❌ Removed: b.setFare(rs.getDouble("fare"));
                b.setOrigin(rs.getString("origin"));
                b.setDestination(rs.getString("destination"));
                b.setDepartureTime(rs.getString("departure_time"));
                b.setArrivalTime(rs.getString("arrival_time"));
                b.setDistanceKm(rs.getInt("distance_km"));

                // ✅ Fetch stops for this bus
                List<String> stops = new ArrayList<>();
                String stopSql = "SELECT stop_name FROM bus_stops WHERE bus_id = ? ORDER BY stop_order";
                try (PreparedStatement stopPs = con.prepareStatement(stopSql)) {
                    stopPs.setInt(1, b.getBusId());
                    ResultSet stopRs = stopPs.executeQuery();
                    while (stopRs.next()) {
                        stops.add(stopRs.getString("stop_name"));
                    }
                }
                b.setStops(stops);

                buses.add(b);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return buses;
    }
}
