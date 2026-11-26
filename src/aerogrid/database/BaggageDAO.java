package aerogrid.database;

import aerogrid.model.Baggage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Baggage handling in MySQL.
 */
public class BaggageDAO {

    /**
     * INSERT a baggage record into the baggage table.
     */
    public boolean addBaggage(Baggage baggage) {
        String sql = "INSERT INTO baggage (passenger_name, flight_number, weight, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, baggage.getPassengerName());
            pstmt.setString(2, baggage.getFlightNumber());
            pstmt.setDouble(3, baggage.getWeight());
            pstmt.setString(4, baggage.getStatus());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        baggage.setBaggageId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Database Error [addBaggage]: " + e.getMessage());
        }
        return false;
    }

    /**
     * RETRIEVE all baggage records from MySQL.
     */
    public List<Baggage> getAllBaggage() {
        List<Baggage> list = new ArrayList<>();
        String sql = "SELECT * FROM baggage ORDER BY baggage_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Baggage(
                        rs.getInt("baggage_id"),
                        rs.getString("passenger_name"),
                        rs.getString("flight_number"),
                        rs.getDouble("weight"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Database Error [getAllBaggage]: " + e.getMessage());
        }
        return list;
    }

    /**
     * UPDATE baggage handling status in MySQL.
     */
    public boolean updateBaggageStatus(int baggageId, String newStatus) {
        String sql = "UPDATE baggage SET status = ? WHERE baggage_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, baggageId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database Error [updateBaggageStatus]: " + e.getMessage());
            return false;
        }
    }
}
