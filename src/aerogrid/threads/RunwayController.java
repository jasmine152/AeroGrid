package aerogrid.threads;

import aerogrid.database.FlightDAO;
import aerogrid.database.ResourceDAO;
import aerogrid.model.Flight;
import aerogrid.model.Runway;

/**
 * Controller to synchronize and manage multiple runways simultaneously.
 * Demonstrates:
 * - Synchronization
 * - wait() and notifyAll() 
 * - Multithreading coordination
 */
public class RunwayController {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final FlightDAO flightDAO = new FlightDAO();

    /**
     * Synchronized method granting exclusive access to a specific runway.
     * If the runway is currently occupied, the thread waits using wait().
     */
    public void useRunway(Flight flight, Runway runway, String operationType) throws InterruptedException {
        // Synchronize on the specific runway object to allow different runways to run in parallel!
        synchronized (runway) {
            // Wait if the runway is currently occupied
            while (!runway.isAvailable()) {
                System.out.println("-> [WAITING] " + runway.getRunwayName() + " is occupied! Flight " + 
                                   flight.getFlightNumber() + " is waiting...");
                runway.wait();
            }

            // Occupy runway
            runway.setAvailable(false);
            resourceDAO.updateRunwayAvailability(runway.getRunwayId(), false);
            resourceDAO.logRunwayOperation(flight.getFlightNumber(), runway.getRunwayName(), operationType, "In-Progress");

            System.out.println("\n>>> [RUNWAY ACQUIRED] Flight " + flight.getFlightNumber() + 
                               " has entered " + runway.getRunwayName() + " for " + operationType + "...");

            try {
                // Simulate runway clearance time (takeoff/landing roll)
                Thread.sleep(1200);
            } finally {
                // Release runway
                runway.setAvailable(true);
                resourceDAO.updateRunwayAvailability(runway.getRunwayId(), true);

                // Update flight status in MySQL
                String newStatus = operationType.equalsIgnoreCase("Takeoff") ? "Departed" : "Landed";
                flight.setStatus(newStatus);
                flightDAO.updateFlightStatus(flight.getFlightNumber(), newStatus);

                // Log completion in MySQL
                resourceDAO.logRunwayOperation(flight.getFlightNumber(), runway.getRunwayName(), operationType, "Completed");

                System.out.println("<<< [RUNWAY CLEARED] Flight " + flight.getFlightNumber() + 
                                   " " + operationType + " completed on " + runway.getRunwayName() + 
                                   ". Runway is now FREE!");

                // Notify any other flight waiting for this specific runway
                runway.notifyAll();
            }
        }
    }
}
