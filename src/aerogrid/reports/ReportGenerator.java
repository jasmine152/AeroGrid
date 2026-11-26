package aerogrid.reports;

import aerogrid.model.Baggage;
import aerogrid.model.Flight;
import aerogrid.model.Passenger;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Report generation engine for airport ground operations.
 * Demonstrates:
 * - Lambda Expressions .
 * - Java Streams API (filter, map, sorted, collect, groupingBy, counting) 
 */
public class ReportGenerator {

    /**
     * Generates a summary report of flights grouped by their current status.
     * Uses Java Streams and Lambda expressions.
     */
    public void generateFlightStatusReport(List<Flight> flights) {
        System.out.println("\n========================================================");
        System.out.println("               FLIGHT STATUS SUMMARY REPORT              ");
        System.out.println("========================================================");

        if (flights.isEmpty()) {
            System.out.println("No flights available to generate report.");
            return;
        }

        // Group flights by status using Java Streams and Lambda
        Map<String, Long> statusCounts = flights.stream()
                .collect(Collectors.groupingBy(Flight::getStatus, Collectors.counting()));

        statusCounts.forEach((status, count) ->
                System.out.printf(" - Status: %-12s | Count: %d%n", status, count));

        long totalFlights = flights.stream().count();
        System.out.println("--------------------------------------------------------");
        System.out.println(" Total Active Flights in System: " + totalFlights);
        System.out.println("========================================================\n");
    }

    /**
     * Generates a report showing top flight destinations ordered by flight count.
     * Uses Java Streams, groupingBy, Comparator, and sorted.
     */
    public void generateTopDestinationsReport(List<Flight> flights) {
        System.out.println("\n========================================================");
        System.out.println("               TOP FLIGHT DESTINATIONS REPORT            ");
        System.out.println("========================================================");

        if (flights.isEmpty()) {
            System.out.println("No flights available to generate report.");
            return;
        }

        // Group by destination and sort descending
        Map<String, Long> destinationCounts = flights.stream()
                .collect(Collectors.groupingBy(Flight::getDestination, Collectors.counting()));

        destinationCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .forEach(entry ->
                        System.out.printf(" -> Destination: %-15s | Flights: %d%n", entry.getKey(), entry.getValue()));

        System.out.println("========================================================\n");
    }

    /**
     * Generates a report of passenger distribution across flights.
     * Uses Java Streams.
     */
    public void generatePassengerReport(List<Passenger> passengers) {
        System.out.println("\n========================================================");
        System.out.println("              PASSENGER MANIFEST REPORT                 ");
        System.out.println("========================================================");

        if (passengers.isEmpty()) {
            System.out.println("No passengers registered in the system.");
            return;
        }

        // Group passengers by flight number
        Map<String, List<Passenger>> byFlight = passengers.stream()
                .collect(Collectors.groupingBy(Passenger::getFlightNumber));

        byFlight.forEach((flightNum, paxList) -> {
            System.out.println("Flight: " + flightNum + " (" + paxList.size() + " passengers booked)");
            paxList.forEach(pax -> 
                System.out.printf("   Seat %-4s | %-15s | Age: %d%n", pax.getSeatNumber(), pax.getName(), pax.getAge())
            );
        });

        System.out.println("--------------------------------------------------------");
        System.out.println(" Total Passengers Registered: " + passengers.size());
        System.out.println("========================================================\n");
    }

    /**
     * Generates baggage statistics using Java Streams (total weight, average, counts).
     */
    public void generateBaggageStatistics(List<Baggage> baggageList) {
        System.out.println("\n========================================================");
        System.out.println("               BAGGAGE OPERATIONS REPORT                ");
        System.out.println("========================================================");

        if (baggageList.isEmpty()) {
            System.out.println("No baggage records found in the system.");
            return;
        }

        long totalBags = baggageList.stream().count();
        double totalWeight = baggageList.stream().mapToDouble(Baggage::getWeight).sum();
        double averageWeight = baggageList.stream().mapToDouble(Baggage::getWeight).average().orElse(0.0);

        System.out.printf(" Total Baggage Items Processed : %d%n", totalBags);
        System.out.printf(" Total Baggage Weight Handled   : %.2f kg%n", totalWeight);
        System.out.printf(" Average Weight per Bag         : %.2f kg%n", averageWeight);

        System.out.println("\n Breakdown by Status:");
        Map<String, Long> statusBreakdown = baggageList.stream()
                .collect(Collectors.groupingBy(Baggage::getStatus, Collectors.counting()));
        statusBreakdown.forEach((status, count) -> 
            System.out.printf("   - %-15s : %d bags%n", status, count)
        );

        System.out.println("========================================================\n");
    }
}
