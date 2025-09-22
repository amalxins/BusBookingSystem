package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Booking;

public class BookingDAO {

    /**
     * ✅ Book seats for a bus and return bookingId.
     */
    public static int bookSeats(int userId, int busId, int seatNumber, LocalDate journeyDate,
                                int seats, String origin, String destination, int distance, double fare) {
        String sql = "INSERT INTO bookings (userId, busId, seatNumber, journeyDate, seats, origin, destination, distance, fare) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setInt(2, busId);
            ps.setInt(3, seatNumber);

            if (journeyDate != null) {
                ps.setDate(4, java.sql.Date.valueOf(journeyDate));
            } else {
                ps.setNull(4, java.sql.Types.DATE);
            }

            ps.setInt(5, seats);
            ps.setString(6, origin);
            ps.setString(7, destination);
            ps.setInt(8, distance);
            ps.setDouble(9, fare);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // ✅ return generated bookingId
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1; // ❌ booking failed
    }

    /**
     * ✅ Get all bookings for a given user (sorted by most recent).
     */
    public static List<Booking> getUserBookings(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE userId = ? ORDER BY journeyDate DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Booking b = extractBooking(rs);
                bookings.add(b);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * ✅ Cancel a booking by ID.
     */
    public static boolean cancelBooking(int bookingId) {
        String sql = "DELETE FROM bookings WHERE bookingId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ Get a specific booking by ID.
     */
    public static Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE bookingId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractBooking(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * ✅ New: Get all bookings with origin/destination included.
     * Useful for MyBookingsPanel to display timings.
     */
    public static List<Booking> getBookingsWithStops(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT bookingId, busId, seatNumber, journeyDate, seats, origin, destination, distance, fare " +
                     "FROM bookings WHERE userId = ? ORDER BY journeyDate DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Booking b = extractBooking(rs);
                bookings.add(b);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * ✅ Helper: extract booking object from ResultSet.
     */
    private static Booking extractBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("bookingId"));
        b.setUserId(rs.getInt("userId"));
        b.setBusId(rs.getInt("busId"));
        b.setSeatNumber(rs.getInt("seatNumber"));

        java.sql.Date journeySqlDate = rs.getDate("journeyDate");
        if (journeySqlDate != null) {
            b.setJourneyDate(journeySqlDate.toLocalDate());
        } else {
            b.setJourneyDate(null);
        }

        b.setSeats(rs.getInt("seats"));
        b.setOrigin(rs.getString("origin"));
        b.setDestination(rs.getString("destination"));
        b.setDistance(rs.getInt("distance"));
        b.setFare(rs.getDouble("fare"));
        return b;
    }
}
