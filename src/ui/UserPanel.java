package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.BusDAO;
import dao.BookingDAO;
import dao.BusStopDAO;
import model.Bus;
import model.BusStop;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;

public class UserPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int loggedInUserId;

    public UserPanel(int userId) {
        this.loggedInUserId = userId;

        setTitle("Bus Booking - User");
        setSize(950, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        String[] columns = {"Bus ID", "Name", "Type", "Seats", "Route", "Fare (Total)", "Origin", "Destination", "Departure", "Arrival", "Distance (km)"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 890, 200);
        add(scroll);

        JButton btnBookSeats = new JButton("Book Seats");
        btnBookSeats.setBounds(50, 250, 150, 30);
        add(btnBookSeats);

        JButton btnOrderFood = new JButton("Order Food");
        btnOrderFood.setBounds(250, 250, 150, 30);
        add(btnOrderFood);

        JButton btnMyBookings = new JButton("My Bookings");
        btnMyBookings.setBounds(450, 250, 150, 30);
        add(btnMyBookings);

        loadBuses();

        // Booking seats
        btnBookSeats.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a bus first!");
                return;
            }

            Bus bus = getBusFromRow(row);
            List<BusStop> stops = BusStopDAO.getStopsByBus(bus.getBusId());

            if (stops == null || stops.size() < 2) {
                JOptionPane.showMessageDialog(null, "Bus does not have enough stops.");
                return;
            }

            List<String> stopNames = stops.stream().map(BusStop::getStopName).collect(Collectors.toList());

            String origin = (String) JOptionPane.showInputDialog(null, "Select origin:", "Origin",
                    JOptionPane.QUESTION_MESSAGE, null, stopNames.toArray(), stopNames.get(0));
            if (origin == null) return;

            String destination = (String) JOptionPane.showInputDialog(null, "Select destination:", "Destination",
                    JOptionPane.QUESTION_MESSAGE, null, stopNames.toArray(), stopNames.get(stopNames.size() - 1));
            if (destination == null) return;

            int originIndex = stopNames.indexOf(origin);
            int destIndex = stopNames.indexOf(destination);

            if (destIndex <= originIndex) {
                JOptionPane.showMessageDialog(null, "Destination must be after origin!");
                return;
            }

            // ✅ Correct distance from bus_stops table
            int distance = stops.get(destIndex).getDistanceFromStart() - stops.get(originIndex).getDistanceFromStart();

            // ✅ Dynamic fare calculation based on bus type
            double farePerKm;
            switch (bus.getBusType().toLowerCase()) {
                case "ac":
                    farePerKm = 2.5; // ₹2.5 per km
                    break;
                case "sleeper":
                    farePerKm = 2.0; // ₹2 per km
                    break;
                case "volvo":
                    farePerKm = 3.0; // ₹3 per km
                    break;
                default:
                    farePerKm = 1.5; // ₹1.5 per km for normal buses
                    break;
            }

            double farePerSeat = farePerKm * distance;

            // Ask for number of seats
            int seats;
            try {
                seats = Integer.parseInt(JOptionPane.showInputDialog(
                        "Booking from " + origin + " to " + destination +
                        "\nDistance: " + distance + " km" +
                        "\nFare per seat: ₹" + String.format("%.2f", farePerSeat) +
                        "\nEnter number of seats:"
                ));
                if (seats <= 0) throw new NumberFormatException();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Invalid seat number!");
                return;
            }

            // ✅ Correct total fare
            double totalFare = farePerSeat * seats;
            totalFare = Math.round(totalFare * 100.0) / 100.0;

            // Ask journey date
            String dateInput = JOptionPane.showInputDialog("Enter journey date (YYYY-MM-DD):", LocalDate.now().toString());
            LocalDate journeyDate;
            try {
                journeyDate = LocalDate.parse(dateInput);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Invalid date format!");
                return;
            }

            // Confirm booking
            int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "Confirm booking:\nBus: " + bus.getBusName() +
                    "\nFrom: " + origin + " → " + destination +
                    "\nSeats: " + seats +
                    "\nDistance: " + distance + " km" +
                    "\nTotal Fare: ₹" + totalFare,
                    "Confirm Booking",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            // Save booking
            boolean saved = BookingDAO.bookSeats(
                    loggedInUserId,
                    bus.getBusId(),
                    1, // seatNumber (placeholder)
                    journeyDate,
                    seats,
                    origin,
                    destination,
                    distance,
                    totalFare
            );

            JOptionPane.showMessageDialog(null, saved ? "✅ Booking Successful!\nTotal Fare: ₹" + totalFare : "❌ Booking Failed!");
        });

        // Ordering food
        btnOrderFood.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Select a bus first!");
                return;
            }

            Bus bus = getBusFromRow(row);
            List<BusStop> stops = BusStopDAO.getStopsByBus(bus.getBusId());
            if (stops == null || stops.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Bus does not have stops defined!");
                return;
            }

            List<String> stopNames = stops.stream().map(BusStop::getStopName).collect(Collectors.toList());

            String deliveryStop = (String) JOptionPane.showInputDialog(null, "Select bus stop for food delivery:",
                    "Delivery Stop", JOptionPane.QUESTION_MESSAGE, null, stopNames.toArray(), stopNames.get(0));
            if (deliveryStop == null) return;

            new FoodOrderPanel(loggedInUserId, bus.getBusId(), deliveryStop);
        });

        // My Bookings button
        btnMyBookings.addActionListener(e -> new MyBookingsPanel(loggedInUserId));

        setVisible(true);
    }

    // ✅ Updated to calculate fare dynamically
    private void loadBuses() {
        model.setRowCount(0);
        List<Bus> buses = BusDAO.getAllBuses();
        for (Bus b : buses) {

            // Dynamic fare based on type & distance
            double farePerKm;
            switch (b.getBusType().toLowerCase()) {
                case "ac":
                    farePerKm = 2.5;
                    break;
                case "sleeper":
                    farePerKm = 2.0;
                    break;
                case "volvo":
                    farePerKm = 3.0;
                    break;
                default:
                    farePerKm = 1.5;
                    break;
            }

            double totalFare = farePerKm * b.getDistanceKm();
            totalFare = Math.round(totalFare * 100.0) / 100.0;

            // Update in object
            b.setFare(totalFare);

            model.addRow(new Object[]{
                    b.getBusId(),
                    b.getBusName(),
                    b.getBusType(),
                    b.getSeats(),
                    b.getRoute(),
                    b.getFare(),
                    b.getOrigin(),
                    b.getDestination(),
                    b.getDepartureTime(),
                    b.getArrivalTime(),
                    b.getDistanceKm()
            });
        }
    }

    private Bus getBusFromRow(int row) {
        int busId = (int) model.getValueAt(row, 0);
        List<Bus> buses = BusDAO.getAllBuses();
        for (Bus b : buses) {
            if (b.getBusId() == busId) return b;
        }
        return null;
    }
}
