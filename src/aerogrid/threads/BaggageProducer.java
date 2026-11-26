package aerogrid.threads;

import aerogrid.database.BaggageDAO;
import aerogrid.model.Baggage;

import java.util.List;

/**
 * Producer Thread for the airport baggage system.
 * Takes baggage from check-in counters, inserts records into MySQL,
 * and pushes bags onto the shared conveyor belt.
 * Demonstrates:
 * - Multithreading via Runnable
 * - Producer in Producer-Consumer pattern
 */
public class BaggageProducer implements Runnable {

    private final BaggageConveyorBelt belt;
    private final List<Baggage> baggageList;
    private final BaggageDAO baggageDAO;

    public BaggageProducer(BaggageConveyorBelt belt, List<Baggage> baggageList, BaggageDAO baggageDAO) {
        this.belt = belt;
        this.baggageList = baggageList;
        this.baggageDAO = baggageDAO;
    }

    @Override
    public void run() {
        System.out.println(">> [BAGGAGE PRODUCER STARTED] Feeding baggage into the conveyor system...");
        try {
            for (Baggage bag : baggageList) {
                // Save to MySQL database
                baggageDAO.addBaggage(bag);

                // Add to synchronized conveyor belt
                belt.put(bag);

                // Simulate interval between baggage arrivals
                Thread.sleep(400);
            }
        } catch (InterruptedException e) {
            System.err.println("BaggageProducer interrupted!");
            Thread.currentThread().interrupt();
        } finally {
            belt.setProductionFinished(true);
            System.out.println(">> [BAGGAGE PRODUCER FINISHED] All " + baggageList.size() + " bags placed on belt.");
        }
    }
}
