package model;

import java.util.List;

public class Bus {
    private int busId;
    private String busName;
    private String busType;
    private int seats;
    private String route;
    private double fare;             // ✅ total route fare (optional, if stored in DB)
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private int distanceKm;          // ✅ total distance of full route
    private List<String> stops;      // ✅ List of intermediate stops

    // ✅ Default constructor
    public Bus() {}

    // ✅ Parameterized constructor
    public Bus(int busId, String busName, String busType, int seats,
               String origin, String destination, String departureTime, String arrivalTime,
               int distanceKm, double fare, List<String> stops) {
        this.busId = busId;
        this.busName = busName;
        this.busType = busType;
        this.seats = seats;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.distanceKm = distanceKm;
        this.fare = fare;
        this.stops = stops;
    }

    // Getters & Setters
    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }

    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }

    public List<String> getStops() { return stops; }
    public void setStops(List<String> stops) { this.stops = stops; }

    // ✅ Utility method: calculate fare dynamically based on distance & bus type
    public double calculateFare(int distanceKm) {
        double ratePerKm;
        switch (busType.toLowerCase()) {
            case "ac": ratePerKm = 2.5; break;
            case "sleeper": ratePerKm = 2.0; break;
            case "volvo": ratePerKm = 3.0; break;
            default: ratePerKm = 1.5; break;
        }
        return distanceKm * ratePerKm;
    }

    @Override
    public String toString() {
        return busName + " (" + busType + ") - " + origin + " → " + destination;
    }
}
