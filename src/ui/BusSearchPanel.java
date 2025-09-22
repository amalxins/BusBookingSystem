package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.BusDAO;
import dao.BusStopDAO;
import dao.BookingDAO;
import model.Bus;
import model.BusStop;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;
import java.util.Random;

public class BusSearchPanel extends JFrame {

    private int userId;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbOrigin;
    private JComboBox<String> cmbDestination;
    private JTextField txtDate;

    public BusSearchPanel(int userId, String defaultOrigin, String defaultDestination, String defaultDate) {
        this.userId = userId;

        setTitle("Bus Search & Booking");
        setSize(1000, 550);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents(defaultOrigin, defaultDestination, defaultDate);
        setVisible(true);
    }

    private void initComponents(String defaultOrigin, String defaultDestination, String defaultDate) {
        // Origin
        JLabel lblOrigin = new JLabel("Origin:");
        lblOrigin.setBounds(30, 20, 60, 25);
        add(lblOrigin);

        cmbOrigin = new JComboBox<>();
        cmbOrigin.setBounds(90, 20, 120, 25);
        add(cmbOrigin);

        // Destination
        JLabel lblDestination = new JLabel("Destination:");
        lblDestination.setBounds(230, 20, 80, 25);
        add(lblDestination);

        cmbDestination = new JComboBox<>();
        cmbDestination.setBounds(320, 20, 120, 25);
        add(cmbDestination);

        // Date
        JLabel lblDate = new JLabel("Date (YYYY-MM-DD):");
        lblDate.setBounds(460, 20, 150, 25);
        add(lblDate);

        txtDate = new JTextField(defaultDate != null ? defaultDate : LocalDate.now().toString());
        txtDate.setBounds(620, 20, 120, 25);
        add(txtDate);

        // Search Button
        JButton btnSearch = new JButton("Search Buses");
        btnSearch.setBounds(760, 20, 150, 25);
        add(btnSearch);

        // Table
        String[] columns = {
                "Bus ID", "Name", "Type", "Seats", "Origin", "Destination",
                "Departure @ Origin", "Arrival @ Destination", "Distance (km)", "Fare"
        };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 70, 900, 300);
        add(scroll);

        // Book button
        JButton btnBook = new JButton("Book Selected Bus");
        btnBook.setBounds(30, 400, 180, 30);
        add(btnBook);

        // Order Food
        JButton btnOrderFood = new JButton("Order Food");
        btnOrderFood.setBounds(230, 400, 180, 30);
        add(btnOrderFood);

        // My Bookings button
        JButton btnMyBookings = new JButton("My Bookings");
        btnMyBookings.setBounds(430, 400, 180, 30);
        add(btnMyBookings);

        // Cancel Booking button
        JButton btnCancelBooking = new JButton("Cancel Booking");
        btnCancelBooking.setBounds(630, 400, 180, 30);
        add(btnCancelBooking);
        
     // Logout button
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(830, 400, 100, 30);
        add(btnLogout);

        // Load stops
        List<String> stops = BusStopDAO.getAllStops();
        for (String s : stops) {
            cmbOrigin.addItem(s);
            cmbDestination.addItem(s);
        }

        if (defaultOrigin != null) cmbOrigin.setSelectedItem(defaultOrigin);
        if (defaultDestination != null) cmbDestination.setSelectedItem(defaultDestination);

        // Button actions
        btnSearch.addActionListener(e -> searchBuses());
        btnBook.addActionListener(e -> bookSelectedBus());
        btnOrderFood.addActionListener(e -> orderFood());
        btnMyBookings.addActionListener(e -> new MyBookingsPanel(userId));
        btnCancelBooking.addActionListener(e -> new CancelBookingPanel(userId));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "Are you sure you want to logout?",
                    "Logout Confirmation",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                dispose(); // closes BusSearchPanel
                new LoginGUI(); // <-- open login screen again
            }
        });

    }

    private void searchBuses() {
        String origin = (String) cmbOrigin.getSelectedItem();
        String destination = (String) cmbDestination.getSelectedItem();
        String dateStr = txtDate.getText().trim();

        if (origin.equals(destination)) {
            JOptionPane.showMessageDialog(null, "Origin and destination cannot be the same!");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid date format!");
            return;
        }

        model.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Bus bus : buses) {
            List<BusStop> busStops = BusStopDAO.getStopsByBus(bus.getBusId());
            if (busStops == null || busStops.isEmpty()) continue;

            List<String> stopNames = busStops.stream().map(BusStop::getStopName).collect(Collectors.toList());
            if (stopNames.contains(origin) && stopNames.contains(destination)) {
                int originIndex = stopNames.indexOf(origin);
                int destIndex = stopNames.indexOf(destination);
                if (destIndex > originIndex) {
                    int distance = busStops.get(destIndex).getDistanceFromStart()
                            - busStops.get(originIndex).getDistanceFromStart();

                    double farePerKm = switch (bus.getBusType().toLowerCase()) {
                        case "ac" -> 2.5;
                        case "sleeper" -> 2.0;
                        case "volvo" -> 3.0;
                        default -> 1.5;
                    };
                    double fare = distance * farePerKm;

                    String depTime = busStops.get(originIndex).getArrivalTime() != null
                            ? busStops.get(originIndex).getArrivalTime().format(timeFormatter)
                            : "N/A";

                    String arrTime = busStops.get(destIndex).getArrivalTime() != null
                            ? busStops.get(destIndex).getArrivalTime().format(timeFormatter)
                            : "N/A";

                    model.addRow(new Object[]{
                            bus.getBusId(),
                            bus.getBusName(),
                            bus.getBusType(),
                            bus.getSeats(),
                            origin,
                            destination,
                            depTime,
                            arrTime,
                            distance,
                            fare
                    });
                }
            }
        }
    }

    private void bookSelectedBus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Select a bus first!");
            return;
        }

        int busId = (int) model.getValueAt(row, 0);
        String busName = (String) model.getValueAt(row, 1);
        String origin = (String) model.getValueAt(row, 4);
        String destination = (String) model.getValueAt(row, 5);
        int distance = (int) model.getValueAt(row, 8);
        double fare = (double) model.getValueAt(row, 9);
        int totalSeatsInBus = (int) model.getValueAt(row, 3);

        int seats;
        try {
            seats = Integer.parseInt(JOptionPane.showInputDialog("Enter number of seats:"));
            if (seats <= 0 || seats > totalSeatsInBus) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Invalid seat number!");
            return;
        }

        LocalDate date = LocalDate.parse(txtDate.getText().trim());
        double totalFare = seats * fare;

        // Fetch departure & arrival times
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        BusStop originStop = BusStopDAO.getStopByName(busId, origin);
        BusStop destStop = BusStopDAO.getStopByName(busId, destination);

        String depTime = (originStop != null && originStop.getArrivalTime() != null)
                ? originStop.getArrivalTime().format(timeFormatter)
                : "N/A";

        String arrTime = (destStop != null && destStop.getArrivalTime() != null)
                ? destStop.getArrivalTime().format(timeFormatter)
                : "N/A";

        // Generate random unique seat numbers
        Set<Integer> uniqueSeats = new HashSet<>();
        Random rand = new Random();
        while (uniqueSeats.size() < seats) {
            uniqueSeats.add(rand.nextInt(totalSeatsInBus) + 1);
        }
        String seatNumbers = uniqueSeats.stream().sorted().map(String::valueOf).collect(Collectors.joining(", "));

        // Confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(
                null,
                "Confirm Your Ticket\n\n" +
                        "Bus Name: " + busName + "\n" +
                        "Origin: " + origin + " at " + depTime + "\n" +
                        "Destination: " + destination + " at " + arrTime + "\n" +
                        "Seats (" + seats + "): " + seatNumbers + "\n" +
                        "Total Fare: ₹" + totalFare,
                "Confirm Ticket",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int bookingId = BookingDAO.bookSeats(userId, busId, 1, date, seats, origin, destination, distance, totalFare);
            if (bookingId > 0) {
                JOptionPane.showMessageDialog(null, "Booking Successful!\nBooking ID: " + bookingId);
            } else {
                JOptionPane.showMessageDialog(null, "Booking Failed!");
            }
        }
    }

    private void orderFood() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Select a bus first!");
            return;
        }

        int busId = (int) model.getValueAt(row, 0);
        List<BusStop> stops = BusStopDAO.getStopsByBus(busId);
        if (stops == null || stops.isEmpty()) return;

        List<String> stopNames = stops.stream().map(BusStop::getStopName).toList();
        String deliveryStop = (String) JOptionPane.showInputDialog(
                null,
                "Select delivery stop:",
                "Food Delivery",
                JOptionPane.QUESTION_MESSAGE,
                null,
                stopNames.toArray(),
                stopNames.get(0)
        );

        if (deliveryStop != null) new FoodOrderPanel(userId, busId, deliveryStop, 0); // pass bookingId if available
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BusSearchPanel(1, null, null, null));
    }
}
