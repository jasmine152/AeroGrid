package aerogrid.model;

/**
 * Subclass representing a Passenger Aircraft.
 * Demonstrates:
 * - Inheritance (extends Aircraft) 
 * - Polymorphism 
 * - Method Overriding 
 */
public class PassengerAircraft extends Aircraft {
    private int passengerCapacity;

    public PassengerAircraft(String aircraftId, String model, String airline, int passengerCapacity) {
        super(aircraftId, model, airline); // Call parent constructor
        this.passengerCapacity = passengerCapacity;
    }

    @Override
    public String getAircraftDetails() {
        return getBasicInfo() + " | Type: Passenger | Capacity: " + passengerCapacity + " seats";
    }

    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public void setPassengerCapacity(int passengerCapacity) {
        this.passengerCapacity = passengerCapacity;
    }
}
