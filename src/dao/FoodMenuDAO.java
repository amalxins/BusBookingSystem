package dao;

import model.FoodItem;
import java.sql.*;
import java.util.*;

public class FoodMenuDAO {

    // Fetch all food items from the food_menu table
    public static List<FoodItem> getAllFoodItems() {
        List<FoodItem> menu = new ArrayList<>();
        String sql = "SELECT id, name, category, price FROM food_menu"; // ✅ includes category

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // ✅ use parameterized constructor instead of default one
                FoodItem f = new FoodItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price")
                );
                menu.add(f);
            }

        } catch (Exception e) {
            System.out.println("Error fetching food menu:");
            e.printStackTrace();
        }

        return menu;
    }
}
