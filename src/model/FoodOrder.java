package model;

public class FoodOrder {

    private int orderId;       // Unique order ID
    private int busId;         // Bus associated with the order
    private int userId;        // User who placed the order
    private int bookingId;     // Booking associated with the order
    private int foodId;        // Food item ID
    private int quantity;      // Quantity ordered
    private String deliveryStop; // Delivery stop name

    // ✅ Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDeliveryStop() { return deliveryStop; }
    public void setDeliveryStop(String deliveryStop) { this.deliveryStop = deliveryStop; }
}
