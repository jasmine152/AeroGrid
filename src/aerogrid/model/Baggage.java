package aerogrid.model;

/**
 * Model class representing a Baggage item on the conveyor belt.
 * Demonstrates: Encapsulation 
 */
public class Baggage {
    private int baggageId;
    private String passengerName;
    private String flightNumber;
    private double weight;
    private String status; // "Checked-In", "On Conveyor", "Loaded", "Delivered"

    public Baggage() {}

    public Baggage(String passengerName, String flightNumber, double weight) {
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.weight = weight;
        this.status = "Checked-In";
    }

    public Baggage(int baggageId, String passengerName, String flightNumber, double weight, String status) {
        this.baggageId = baggageId;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.weight = weight;
        this.status = status;
    }

    public int getBaggageId() {
        return baggageId;
    }

    public void setBaggageId(int baggageId) {
        this.baggageId = baggageId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Baggage [ID: %d | Pax: %-12s | Flight: %-8s | Weight: %.1f kg | Status: %s]",
                baggageId, passengerName, flightNumber, weight, status);
    }
}
