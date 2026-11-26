package aerogrid.model;

/**
 * Model class representing a Flight.
 * Implements Comparable for PriorityQueue ordering (Emergency -> VIP -> Normal -> Cargo).
 * Implements OperationTrackable interface for ground tracking.
 * Demonstrates:
 * - Classes and Objects 
 * - Constructors and Overloading 
 * - Encapsulation 
 * - Interfaces 
 * - Method Overriding 
 * - PriorityQueue Comparable ordering 
 */
public class Flight implements Comparable<Flight>, OperationTrackable {
    private int flightId;
    private String flightNumber;
    private String airline;
    private String source;
    private String destination;
    private FlightPriority priority;
    private String status; // "Scheduled", "Boarding", "Departed", "Delayed", "Cancelled"
    private String gateNumber;
    private String runwayId;

    // Default constructor
    public Flight() {
        this.status = "Scheduled";
        this.priority = FlightPriority.NORMAL;
    }

    // Overloaded constructor 1: Basic details
    public Flight(String flightNumber, String airline, String source, String destination, FlightPriority priority) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.priority = priority;
        this.status = "Scheduled";
    }

    // Overloaded constructor 2: Full details including database ID and status
    public Flight(int flightId, String flightNumber, String airline, String source, String destination,
                  FlightPriority priority, String status, String gateNumber, String runwayId) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.priority = priority;
        this.status = status;
        this.gateNumber = gateNumber;
        this.runwayId = runwayId;
    }

    /**
     * Comparable implementation for PriorityQueue.
     * Orders flights: Emergency (1) < VIP (2) < Normal (3) < Cargo (4).
     */
    @Override
    public int compareTo(Flight other) {
        int priorityComparison = Integer.compare(this.priority.getRank(), other.priority.getRank());
        if (priorityComparison != 0) {
            return priorityComparison;
        }
        // If same priority rank, compare flight numbers alphabetically
        return this.flightNumber.compareToIgnoreCase(other.flightNumber);
    }

    /**
     * Overriding abstract method from OperationTrackable interface.
     */
    @Override
    public String getOperationSummary() {
        return "[" + getTrackingTimestamp() + "] Flight " + flightNumber + 
               " (" + airline + ") | Priority: " + priority.getDisplayName() + 
               " | Status: " + status + " | Gate: " + (gateNumber != null ? gateNumber : "Unassigned");
    }

    // Getters and Setters
    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public FlightPriority getPriority() {
        return priority;
    }

    public void setPriority(FlightPriority priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public String getRunwayId() {
        return runwayId;
    }

    public void setRunwayId(String runwayId) {
        this.runwayId = runwayId;
    }

    @Override
    public String toString() {
        return String.format("Flight %-7s | %-12s | %-10s -> %-10s | Priority: %-9s | Status: %-10s | Gate: %-4s",
                flightNumber, airline, source, destination, 
                priority.getDisplayName(), status, (gateNumber != null ? gateNumber : "None"));
    }
}
