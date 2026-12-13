package aerogrid.management;

import aerogrid.database.ResourceDAO;
import aerogrid.exceptions.AirportException;
import aerogrid.model.Flight;
import aerogrid.model.Gate;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages airport gates using an ArrayList and method overloading.
 */
public class GateManager {

    private final List<Gate> availableGates = new ArrayList<>();
    private final ResourceDAO resourceDAO = new ResourceDAO();

    public GateManager() {
        refreshGatesFromDatabase();
    }

    /**
     * Loads all available gates from the MySQL database into the list.
     */
    public synchronized void refreshGatesFromDatabase() {
        availableGates.clear();
        List<Gate> allGates = resourceDAO.getAllGates();
        for (Gate g : allGates) {
            if (g.isAvailable()) {
                availableGates.add(g);
            }
        }
    }

    /**
     * Automatically allocates the first available gate to a flight.
     */
    public synchronized Gate allocateGate(Flight flight) throws AirportException {
        if (availableGates.isEmpty()) {
            refreshGatesFromDatabase();
        }

        if (availableGates.isEmpty()) {
            throw new AirportException("Gate Allocation Failed: No gates currently available for Flight " + flight.getFlightNumber());
        }

        Gate allocatedGate = availableGates.remove(0);
        assignGate(flight, allocatedGate);
        return allocatedGate;
    }

    /**
     * Allocates a specific preferred gate to a flight if it is available.
     */
    public synchronized Gate allocateGate(Flight flight, String preferredGateNumber) throws AirportException {
        Gate foundGate = null;
        for (Gate g : availableGates) {
            if (g.getGateNumber().equalsIgnoreCase(preferredGateNumber)) {
                foundGate = g;
                break;
            }
        }

        if (foundGate == null) {
            throw new AirportException("Requested Gate " + preferredGateNumber + " is either occupied or does not exist!");
        }

        availableGates.remove(foundGate);
        assignGate(flight, foundGate);
        return foundGate;
    }

    /**
     * Updates gate status in memory and saves the allocation in MySQL.
     */
    private void assignGate(Flight flight, Gate gate) {
        gate.setAvailable(false);
        resourceDAO.updateGateAvailability(gate.getGateNumber(), false);
        resourceDAO.logGateAllocation(flight.getFlightNumber(), gate.getGateNumber());
        flight.setGateNumber(gate.getGateNumber());
    }
}
