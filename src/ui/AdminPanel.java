package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.AdminDAO;
import dao.BusDAO;
import model.Bus;
import java.util.List;

public class AdminPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public AdminPanel() {
        setTitle("Admin Panel - Bus Management");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        // Buttons
        JButton btnAdd = new JButton("Add Bus");
        btnAdd.setBounds(30, 20, 120, 30);
        add(btnAdd);

        JButton btnUpdate = new JButton("Update Bus");
        btnUpdate.setBounds(170, 20, 120, 30);
        add(btnUpdate);

        JButton btnDelete = new JButton("Delete Bus");
        btnDelete.setBounds(310, 20, 120, 30);
        add(btnDelete);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(450, 20, 100, 30);
        add(btnLogout);

        // Table
        String[] columns = {"Bus ID", "Name", "Type", "Seats", "Route", "Stops", "Fare/km"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 70, 540, 250);
        add(scrollPane);

        refreshTable();

        // Action Listeners
        btnAdd.addActionListener(e -> showAddDialog());
        btnUpdate.addActionListener(e -> showUpdateDialog());
        btnDelete.addActionListener(e -> showDeleteDialog());
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Are you sure you want to logout?",
                    "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginGUI();
            }
        });
    }

    /** Dialog for adding a bus */
    private void showAddDialog() {
        JTextField nameField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField seatsField = new JTextField();
        JTextField routeField = new JTextField();
        JTextField stopsField = new JTextField(); // stops & times as free text
        JTextField fareField = new JTextField();

        Object[] msg = {
                "Bus Name:", nameField,
                "Bus Type:", typeField,
                "Seats:", seatsField,
                "Route:", routeField,
                "Stops & Times (e.g. stop1-08:00, stop2-09:00):", stopsField,
                "Fare per km:", fareField
        };

        int option = JOptionPane.showConfirmDialog(this, msg, "Add Bus",
                JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                boolean success = AdminDAO.addBus(
                        nameField.getText(),
                        typeField.getText(),
                        Integer.parseInt(seatsField.getText()),
                        routeField.getText(),
                        stopsField.getText(),
                        Double.parseDouble(fareField.getText())
                );
                JOptionPane.showMessageDialog(this,
                        success ? "Bus added successfully!" : "Error adding bus.");
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Seats and Fare must be numeric.");
            }
        }
    }

    /** Dialog for selecting a bus and updating it */
    private void showUpdateDialog() {
        List<Bus> buses = BusDAO.getAllBuses();
        if (buses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No buses available.");
            return;
        }

        // Choose which bus
        String[] names = buses.stream()
                .map(b -> b.getBusId() + " - " + b.getBusName())
                .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(
                this, "Select Bus to Update:", "Update Bus",
                JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (selected == null) return;

        int busId = Integer.parseInt(selected.split(" - ")[0]);
        Bus bus = buses.stream().filter(b -> b.getBusId() == busId).findFirst().orElse(null);
        if (bus == null) return;

        JTextField nameField = new JTextField(bus.getBusName());
        JTextField typeField = new JTextField(bus.getBusType());
        JTextField seatsField = new JTextField(String.valueOf(bus.getSeats()));
        JTextField routeField = new JTextField(bus.getRoute());
        JTextField stopsField = new JTextField(bus.getStops());
        JTextField fareField = new JTextField(String.valueOf(bus.getFare()));

        Object[] msg = {
                "Bus Name:", nameField,
                "Bus Type:", typeField,
                "Seats:", seatsField,
                "Route:", routeField,
                "Stops & Times:", stopsField,
                "Fare per km:", fareField
        };

        int option = JOptionPane.showConfirmDialog(this, msg,
                "Update Bus", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                boolean success = AdminDAO.updateBus(
                        busId,
                        nameField.getText(),
                        typeField.getText(),
                        Integer.parseInt(seatsField.getText()),
                        routeField.getText(),
                        stopsField.getText(),
                        Double.parseDouble(fareField.getText())
                );
                JOptionPane.showMessageDialog(this,
                        success ? "Bus updated!" : "Error updating bus.");
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Seats and Fare must be numeric.");
            }
        }
    }

    /** Dialog for deleting a bus */
    private void showDeleteDialog() {
        List<Bus> buses = BusDAO.getAllBuses();
        if (buses.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No buses available.");
            return;
        }

        String[] names = buses.stream()
                .map(b -> b.getBusId() + " - " + b.getBusName())
                .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(
                this, "Select Bus to Delete:", "Delete Bus",
                JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (selected == null) return;

        int busId = Integer.parseInt(selected.split(" - ")[0]);
        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete bus: " + selected + " ?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = AdminDAO.deleteBus(busId);
            JOptionPane.showMessageDialog(this,
                    success ? "Bus deleted!" : "Error deleting bus.");
            refreshTable();
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();
        for (Bus b : buses) {
            model.addRow(new Object[]{
                    b.getBusId(),
                    b.getBusName(),
                    b.getBusType(),
                    b.getSeats(),
                    b.getRoute(),
                    b.getStops(),
                    b.getFare()
            });
        }
    }

    public static void main(String[] args) {
        new AdminPanel();
    }
}
