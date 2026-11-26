package aerogrid.threads;

import aerogrid.model.Baggage;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Shared conveyor belt implementing a Bounded Buffer Producer-Consumer model.
 * Demonstrates:
 * - Synchronization 
 * - wait() and notifyAll() 
 * - Inter-thread communication
 */
public class BaggageConveyorBelt {

    private final Queue<Baggage> belt = new LinkedList<>();
    private final int capacity;
    private boolean productionFinished = false;

    public BaggageConveyorBelt(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Producer method to add baggage onto the conveyor belt.
     * Waits if the conveyor belt is full.
     */
    public synchronized void put(Baggage baggage) throws InterruptedException {
        while (belt.size() == capacity) {
            System.out.println("[BELT FULL] Conveyor belt capacity (" + capacity + ") reached. Producer waiting...");
            wait();
        }

        belt.offer(baggage);
        baggage.setStatus("On Conveyor");
        System.out.println(" + [PRODUCED] Placed on belt: " + baggage.getPassengerName() + 
                           "'s bag (" + baggage.getWeight() + " kg) for Flight " + baggage.getFlightNumber() + 
                           " [Belt count: " + belt.size() + "/" + capacity + "]");

        // Notify waiting consumer thread
        notifyAll();
    }

    /**
     * Consumer method to take baggage from the conveyor belt for loading.
     * Waits if the conveyor belt is empty.
     */
    public synchronized Baggage take() throws InterruptedException {
        while (belt.isEmpty() && !productionFinished) {
            System.out.println("[BELT EMPTY] Conveyor belt is empty. Consumer waiting for baggage...");
            wait();
        }

        if (belt.isEmpty() && productionFinished) {
            return null; // All baggage processed
        }

        Baggage baggage = belt.poll();
        if (baggage != null) {
            baggage.setStatus("Loaded");
            System.out.println(" - [CONSUMED] Loaded from belt: " + baggage.getPassengerName() + 
                               "'s bag (" + baggage.getWeight() + " kg) [Remaining on belt: " + belt.size() + "]");
        }

        // Notify waiting producer thread
        notifyAll();
        return baggage;
    }

    public synchronized void setProductionFinished(boolean finished) {
        this.productionFinished = finished;
        notifyAll();
    }

    public synchronized boolean isProductionFinished() {
        return productionFinished && belt.isEmpty();
    }

    public synchronized int getBeltSize() {
        return belt.size();
    }
}
