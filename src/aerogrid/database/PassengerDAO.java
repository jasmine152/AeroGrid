package aerogrid.database;

import aerogrid.model.Passenger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Passenger entity in MySQL.
 */
public class PassengerDAO {

    /**
     * INSERT a new passenger into the passengers table.
     */
    public boolean addPassenger(Passenger passenger) {
        String sql = "INSERT INTO passengers (name, flight_number, seat_number, age) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, passenger.getName());
            pstmt.setString(2, passenger.getFlightNumber());
            pstmt.setString(3, passenger.getSeatNumber());
            pstmt.setInt(4, passenger.getAge());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        passenger.setPassengerId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Database Error [addPassenger]: " + e.getMessage());
        }
        return false;
    }

    /**
     * RETRIEVE all passengers from MySQL.
     */
    public List<Passenger> getAllPassengers() {
        List<Passenger> list = new ArrayList<>();
        String sql = "SELECT * FROM passengers ORDER BY passenger_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToPassenger(rs));
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getAllPassengers]: " + e.getMessage());
        }
        return list;
    }

    /**
     * RETRIEVE passengers booked on a specific flight.
     */
    public List<Passenger> getPassengersByFlight(String flightNumber) {
        List<Passenger> list = new ArrayList<>();
        String sql = "SELECT * FROM passengers WHERE flight_number = ? ORDER BY seat_number";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, flightNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPassenger(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getPassengersByFlight]: " + e.getMessage());
        }
        return list;
    }

    private Passenger mapResultSetToPassenger(ResultSet rs) throws SQLException {
        return new Passenger(
                rs.getInt("passenger_id"),
                rs.getString("name"),
                rs.getString("flight_number"),
                rs.getString("seat_number"),
                rs.getInt("age")
        );
    }
}
