package aerogrid.threads;

import aerogrid.database.BaggageDAO;
import aerogrid.model.Baggage;

/**
 * Consumer Thread for the airport baggage system.
 * Removes baggage from the conveyor belt, verifies inspection,
 * updates status to 'Loaded' in MySQL, and delivers to aircraft hold.
 * Demonstrates:
 * - Multithreading via Runnable 
 * - Consumer in Producer-Consumer pattern
 */
public class BaggageConsumer implements Runnable {

    private final BaggageConveyorBelt belt;
    private final BaggageDAO baggageDAO;

    public BaggageConsumer(BaggageConveyorBelt belt, BaggageDAO baggageDAO) {
        this.belt = belt;
        this.baggageDAO = baggageDAO;
    }

    @Override
    public void run() {
        System.out.println("<< [BAGGAGE CONSUMER STARTED] Processing baggage off the conveyor belt...");
        int processedCount = 0;
        try {
            while (!belt.isProductionFinished()) {
                Baggage bag = belt.take();
                if (bag != null) {
                    // Update status in MySQL database
                    baggageDAO.updateBaggageStatus(bag.getBaggageId(), "Loaded");
                    processedCount++;

                    // Simulate inspection and aircraft hold loading time
                    Thread.sleep(600);
                }
            }
        } catch (InterruptedException e) {
            System.err.println("BaggageConsumer interrupted!");
            Thread.currentThread().interrupt();
        }
        System.out.println("<< [BAGGAGE CONSUMER FINISHED] Total " + processedCount + " bags loaded onto aircraft.");
    }
}
