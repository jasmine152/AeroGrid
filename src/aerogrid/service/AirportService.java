package aerogrid.service;

import aerogrid.database.BaggageDAO;
import aerogrid.database.FlightDAO;
import aerogrid.database.PassengerDAO;
import aerogrid.database.ResourceDAO;
import aerogrid.exceptions.AirportException;
import aerogrid.exceptions.InvalidDataException;
import aerogrid.management.AircraftManager;
import aerogrid.management.FlightPriorityQueue;
import aerogrid.management.GateManager;
import aerogrid.model.Baggage;
import aerogrid.model.Flight;
import aerogrid.model.FlightPriority;
import aerogrid.model.Gate;
import aerogrid.model.Passenger;
import aerogrid.model.Runway;
import aerogrid.reports.ReportGenerator;
import aerogrid.threads.BaggageConsumer;
import aerogrid.threads.BaggageConveyorBelt;
import aerogrid.threads.BaggageProducer;
import aerogrid.threads.RunwayController;
import aerogrid.threads.RunwayThread;
import aerogrid.utilities.FileExportUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Core business service coordinating airport ground operations.
 * Connects database access objects (DAOs), managers, multithreading, and reporting.
 * Demonstrates:
 * - Separation of Concerns
 * - Exception Handling (Custom checked & unchecked)
 * - Multithreading & Synchronization 
 */
public class AirportService {

    private final FlightDAO flightDAO = new FlightDAO();
    private final PassengerDAO passengerDAO = new PassengerDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final BaggageDAO baggageDAO = new BaggageDAO();

    private final FlightPriorityQueue<Flight> priorityQueue = new FlightPriorityQueue<>();
    private final GateManager gateManager = new GateManager();
    private final AircraftManager aircraftManager = new AircraftManager();
    private final RunwayController runwayController = new RunwayController();
    private final ReportGenerator reportGenerator = new ReportGenerator();

    public AirportService() {
        syncQueueFromDatabase();
    }

    /**
     * Synchronizes in-memory priority queue from active MySQL records.
     */
    public void syncQueueFromDatabase() {
        priorityQueue.clear();
        List<Flight> dbFlights = flightDAO.getAllFlights();
        for (Flight f : dbFlights) {
            if (!f.getStatus().equalsIgnoreCase("Departed") && !f.getStatus().equalsIgnoreCase("Cancelled")) {
                priorityQueue.addFlight(f);
            }
        }
    }

    /**
     * 1. Add Flight: Validates, inserts into MySQL flights table, and adds to PriorityQueue.
     * Throws InvalidDataException (unchecked) if inputs are invalid.
     */
    public boolean addFlight(String flightNumber, String airline, String source, String destination, FlightPriority priority) {
        if (flightNumber == null || flightNumber.trim().isEmpty()) {
            throw new InvalidDataException("Validation Error: Flight number cannot be empty!");
        }
        if (source == null || source.trim().isEmpty() || destination == null || destination.trim().isEmpty()) {
            throw new InvalidDataException("Validation Error: Source and destination cities are required!");
        }

        Flight flight = new Flight(flightNumber.trim().toUpperCase(), airline.trim(),
                source.trim(), destination.trim(), priority);

        boolean inserted = flightDAO.addFlight(flight);
        if (inserted) {
            priorityQueue.addFlight(flight);
            FileExportUtil.saveBinaryAuditLog("Flight Added: " + flight.getFlightNumber(), "data/audit.log");
            return true;
        }
        return false;
    }

    /**
     * 2. View All Flights: Retrieves all records from MySQL.
     */
    public List<Flight> getAllFlights() {
        return flightDAO.getAllFlights();
    }

    /**
     * 3. Update Flight Status: Updates in MySQL and in priority queue.
     */
    public boolean updateFlightStatus(String flightNumber, String newStatus) {
        boolean updated = flightDAO.updateFlightStatus(flightNumber, newStatus);
        if (updated) {
            syncQueueFromDatabase();
            FileExportUtil.saveBinaryAuditLog("Status Updated for " + flightNumber + " to " + newStatus, "data/audit.log");
        }
        return updated;
    }

    /**
     * 4. Cancel Flight: Updates status to 'Cancelled' in MySQL.
     */
    public boolean cancelFlight(String flightNumber) {
        boolean cancelled = flightDAO.cancelFlight(flightNumber);
        if (cancelled) {
            syncQueueFromDatabase();
            FileExportUtil.saveBinaryAuditLog("Flight Cancelled: " + flightNumber, "data/audit.log");
        }
        return cancelled;
    }

    /**
     * 5. Add Passenger: Checks flight existence in MySQL, then inserts passenger record.
     */
    public boolean addPassenger(String name, String flightNumber, String seatNumber, int age) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Validation Error: Passenger name cannot be empty!");
        }
        if (age <= 0 || age > 120) {
            throw new InvalidDataException("Validation Error: Age must be between 1 and 120!");
        }

        // Verify flight exists in MySQL
        Flight flight = flightDAO.getFlightByNumber(flightNumber);
        if (flight == null) {
            System.err.println("Error: Flight " + flightNumber + " does not exist in MySQL database!");
            return false;
        }

        Passenger passenger = new Passenger(name.trim(), flightNumber.trim().toUpperCase(), seatNumber.trim().toUpperCase(), age);
        boolean added = passengerDAO.addPassenger(passenger);
        if (added) {
            FileExportUtil.saveBinaryAuditLog("Passenger " + name + " booked on " + flightNumber, "data/audit.log");
        }
        return added;
    }

    /**
     * 6. View Passengers: Retrieves passenger manifest from MySQL.
     */
    public List<Passenger> getAllPassengers() {
        return passengerDAO.getAllPassengers();
    }

    public List<Passenger> getPassengersByFlight(String flightNumber) {
        return passengerDAO.getPassengersByFlight(flightNumber);
    }

    /**
     * 7. Allocate Gate: Uses GateManager to assign an available gate, updates MySQL.
     * Demonstrates custom checked exception (AirportException).
     */
    public Gate allocateGateToFlight(String flightNumber, String preferredGate) throws AirportException {
        Flight flight = flightDAO.getFlightByNumber(flightNumber);
        if (flight == null) {
            throw new AirportException("Flight " + flightNumber + " not found in database!");
        }

        Gate allocated;
        if (preferredGate != null && !preferredGate.trim().isEmpty()) {
            allocated = gateManager.allocateGate(flight, preferredGate.trim().toUpperCase());
        } else {
            allocated = gateManager.allocateGate(flight);
        }

        // Update flight in local queue as well
        syncQueueFromDatabase();
        return allocated;
    }

    /**
     * 8. Manage Runway: Demonstrates Multithreading with multiple runways working simultaneously.
     */
    public void simulateRunwayOperations(String flightNumber, String operationType) {
        Flight flight = flightDAO.getFlightByNumber(flightNumber);
        if (flight == null) {
            System.out.println("Flight " + flightNumber + " not found!");
            return;
        }

        List<Runway> runways = resourceDAO.getAllRunways();
        if (runways.isEmpty()) {
            System.out.println("No runways found in system!");
            return;
        }

        // Select first available runway, or assign the first runway
        Runway selectedRunway = runways.stream()
                .filter(Runway::isAvailable)
                .findFirst()
                .orElse(runways.get(0));

        // Create and start Runway thread
        RunwayThread rThread = new RunwayThread(flight, selectedRunway, operationType, runwayController);
        System.out.println("\n[Multithreading] Launching runway operation thread for " + flight.getFlightNumber() + "...");
        rThread.start();

        try {
            // Wait for thread to complete to ensure demo output is clear
            rThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        syncQueueFromDatabase();
    }

    /**
     * 9. Manage Baggage: Demonstrates Producer-Consumer pattern with wait/notify.
     */
    public void simulateBaggageProducerConsumer(String flightNumber) {
        System.out.println("\n--- Initiating Producer-Consumer Baggage Simulation for Flight " + flightNumber + " ---");

        List<Baggage> sampleBags = new ArrayList<>();
        sampleBags.add(new Baggage("John Doe", flightNumber, 19.5));
        sampleBags.add(new Baggage("Alice Smith", flightNumber, 15.2));
        sampleBags.add(new Baggage("David Miller", flightNumber, 23.0));
        sampleBags.add(new Baggage("Sara Lee", flightNumber, 12.8));

        BaggageConveyorBelt belt = new BaggageConveyorBelt(3); // Small capacity to force wait/notify
        Thread producerThread = new Thread(new BaggageProducer(belt, sampleBags, baggageDAO), "Producer-Thread");
        Thread consumerThread = new Thread(new BaggageConsumer(belt, baggageDAO), "Consumer-Thread");

        producerThread.start();
        consumerThread.start();

        try {
            producerThread.join();
            consumerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("--- Baggage Producer-Consumer Demonstration Completed ---\n");
    }

    /**
     * 10. View Flight Reports: Uses Java Streams and Lambdas.
     */
    public void displayFlightReports() {
        List<Flight> flights = flightDAO.getAllFlights();
        reportGenerator.generateFlightStatusReport(flights);
    }

    /**
     * 11. View Destination Reports & Statistics: Uses Java Streams.
     */
    public void displayDestinationReports() {
        List<Flight> flights = flightDAO.getAllFlights();
        reportGenerator.generateTopDestinationsReport(flights);

        List<Baggage> baggage = baggageDAO.getAllBaggage();
        reportGenerator.generateBaggageStatistics(baggage);
    }

    public FlightPriorityQueue<Flight> getPriorityQueue() {
        return priorityQueue;
    }

    public AircraftManager getAircraftManager() {
        return aircraftManager;
    }

    public ResourceDAO getResourceDAO() {
        return resourceDAO;
    }

    public BaggageDAO getBaggageDAO() {
        return baggageDAO;
    }
}
