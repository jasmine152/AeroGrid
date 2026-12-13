package aerogrid.model;

/**
 * Abstract class representing a generic Aircraft.
 * Demonstrates:
 * - Classes and Objects
 * - Constructors 
 * - Encapsulation 
 * - Abstraction 
 */
public abstract class Aircraft {
    // Encapsulated private attributes
    private String aircraftId;
    private String model;
    private String airline;

    // Parameterized constructor
    public Aircraft(String aircraftId, String model, String airline) {
        this.aircraftId = aircraftId;
        this.model = model;
        this.airline = airline;
    }

    // Abstract method implemented by subclasses (Polymorphism & Abstraction)
    public abstract String getAircraftDetails();

    // Concrete method common to all aircraft
    public String getBasicInfo() {
        return "Aircraft ID: " + aircraftId + " | Model: " + model + " | Airline: " + airline;
    }

    // Getters and Setters
    public String getAircraftId() {
        return aircraftId;
    }

    public void setAircraftId(String aircraftId) {
        this.aircraftId = aircraftId;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }
}
