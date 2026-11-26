package aerogrid.threads;

import aerogrid.model.Flight;
import aerogrid.model.Runway;

/**
 * Thread representing a runway flight operation (Takeoff or Landing).
 * Demonstrates:
 * - Multithreading (extends Thread) 
 * - Thread Lifecycle (NEW, RUNNABLE, TIMED_WAITING, TERMINATED)
 */
public class RunwayThread extends Thread {

    private final Flight flight;
    private final Runway runway;
    private final String operationType; // "Takeoff" or "Landing"
    private final RunwayController controller;

    public RunwayThread(Flight flight, Runway runway, String operationType, RunwayController controller) {
        super("RunwayThread-" + flight.getFlightNumber());
        this.flight = flight;
        this.runway = runway;
        this.operationType = operationType;
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println("[Thread State: " + getState() + "] Starting " + operationType + 
                           " for Flight " + flight.getFlightNumber() + " on " + runway.getRunwayName());

        try {
            // Coordinate exclusive runway access via controller
            controller.useRunway(flight, runway, operationType);
        } catch (InterruptedException e) {
            System.err.println("Runway operation interrupted for Flight " + flight.getFlightNumber());
            Thread.currentThread().interrupt();
        }

        System.out.println("[Thread State: " + getState() + "] Completed operation for Flight " + flight.getFlightNumber());
    }

    public Flight getFlight() {
        return flight;
    }

    public Runway getRunway() {
        return runway;
    }
}
