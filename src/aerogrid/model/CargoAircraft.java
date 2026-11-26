package aerogrid.model;

/**
 * Subclass representing a Cargo Aircraft.
 * Demonstrates:
 * - Inheritance (extends Aircraft) 
 * - Polymorphism 
 * - Method Overriding 
 */
public class CargoAircraft extends Aircraft {
    private int maxPayloadKg;

    public CargoAircraft(String aircraftId, String model, String airline, int maxPayloadKg) {
        super(aircraftId, model, airline);
        this.maxPayloadKg = maxPayloadKg;
    }

    @Override
    public String getAircraftDetails() {
        return getBasicInfo() + " | Type: Cargo | Max Payload: " + maxPayloadKg + " kg";
    }

    @Override
    public void displaySpecifications() {
        System.out.println("[Cargo Aircraft Specs] ID: " + getAircraftId() + 
                           ", Model: " + getModel() + 
                           ", Airline: " + getAirline() + 
                           ", Cargo Capacity: " + maxPayloadKg + " kg");
    }

    public int getMaxPayloadKg() {
        return maxPayloadKg;
    }

    public void setMaxPayloadKg(int maxPayloadKg) {
        this.maxPayloadKg = maxPayloadKg;
    }
}
