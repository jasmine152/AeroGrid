package aerogrid.utilities;

import aerogrid.model.Flight;
import aerogrid.model.FlightPriority;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * File management utility demonstrating Byte and Character Streams, and CSV operations.
 * Demonstrates:
 * - File Handling (Syllabus #29)
 * - Byte Streams (FileOutputStream, FileInputStream) (Syllabus #30)
 * - Character Streams (FileWriter, BufferedReader, FileReader) (Syllabus #30)
 * - CSV File Handling (Syllabus #31)
 */
public class FileExportUtil {

    /**
     * Exports flight records to a CSV file using Character Stream (FileWriter).
     * Demonstrates Character Stream & CSV Handling (Syllabus #30, #31).
     */
    public static boolean exportFlightsToCsv(List<Flight> flights, String filePath) {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (FileWriter writer = new FileWriter(file)) {
            // Write CSV Header
            writer.write("flight_number,airline,source,destination,priority,status,gate_number\n");

            // Write Flight records
            for (Flight f : flights) {
                String line = String.format("%s,%s,%s,%s,%s,%s,%s\n",
                        f.getFlightNumber(),
                        f.getAirline(),
                        f.getSource(),
                        f.getDestination(),
                        f.getPriority().getDisplayName(),
                        f.getStatus(),
                        (f.getGateNumber() != null ? f.getGateNumber() : "None"));
                writer.write(line);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting flights to CSV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads and parses flight records from a CSV file using Character Stream (BufferedReader/FileReader).
     * Demonstrates Character Stream & CSV Parsing (Syllabus #30, #31).
     */
    public static List<Flight> importFlightsFromCsv(String filePath) {
        List<Flight> flights = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return flights;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false; // Skip CSV header
                    continue;
                }
                String[] tokens = line.split(",");
                if (tokens.length >= 6) {
                    String flightNumber = tokens[0].trim();
                    String airline = tokens[1].trim();
                    String source = tokens[2].trim();
                    String destination = tokens[3].trim();
                    FlightPriority priority = FlightPriority.fromString(tokens[4].trim());
                    String status = tokens[5].trim();
                    String gate = tokens.length > 6 ? tokens[6].trim() : null;

                    Flight f = new Flight(0, flightNumber, airline, source, destination, priority, status, gate, null);
                    flights.add(f);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading flights from CSV: " + e.getMessage());
        }
        return flights;
    }

    /**
     * Saves binary operational audit logs using Byte Stream (FileOutputStream).
     * Demonstrates Byte Stream output .
     */
    public static boolean saveBinaryAuditLog(String logMessage, String binaryFilePath) {
        File file = new File(binaryFilePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file, true)) {
            byte[] bytes = (logMessage + "\n").getBytes();
            fos.write(bytes);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing binary audit log: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads binary audit logs using Byte Stream (FileInputStream).
     * Demonstrates Byte Stream input (Syllabus #30).
     */
    public static String readBinaryAuditLog(String binaryFilePath) {
        File file = new File(binaryFilePath);
        if (!file.exists()) {
            return "No audit log file found.";
        }

        StringBuilder sb = new StringBuilder();
        try (FileInputStream fis = new FileInputStream(file)) {
            int byteRead;
            while ((byteRead = fis.read()) != -1) {
                sb.append((char) byteRead);
            }
        } catch (IOException e) {
            System.err.println("Error reading binary audit log: " + e.getMessage());
        }
        return sb.toString();
    }
}
