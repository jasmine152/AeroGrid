package aerogrid.database;

import aerogrid.model.Flight;
import aerogrid.model.FlightPriority;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Flight entity in MySQL.
 */
public class FlightDAO {

    /**
     * INSERT a new flight into the flights table.
     */
    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, airline, source, destination, priority, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, flight.getFlightNumber());
            pstmt.setString(2, flight.getAirline());
            pstmt.setString(3, flight.getSource());
            pstmt.setString(4, flight.getDestination());
            pstmt.setString(5, flight.getPriority().getDisplayName());
            pstmt.setString(6, flight.getStatus());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        flight.setFlightId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Database Error [addFlight]: " + e.getMessage());
        }
        return false;
    }

    /**
     * RETRIEVE all flights from MySQL.
     */
    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY flight_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getAllFlights]: " + e.getMessage());
        }
        return flights;
    }

    /**
     * RETRIEVE a single flight by its flight number.
     */
    public Flight getFlightByNumber(String flightNumber) {
        String sql = "SELECT * FROM flights WHERE flight_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFlight(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getFlightByNumber]: " + e.getMessage());
        }
        return null;
    }

    /**
     * UPDATE flight status in MySQL.
     */
    public boolean updateFlightStatus(String flightNumber, String newStatus) {
        String sql = "UPDATE flights SET status = ? WHERE flight_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setString(2, flightNumber);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [updateFlightStatus]: " + e.getMessage());
            return false;
        }
    }

    /**
     * UPDATE allocated gate for a flight in MySQL.
     */
    public boolean updateFlightGate(String flightNumber, String gateNumber) {
        String sql = "UPDATE flights SET gate_number = ? WHERE flight_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, gateNumber);
            pstmt.setString(2, flightNumber);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [updateFlightGate]: " + e.getMessage());
            return false;
        }
    }

    /**
     * CANCEL a flight by setting its status to 'Cancelled' in MySQL.
     */
    public boolean cancelFlight(String flightNumber) {
        return updateFlightStatus(flightNumber, "Cancelled");
    }

    /**
     * DELETE a flight record permanently from MySQL.
     */
    public boolean deleteFlight(String flightNumber) {
        String sql = "DELETE FROM flights WHERE flight_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [deleteFlight]: " + e.getMessage());
            return false;
        }
    }

    // --- Method Overloading Demonstration (Syllabus #8) ---

    /**
     * Overloaded method 1: Search flights by query string (flight number or airline).
     */
    public List<Flight> searchFlights(String query) {
        List<Flight> results = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE flight_number LIKE ? OR airline LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String param = "%" + query + "%";
            pstmt.setString(1, param);
            pstmt.setString(2, param);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToFlight(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Error [searchFlights]: " + e.getMessage());
        }
        return results;
    }

    /**
     * Overloaded method 2: Search flights by route (source AND destination).
     */
    public List<Flight> searchFlights(String source, String destination) {
        List<Flight> results = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE source = ? AND destination = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, source);
            pstmt.setString(2, destination);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToFlight(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Error [searchFlights by route]: " + e.getMessage());
        }
        return results;
    }

    /**
     * Helper to map a ResultSet row to a Flight object.
     */
    private Flight mapResultSetToFlight(ResultSet rs) throws SQLException {
        int id = rs.getInt("flight_id");
        String number = rs.getString("flight_number");
        String airline = rs.getString("airline");
        String source = rs.getString("source");
        String dest = rs.getString("destination");
        String prioStr = rs.getString("priority");
        String status = rs.getString("status");
        String gate = rs.getString("gate_number");
        String runway = rs.getString("runway_id");

        FlightPriority priority = FlightPriority.fromString(prioStr);
        return new Flight(id, number, airline, source, dest, priority, status, gate, runway);
    }
}
