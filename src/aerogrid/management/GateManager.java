package aerogrid.management;

import aerogrid.database.ResourceDAO;
import aerogrid.exceptions.AirportException;
import aerogrid.model.Flight;
import aerogrid.model.Gate;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Gate management class using a Double-Ended Queue (Deque) for queueing available gates.
 * Demonstrates:
 * - Deque 
 * - Method Overloading
 * - Custom Checked Exception (AirportException) 
 * - Synchronization
 */
public class GateManager {

    private final Deque<Gate> availableGatesQueue = new ArrayDeque<>();
    private final ResourceDAO resourceDAO = new ResourceDAO();

    public GateManager() {
        refreshGatesFromDatabase();
    }

    /**
     * Loads current available gates from MySQL database into the Deque.
     */
    public synchronized void refreshGatesFromDatabase() {
        availableGatesQueue.clear();
        List<Gate> allGates = resourceDAO.getAllGates();
        for (Gate g : allGates) {
            if (g.isAvailable()) {
                availableGatesQueue.addLast(g);
            }
        }
    }

    // --- Method Overloading Demonstration (Syllabus #8) ---

    /**
     * Overloaded Method 1: Automatically allocates the first available gate from the Deque.
     * Throws AirportException if no gate is available.
     */
    public synchronized Gate allocateGate(Flight flight) throws AirportException {
        if (availableGatesQueue.isEmpty()) {
            refreshGatesFromDatabase();
        }

        if (availableGatesQueue.isEmpty()) {
            throw new AirportException("Gate Allocation Failed: No gates currently available for Flight " + flight.getFlightNumber());
        }

        // Take from front of Deque
        Gate allocatedGate = availableGatesQueue.pollFirst();
        allocatedGate.setAvailable(false);

        // Update database
        resourceDAO.updateGateAvailability(allocatedGate.getGateNumber(), false);
        resourceDAO.logGateAllocation(flight.getFlightNumber(), allocatedGate.getGateNumber());

        flight.setGateNumber(allocatedGate.getGateNumber());
        return allocatedGate;
    }

    /**
     * Overloaded Method 2: Allocates a specific preferred gate if available.
     */
    public synchronized Gate allocateGate(Flight flight, String preferredGateNumber) throws AirportException {
        Gate foundGate = null;
        for (Gate g : availableGatesQueue) {
            if (g.getGateNumber().equalsIgnoreCase(preferredGateNumber)) {
                foundGate = g;
                break;
            }
        }

        if (foundGate == null) {
            throw new AirportException("Requested Gate " + preferredGateNumber + " is either occupied or does not exist!");
        }

        availableGatesQueue.remove(foundGate);
        foundGate.setAvailable(false);

        resourceDAO.updateGateAvailability(foundGate.getGateNumber(), false);
        resourceDAO.logGateAllocation(flight.getFlightNumber(), foundGate.getGateNumber());

        flight.setGateNumber(foundGate.getGateNumber());
        return foundGate;
    }

    /**
     * Releases an occupied gate back to the available Deque pool and updates MySQL.
     */
    public synchronized void releaseGate(String gateNumber) {
        resourceDAO.updateGateAvailability(gateNumber, true);
        Gate gate = new Gate(gateNumber, "T1", true);
        availableGatesQueue.addLast(gate);
    }

    public synchronized int getAvailableGateCount() {
        return availableGatesQueue.size();
    }
}
