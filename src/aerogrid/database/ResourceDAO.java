package aerogrid.database;

import aerogrid.model.Gate;
import aerogrid.model.Runway;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Gates, Runways, and Resource Allocation logs in MySQL.
 */
public class ResourceDAO {

    /**
     * Seeds initial gates and runways into MySQL if the tables are empty.
     */
    public void seedDefaultResources() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Check if gates exist
            ResultSet rsGates = stmt.executeQuery("SELECT COUNT(*) FROM gates");
            if (rsGates.next() && rsGates.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO gates (gate_number, terminal, is_available) VALUES " +
                        "('G1', 'T1', TRUE), ('G2', 'T1', TRUE), ('G3', 'T2', TRUE), ('G4', 'T2', TRUE)");
            }

            // Check if runways exist
            ResultSet rsRunways = stmt.executeQuery("SELECT COUNT(*) FROM runways");
            if (rsRunways.next() && rsRunways.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO runways (runway_id, runway_name, is_available) VALUES " +
                        "('R-09L', 'Runway 09 Left (North)', TRUE), ('R-27R', 'Runway 27 Right (South)', TRUE)");
            }

        } catch (SQLException e) {
            System.err.println("Notice [seedDefaultResources]: " + e.getMessage());
        }
    }

    /**
     * RETRIEVE all gates from MySQL.
     */
    public List<Gate> getAllGates() {
        List<Gate> gates = new ArrayList<>();
        String sql = "SELECT * FROM gates ORDER BY gate_number";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                gates.add(new Gate(
                        rs.getString("gate_number"),
                        rs.getString("terminal"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getAllGates]: " + e.getMessage());
        }
        return gates;
    }

    /**
     * RETRIEVE all runways from MySQL.
     */
    public List<Runway> getAllRunways() {
        List<Runway> runways = new ArrayList<>();
        String sql = "SELECT * FROM runways ORDER BY runway_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                runways.add(new Runway(
                        rs.getString("runway_id"),
                        rs.getString("runway_name"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getAllRunways]: " + e.getMessage());
        }
        return runways;
    }

    /**
     * UPDATE gate availability status in MySQL.
     */
    public boolean updateGateAvailability(String gateNumber, boolean isAvailable) {
        String sql = "UPDATE gates SET is_available = ? WHERE gate_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, isAvailable);
            pstmt.setString(2, gateNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [updateGateAvailability]: " + e.getMessage());
            return false;
        }
    }

    /**
     * UPDATE runway availability status in MySQL.
     */
    public boolean updateRunwayAvailability(String runwayId, boolean isAvailable) {
        String sql = "UPDATE runways SET is_available = ? WHERE runway_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, isAvailable);
            pstmt.setString(2, runwayId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [updateRunwayAvailability]: " + e.getMessage());
            return false;
        }
    }

    /**
     * LOG gate allocation in the gate_allocations table and update flights table.
     */
    public boolean logGateAllocation(String flightNumber, String gateNumber) {
        String sql = "INSERT INTO gate_allocations (flight_number, gate_number) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightNumber);
            pstmt.setString(2, gateNumber);
            pstmt.executeUpdate();

            // Also update flight record with the gate number
            new FlightDAO().updateFlightGate(flightNumber, gateNumber);
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error [logGateAllocation]: " + e.getMessage());
            return false;
        }
    }

    /**
     * LOG runway operation in runway_operations table.
     */
    public boolean logRunwayOperation(String flightNumber, String runwayName, String operationType, String status) {
        String sql = "INSERT INTO runway_operations (flight_number, runway_name, operation_type, status) " +
                     "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightNumber);
            pstmt.setString(2, runwayName);
            pstmt.setString(3, operationType);
            pstmt.setString(4, status);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [logRunwayOperation]: " + e.getMessage());
            return false;
        }
    }
}
