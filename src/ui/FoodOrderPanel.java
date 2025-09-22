package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.FoodMenuDAO;
import dao.FoodOrderDAO;
import model.FoodItem;
import java.util.List;

public class FoodOrderPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int busId;
    private int userId;
    private String deliveryStop;
    private int bookingId; // ✅ Link food order to a booking

    public FoodOrderPanel(int userId, int busId, String deliveryStop, int bookingId) {
        this.userId = userId;
        this.busId = busId;
        this.deliveryStop = deliveryStop;
        this.bookingId = bookingId;

        setTitle("🍽 Order Food for Your Trip");
        setSize(500, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // ✅ Food table
        String[] columns = {"Food ID", "Name", "Category", "Price"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 30, 420, 200);
        add(scroll);

        // ✅ Order button
        JButton btnOrder = new JButton("Order Selected Food");
        btnOrder.setBounds(150, 260, 200, 40);
        add(btnOrder);

        // ✅ Load menu items from DB
        loadMenu();

        // ✅ Handle order button click
        btnOrder.addActionListener(e -> handleOrder());

        setVisible(true);
    }

    // 🔹 Load food items into the table
    private void loadMenu() {
        model.setRowCount(0);
        List<FoodItem> menu = FoodMenuDAO.getAllFoodItems();
        for (FoodItem f : menu) {
            model.addRow(new Object[]{
                f.getId(),
                f.getName(),
                f.getCategory(),
                f.getPrice()
            });
        }
    }

    // 🔹 Handle ordering process
    private void handleOrder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "⚠ Please select a food item!");
            return;
        }

        int foodId = (int) model.getValueAt(row, 0);
        String foodName = (String) model.getValueAt(row, 1);
        double price = (double) model.getValueAt(row, 3);

        // ✅ Ask quantity
        String qtyInput = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (qtyInput == null) return; // user cancelled

        int quantity;
        try {
            quantity = Integer.parseInt(qtyInput);
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⚠ Invalid quantity!");
            return;
        }

        double total = price * quantity;

        // ✅ Confirm order
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Confirm Order:\n" +
            "🍴 Food: " + foodName +
            "\n📦 Quantity: " + quantity +
            "\n🚌 Delivery Stop: " + deliveryStop +
            "\n💰 Total Price: ₹" + total,
            "Confirm Order",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = FoodOrderDAO.placeOrder(
                userId, busId, foodId, quantity, deliveryStop, bookingId
            );
            JOptionPane.showMessageDialog(
                this,
                success ? "✅ Food Ordered Successfully!" : "❌ Error placing order."
            );
        }
    }
}
