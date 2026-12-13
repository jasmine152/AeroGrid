package aerogrid.management;

import aerogrid.model.Flight;

import java.util.PriorityQueue;

/**
 * Manages flights in a PriorityQueue ordered by flight priority.
 */
public class FlightPriorityQueue<T extends Flight> {

    // PriorityQueue orders flights automatically using Flight.compareTo()
    private final PriorityQueue<T> queue = new PriorityQueue<>();

    /**
     * Adds a flight to the priority queue.
     */
    public void addFlight(T flight) {
        queue.offer(flight);
    }

    /**
     * Retrieves and removes the highest priority flight (Emergency -> VIP -> Normal -> Cargo).
     */
    public T processNextFlight() {
        return queue.poll();
    }

    public void clear() {
        queue.clear();
    }

    /**
     * Displays all flights currently waiting in the priority queue.
     */
    public void displayQueue() {
        if (queue.isEmpty()) {
            System.out.println("No flights currently waiting in the priority queue.");
            return;
        }

        System.out.println("\n--- Current Flight Priority Queue (Highest to Lowest) ---");
        int position = 1;
        for (T flight : queue) {
            System.out.println(position + ". " + flight.toString());
            position++;
        }
    }
}
