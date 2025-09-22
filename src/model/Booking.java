package model;

import java.time.LocalDate;

public class Booking {
    private int bookingId;
    private int userId;
    private int busId;
    private int seatNumber;
    private LocalDate journeyDate;
    private int seats;

    // New fields
    private String origin;
    private String destination;
    private int distance;      // in km
    private double fare;       // total fare

    // Getters & Setters
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    public LocalDate getJourneyDate() { return journeyDate; }
    public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public int getDistance() { return distance; }
    public void setDistance(int distance) { this.distance = distance; }

    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }

    // ✅ Add total fare getter for MyBookingsPanel
    public double getTotalFare() {
        return fare; // fare is already stored as total fare in DB
    }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId +
               ", Bus ID: " + busId +
               ", Seats: " + seats +
               ", From: " + origin +
               " → To: " + destination +
               " (" + distance + " km)" +
               ", Fare: ₹" + fare +
               ", Date: " + journeyDate;
    }
}
