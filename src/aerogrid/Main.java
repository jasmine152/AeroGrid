package aerogrid;

import aerogrid.database.DatabaseConnection;
import aerogrid.exceptions.AirportException;
import aerogrid.exceptions.InvalidDataException;
import aerogrid.model.Flight;
import aerogrid.model.FlightPriority;
import aerogrid.model.Gate;
import aerogrid.model.Passenger;
import aerogrid.service.AirportService;
import aerogrid.utilities.ConfigReaderUtil;

import java.util.List;
import java.util.Scanner;


/**
 * Main application entry point for AeroGrid: Airport Ground Operations Control Console.
 * Demonstrates:
 * - Interactive Console UI
 * - Scanner Input
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static AirportService airportService;

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("      AEROGRID: AIRPORT GROUND OPERATIONS CONTROL CONSOLE         ");
        System.out.println("==================================================================");

        // 1. Read configuration using StreamTokenizer 
        ConfigReaderUtil config = new ConfigReaderUtil("data/aerogrid.cfg");
        String airportName = config.getString("airport_name", "AeroGrid International Airport");
        System.out.println("Initializing system for: " + airportName);

        // 2. Test and establish MySQL Database Connection 
        System.out.print("Connecting to MySQL Database ('" + DatabaseConnection.getDbName() + "')... ");
        boolean dbConnected = DatabaseConnection.testConnection();

        if (dbConnected) {
            System.out.println("[SUCCESS]");
            System.out.println("Database connection successful.");
            // Auto-ensure tables exist in MySQL
            DatabaseConnection.initializeDatabaseTables();
        } else {
            System.out.println("[WARNING]");
            System.out.println("Database connection failed! Unable to reach MySQL server at " + DatabaseConnection.getJdbcUrl());
            System.out.println("Tip: Check 'data/aerogrid.cfg' to update your MySQL username/password, or start MySQL Server.");
            System.out.println("The console will still run, but database inserts will need MySQL active.");
        }

        // 3. Initialize Airport Service
        airportService = new AirportService();
        if (dbConnected) {
            airportService.getResourceDAO().seedDefaultResources();
        }

        System.out.println("\nSystem Ready. Welcome to AeroGrid Ground Operations Console.\n");

        // 4. Main Menu Loop
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = readIntChoice("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        handleAddFlight();
                        break;
                    case 2:
                        handleViewAllFlights();
                        break;
                    case 3:
                        handleUpdateFlightStatus();
                        break;
                    case 4:
                        handleCancelFlight();
                        break;
                    case 5:
                        handleAddPassenger();
                        break;
                    case 6:
                        handleViewPassengers();
                        break;
                    case 7:
                        handleAllocateGate();
                        break;
                    case 8:
                        handleManageRunway();
                        break;
                    case 9:
                        handleManageBaggage();
                        break;
                    case 10:
                        handleViewFlightReports();
                        break;
                    case 11:
                        handleViewDestinationReports();
                        break;
                    case 12:
                        System.out.println("\nShutting down AeroGrid Control Console. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please select an option between 1 and 12.");
                }
            } catch (InvalidDataException e) {
                System.err.println("Validation Error: " + e.getMessage());
            } catch (AirportException e) {
                System.err.println("Airport Operation Exception: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Unexpected Error: " + e.getMessage());
            }

            if (running) {
                System.out.println("\nPress ENTER to continue...");
                scanner.nextLine();
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n========== AEROGRID AIRPORT MANAGEMENT ==========");
        System.out.println("1.  Add Flight");
        System.out.println("2.  View All Flights");
        System.out.println("3.  Update Flight Status");
        System.out.println("4.  Cancel Flight");
        System.out.println("5.  Add Passenger");
        System.out.println("6.  View Passengers");
        System.out.println("7.  Allocate Gate");
        System.out.println("8.  Manage Runway");
        System.out.println("9.  Manage Baggage");
        System.out.println("10. View Flight Reports");
        System.out.println("11. View Destination Reports");
        System.out.println("12. Exit");
        System.out.println("==================================================");
    }

    // --- Menu Handler Methods ---

    private static void handleAddFlight() {
        System.out.println("\n--- [1. Add New Flight] ---");
        System.out.print("Enter Flight Number (e.g., AI-101): ");
        String flightNumber = scanner.nextLine().trim();

        System.out.print("Enter Airline Name (e.g., Air India): ");
        String airline = scanner.nextLine().trim();

        System.out.print("Enter Source City (e.g., Delhi): ");
        String source = scanner.nextLine().trim();

        System.out.print("Enter Destination City (e.g., Mumbai): ");
        String destination = scanner.nextLine().trim();

        System.out.println("Select Priority Level:");
        System.out.println(" 1. Emergency (Highest Priority)");
        System.out.println(" 2. VIP");
        System.out.println(" 3. Normal");
        System.out.println(" 4. Cargo");
        int prioChoice = readIntChoice("Enter priority option [1-4]: ");

        FlightPriority priority = FlightPriority.NORMAL;
        if (prioChoice == 1) priority = FlightPriority.EMERGENCY;
        else if (prioChoice == 2) priority = FlightPriority.VIP;
        else if (prioChoice == 3) priority = FlightPriority.NORMAL;
        else if (prioChoice == 4) priority = FlightPriority.CARGO;

        boolean success = airportService.addFlight(flightNumber, airline, source, destination, priority);
        if (success) {
            System.out.println("\nFlight added successfully!");
            System.out.println("Flight Number: " + flightNumber.toUpperCase());
            System.out.println("Data saved successfully in MySQL database (Table: flights).");
        } else {
            System.out.println("Failed to add flight. Please check database connectivity or duplicate flight numbers.");
        }
    }

    private static void handleViewAllFlights() {
        System.out.println("\n--- [2. View All Flights] ---");
        List<Flight> flights = airportService.getAllFlights();
        if (flights.isEmpty()) {
            System.out.println("No records found in database.");
        } else {
            System.out.println("Data retrieved successfully from MySQL database (Table: flights):\n");
            System.out.println("------------------------------------------------------------------------------------------------------");
            System.out.printf("%-5s | %-10s | %-15s | %-12s | %-12s | %-11s | %-10s | %-6s%n",
                    "ID", "Flight No", "Airline", "Source", "Destination", "Priority", "Status", "Gate");
            System.out.println("------------------------------------------------------------------------------------------------------");
            for (Flight f : flights) {
                System.out.printf("%-5d | %-10s | %-15s | %-12s | %-12s | %-11s | %-10s | %-6s%n",
                        f.getFlightId(), f.getFlightNumber(), f.getAirline(), f.getSource(),
                        f.getDestination(), f.getPriority().getDisplayName(), f.getStatus(),
                        (f.getGateNumber() != null ? f.getGateNumber() : "None"));
            }
            System.out.println("------------------------------------------------------------------------------------------------------");
            System.out.println("Total Flights: " + flights.size());
        }
    }

    private static void handleUpdateFlightStatus() {
        System.out.println("\n--- [3. Update Flight Status] ---");
        System.out.print("Enter Flight Number to update (e.g., AI-101): ");
        String flightNumber = scanner.nextLine().trim();

        System.out.println("Select New Status:");
        System.out.println(" 1. Scheduled\n 2. Boarding\n 3. Departed\n 4. Delayed\n 5. Cancelled");
        int statusChoice = readIntChoice("Choose status [1-5]: ");

        String statusStr = "Scheduled";
        switch (statusChoice) {
            case 1: statusStr = "Scheduled"; break;
            case 2: statusStr = "Boarding"; break;
            case 3: statusStr = "Departed"; break;
            case 4: statusStr = "Delayed"; break;
            case 5: statusStr = "Cancelled"; break;
        }

        boolean updated = airportService.updateFlightStatus(flightNumber, statusStr);
        if (updated) {
            System.out.println("\nRecord updated successfully.");
            System.out.println("Flight " + flightNumber.toUpperCase() + " status updated to '" + statusStr + "'.");
            System.out.println("Data saved successfully in MySQL database (Table: flights).");
        } else {
            System.out.println("Update failed. Flight not found or database error.");
        }
    }

    private static void handleCancelFlight() {
        System.out.println("\n--- [4. Cancel Flight] ---");
        System.out.print("Enter Flight Number to cancel: ");
        String flightNumber = scanner.nextLine().trim();

        boolean cancelled = airportService.cancelFlight(flightNumber);
        if (cancelled) {
            System.out.println("\nRecord updated successfully.");
            System.out.println("Flight " + flightNumber.toUpperCase() + " has been cancelled.");
            System.out.println("Data saved successfully in MySQL database (Table: flights).");
        } else {
            System.out.println("Cancellation failed. Flight not found or database error.");
        }
    }

    private static void handleAddPassenger() {
        System.out.println("\n--- [5. Add Passenger] ---");
        System.out.print("Enter Passenger Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter Flight Number (e.g., AI-101): ");
        String flightNumber = scanner.nextLine().trim();

        System.out.print("Enter Seat Number (e.g., 14B): ");
        String seatNumber = scanner.nextLine().trim();

        int age = readIntChoice("Enter Passenger Age: ");

        boolean added = airportService.addPassenger(name, flightNumber, seatNumber, age);
        if (added) {
            System.out.println("\nRecord inserted successfully.");
            System.out.println("Passenger '" + name + "' added and assigned to Flight " + flightNumber.toUpperCase());
            System.out.println("Data saved successfully in MySQL database (Table: passengers).");
        } else {
            System.out.println("Failed to add passenger. Please verify that Flight " + flightNumber + " exists in MySQL.");
        }
    }

    private static void handleViewPassengers() {
        System.out.println("\n--- [6. View Passengers] ---");
        System.out.print("Enter Flight Number to view (or press ENTER for all passengers): ");
        String flightNumber = scanner.nextLine().trim();

        List<Passenger> passengers;
        if (flightNumber.isEmpty()) {
            passengers = airportService.getAllPassengers();
        } else {
            passengers = airportService.getPassengersByFlight(flightNumber);
        }

        if (passengers.isEmpty()) {
            System.out.println("No records found in database.");
        } else {
            System.out.println("Data retrieved successfully from MySQL database (Table: passengers):\n");
            System.out.println("--------------------------------------------------------------------------------");
            System.out.printf("%-5s | %-20s | %-12s | %-8s | %-5s%n", "ID", "Passenger Name", "Flight", "Seat", "Age");
            System.out.println("--------------------------------------------------------------------------------");
            for (Passenger p : passengers) {
                System.out.printf("%-5d | %-20s | %-12s | %-8s | %-5d%n",
                        p.getPassengerId(), p.getName(), p.getFlightNumber(), p.getSeatNumber(), p.getAge());
            }
            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("Total Passengers: " + passengers.size());
        }
    }

    private static void handleAllocateGate() throws AirportException {
        System.out.println("\n--- [7. Allocate Gate] ---");
        System.out.print("Enter Flight Number: ");
        String flightNumber = scanner.nextLine().trim();

        System.out.print("Enter Preferred Gate (leave blank for automatic allocation): ");
        String preferred = scanner.nextLine().trim();

        Gate allocatedGate = airportService.allocateGateToFlight(flightNumber, preferred);
        System.out.println("\nRecord updated successfully.");
        System.out.println("Gate " + allocatedGate.getGateNumber() + " successfully allocated to Flight " + flightNumber.toUpperCase());
        System.out.println("Data saved successfully in MySQL database (Tables: gate_allocations, gates, flights).");
    }

    private static void handleManageRunway() {
        System.out.println("\n--- [8. Manage Runway (Multithreading Simulation)] ---");
        System.out.print("Enter Flight Number: ");
        String flightNumber = scanner.nextLine().trim();

        System.out.println("Select Operation Type:\n 1. Takeoff\n 2. Landing");
        int op = readIntChoice("Choose operation [1-2]: ");
        String opType = (op == 2) ? "Landing" : "Takeoff";

        airportService.simulateRunwayOperations(flightNumber, opType);
        System.out.println("Data saved successfully in MySQL database (Table: runway_operations).");
    }

    private static void handleManageBaggage() {
        System.out.println("\n--- [9. Manage Baggage (Producer-Consumer Multithreading)] ---");
        System.out.print("Enter Flight Number: ");
        String flightNumber = scanner.nextLine().trim();

        airportService.simulateBaggageProducerConsumer(flightNumber);
        System.out.println("Data saved successfully in MySQL database (Table: baggage).");
    }

    private static void handleViewFlightReports() {
        System.out.println("\n--- [10. Flight Reports (Java Streams)] ---");
        airportService.displayFlightReports();
    }

    private static void handleViewDestinationReports() {
        System.out.println("\n--- [11. Destination Reports & Baggage Statistics] ---");
        airportService.displayDestinationReports();
    }

    private static int readIntChoice(String prompt) {
        System.out.print(prompt);
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Invalid number. " + prompt);
            }
        }
    }
}
