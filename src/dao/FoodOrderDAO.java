package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.FoodOrder;

public class FoodOrderDAO {

    /**
     * ✅ Place a food order for a specific booking.
     *
     * @param userId       ID of the user placing the order
     * @param busId        ID of the bus
     * @param foodId       ID of the food item
     * @param quantity     Quantity of the food item
     * @param deliveryStop Stop where the food should be delivered
     * @param bookingId    ID of the booking associated with this food order
     * @return true if order is successfully placed, false otherwise
     */
    public static boolean placeOrder(int userId, int busId, int foodId, int quantity, String deliveryStop, int bookingId) {
        String sql = "INSERT INTO food_orders(user_id, bus_id, food_id, quantity, delivery_stop, booking_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, busId);
            ps.setInt(3, foodId);
            ps.setInt(4, quantity);
            ps.setString(5, deliveryStop);
            ps.setInt(6, bookingId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.err.println("❌ Error placing food order (userId=" + userId + ", bookingId=" + bookingId + ")");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ Get all food orders linked to a booking
     *
     * @param bookingId ID of the booking
     * @return List of FoodOrder objects
     */
    public static List<FoodOrder> getOrdersByBooking(int bookingId) {
        List<FoodOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM food_orders WHERE booking_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                FoodOrder order = new FoodOrder();
                order.setOrderId(rs.getInt("order_id"));
                order.setUserId(rs.getInt("user_id"));
                order.setBusId(rs.getInt("bus_id"));
                order.setFoodId(rs.getInt("food_id"));
                order.setQuantity(rs.getInt("quantity"));
                order.setDeliveryStop(rs.getString("delivery_stop"));
                order.setBookingId(rs.getInt("booking_id"));
                orders.add(order);
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching food orders for bookingId=" + bookingId);
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * ✅ Cancel a food order by its ID
     *
     * @param orderId Food order ID
     * @return true if successfully deleted, false otherwise
     */
    public static boolean cancelOrder(int orderId) {
        String sql = "DELETE FROM food_orders WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.err.println("❌ Error canceling food order orderId=" + orderId);
            e.printStackTrace();
            return false;
        }
    }
}
