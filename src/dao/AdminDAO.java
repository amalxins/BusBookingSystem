package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDAO {

    // ---------------- Admin login ----------------
    /**
     * Preferred method for validating admin credentials.
     */
    public static boolean validateAdmin(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM admin WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Alias for validateAdmin to match older code that calls AdminDAO.login().
     * Either method can be used for admin authentication.
     */
    public static boolean login(String username, String password) {
        return validateAdmin(username, password);
    }

    // ---------------- Add a new bus ----------------
    public static boolean addBus(String name, String type, int seats,
            String route, String stops, double farePerKm) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO buses (busName, busType, seats, route, fare) VALUES (?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setInt(3, seats);
            ps.setString(4, route);
            ps.setDouble(5, fare);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- Update an existing bus ----------------
    public static boolean updateBus(int busId, String name, String type,
            int seats, String route, String stops, double farePerKm) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE buses SET busName=?, busType=?, seats=?, route=?, fare=? WHERE busId=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setInt(3, seats);
            ps.setString(4, route);
            ps.setDouble(5, fare);
            ps.setInt(6, busId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- Delete a bus ----------------
    public static boolean deleteBus(int busId) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "DELETE FROM buses WHERE busId=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, busId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- Test main method ----------------
    public static void main(String[] args) {
        // Test admin login
        boolean loginSuccess = login("admin", "admin123"); // using the new alias
        System.out.println("Admin login successful? " + loginSuccess);

        // Test adding a bus
        boolean added = addBus("Fast Kerala", "AC", 40, "Kochi-Kozhikode", 500);
        System.out.println("Bus added? " + added);

        // Test updating a bus (use a valid busId from your DB)
        boolean updated = updateBus(1, "Super Fast Kerala", "Premium AC", 35, "Kochi-Kozhikode", 700);
        System.out.println("Bus updated? " + updated);

        // Test deleting a bus (use a valid busId from your DB)
        boolean deleted = deleteBus(1);
        System.out.println("Bus deleted? " + deleted);
    }
}
