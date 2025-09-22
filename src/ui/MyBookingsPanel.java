package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.BookingDAO;
import dao.BusStopDAO;
import model.Booking;
import model.BusStop;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyBookingsPanel extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int loggedInUserId;

    public MyBookingsPanel(int userId) {
        this.loggedInUserId = userId;

        setTitle("My Bookings");
        setSize(1000, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Updated columns with timings & route
        String[] columns = {
                "Booking ID", "Bus ID", "Origin", "Destination",
                "Departure Time", "Arrival Time", "Journey Date",
                "Seats", "Total Fare"
        };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 940, 250);
        add(scroll);

        // ✅ Only Refresh button here
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(400, 300, 200, 35);
        add(btnRefresh);

        loadBookings();

        // refresh bookings
        btnRefresh.addActionListener(e -> loadBookings());

        setVisible(true);
    }

    private void loadBookings() {
        model.setRowCount(0);
        List<Booking> bookings = BookingDAO.getUserBookings(loggedInUserId);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Booking b : bookings) {
            // Fetch departure & arrival times from BusStopDAO
            BusStop originStop = BusStopDAO.getStopByName(b.getBusId(), b.getOrigin());
            BusStop destStop = BusStopDAO.getStopByName(b.getBusId(), b.getDestination());

            String depTime = (originStop != null && originStop.getArrivalTime() != null)
                    ? originStop.getArrivalTime().format(timeFormatter)
                    : "N/A";

            String arrTime = (destStop != null && destStop.getArrivalTime() != null)
                    ? destStop.getArrivalTime().format(timeFormatter)
                    : "N/A";

            model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getBusId(),
                    b.getOrigin(),
                    b.getDestination(),
                    depTime,
                    arrTime,
                    b.getJourneyDate(),
                    b.getSeats(),
                    b.getTotalFare()
            });
        }
    }
}
