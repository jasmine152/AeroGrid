package aerogrid.management;

import aerogrid.model.Flight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Generic PriorityQueue manager for flights.
 */
public class FlightPriorityQueue<T extends Flight> {

    // Internal PriorityQueue ordered by Flight.compareTo()
    private final PriorityQueue<T> queue;

    public FlightPriorityQueue() {
        this.queue = new PriorityQueue<>();
    }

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

    /**
     * Peeks at the highest priority flight without removing it.
     */
    public T peekNextFlight() {
        return queue.peek();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public void clear() {
        queue.clear();
    }

    /**
     * Returns all flights as a list.
     */
    public List<T> getAllFlights() {
        return new ArrayList<>(queue);
    }

    /**
     * Displays all flights currently waiting in the priority queue using an Iterator.
     * Demonstrates Iterator (Syllabus #17).
     */
    public void displayQueue() {
        if (queue.isEmpty()) {
            System.out.println("No flights currently waiting in the priority queue.");
            return;
        }

        System.out.println("\n--- Current Flight Priority Queue (Highest to Lowest) ---");
        // Using explicit Iterator
        Iterator<T> iterator = queue.iterator();
        int position = 1;
        while (iterator.hasNext()) {
            T flight = iterator.next();
            System.out.println(position + ". " + flight.toString());
            position++;
        }
    }

    /**
     * Generic static utility method to demonstrate generic method declaration.
     * Demonstrates Generics Method (Syllabus #18).
     */
    public static <E> void displayGenericCollection(List<E> items, String header) {
        System.out.println("\n=== " + header + " ===");
        for (E item : items) {
            System.out.println(" - " + item.toString());
        }
    }
}
