package aerogrid.management;

import aerogrid.model.Aircraft;
import aerogrid.model.CargoAircraft;
import aerogrid.model.PassengerAircraft;

import java.util.Map;
import java.util.TreeMap;

/**
 * Aircraft fleet management class using TreeMap.
 * Keeps all aircraft sorted alphabetically by aircraft registration ID.
 * - Map operations and key-value traversal
 */
public class AircraftManager {

    // Sorted Map of Aircraft keyed by Aircraft ID
    private final TreeMap<String, Aircraft> aircraftFleet = new TreeMap<>();

    public AircraftManager() {
        seedFleet();
    }

    /**
     * Seeds initial fleet demonstrating Polymorphism (storing subclasses in Aircraft reference).
     */
    private void seedFleet() {
        // Polymorphism: Aircraft reference pointing to PassengerAircraft and CargoAircraft
        Aircraft a1 = new PassengerAircraft("VT-AIX", "Boeing 737-800", "Air India", 189);
        Aircraft a2 = new PassengerAircraft("VT-IGO", "Airbus A320neo", "IndiGo", 180);
        Aircraft a3 = new CargoAircraft("VT-CRG", "Boeing 777F", "Blue Dart Cargo", 102000);
        Aircraft a4 = new PassengerAircraft("VT-SPJ", "Boeing 737 MAX", "SpiceJet", 186);

        addAircraft(a1);
        addAircraft(a2);
        addAircraft(a3);
        addAircraft(a4);
    }

    /**
     * Adds an aircraft to the TreeMap.
     */
    public void addAircraft(Aircraft aircraft) {
        aircraftFleet.put(aircraft.getAircraftId(), aircraft);
    }

    /**
     * Retrieves an aircraft by ID from the TreeMap.
     */
    public Aircraft getAircraft(String aircraftId) {
        return aircraftFleet.get(aircraftId);
    }

    /**
     * Displays all fleet aircraft in sorted order by aircraft ID.
     */
    public void displayFleet() {
        System.out.println("\n=== Airport Aircraft Fleet (Sorted by ID via TreeMap) ===");
        for (Map.Entry<String, Aircraft> entry : aircraftFleet.entrySet()) {
            Aircraft ac = entry.getValue();
            // Polymorphic method call
            System.out.println(" [" + entry.getKey() + "] " + ac.getAircraftDetails());
        }
    }

    public int getFleetSize() {
        return aircraftFleet.size();
    }
}
