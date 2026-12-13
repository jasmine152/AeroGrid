package aerogrid.reports;

import aerogrid.model.Baggage;
import aerogrid.model.Flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates simple summary reports for flights, destinations, and baggage.
 */
public class ReportGenerator {

    /**
     * Prints a summary count of flights grouped by their current status.
     */
    public void generateFlightStatusReport(List<Flight> flights) {
        System.out.println("\n========================================================");
        System.out.println("               FLIGHT STATUS SUMMARY REPORT              ");
        System.out.println("========================================================");

        if (flights.isEmpty()) {
            System.out.println("No flights available to generate report.");
            return;
        }

        // Count how many flights have each status using a HashMap
        Map<String, Integer> statusCounts = new HashMap<>();
        for (Flight f : flights) {
            String status = f.getStatus();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            System.out.printf(" - Status: %-12s | Count: %d%n", entry.getKey(), entry.getValue());
        }

        System.out.println("--------------------------------------------------------");
        System.out.println(" Total Active Flights in System: " + flights.size());
        System.out.println("========================================================\n");
    }

    /**
     * Prints top flight destinations sorted from highest to lowest flight count.
     */
    public void generateTopDestinationsReport(List<Flight> flights) {
        System.out.println("\n========================================================");
        System.out.println("               TOP FLIGHT DESTINATIONS REPORT            ");
        System.out.println("========================================================");

        if (flights.isEmpty()) {
            System.out.println("No flights available to generate report.");
            return;
        }

        // Count flights for each destination
        Map<String, Integer> destinationCounts = new HashMap<>();
        for (Flight f : flights) {
            String dest = f.getDestination();
            destinationCounts.put(dest, destinationCounts.getOrDefault(dest, 0) + 1);
        }

        // Sort destinations by count (highest first) using a simple loop
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(destinationCounts.entrySet());
        for (int i = 0; i < sortedList.size(); i++) {
            for (int j = i + 1; j < sortedList.size(); j++) {
                if (sortedList.get(j).getValue() > sortedList.get(i).getValue()) {
                    Map.Entry<String, Integer> temp = sortedList.get(i);
                    sortedList.set(i, sortedList.get(j));
                    sortedList.set(j, temp);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : sortedList) {
            System.out.printf(" -> Destination: %-15s | Flights: %d%n", entry.getKey(), entry.getValue());
        }

        System.out.println("========================================================\n");
    }

    /**
     * Prints total baggage items, total weight, average weight, and count by status.
     */
    public void generateBaggageStatistics(List<Baggage> baggageList) {
        System.out.println("\n========================================================");
        System.out.println("               BAGGAGE OPERATIONS REPORT                ");
        System.out.println("========================================================");

        if (baggageList.isEmpty()) {
            System.out.println("No baggage records found in the system.");
            return;
        }

        int totalBags = baggageList.size();
        double totalWeight = 0;
        Map<String, Integer> statusCounts = new HashMap<>();

        for (Baggage bag : baggageList) {
            totalWeight += bag.getWeight();
            String status = bag.getStatus();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
        }

        double averageWeight = totalWeight / totalBags;

        System.out.printf(" Total Baggage Items Processed : %d%n", totalBags);
        System.out.printf(" Total Baggage Weight Handled   : %.2f kg%n", totalWeight);
        System.out.printf(" Average Weight per Bag         : %.2f kg%n", averageWeight);

        System.out.println("\n Breakdown by Status:");
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            System.out.printf("   - %-15s : %d bags%n", entry.getKey(), entry.getValue());
        }

        System.out.println("========================================================\n");
    }
}
