package aerogrid.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

/**
 * Manages the MySQL database connection using JDBC.
 */
public class DatabaseConnection {

    // Default connection settings (updated from data/aerogrid.cfg if present)
    private static String dbHost = "localhost";
    private static String dbPort = "3306";
    private static String dbName = "aerogrid";
    private static String dbUser = "root";
    private static String dbPassword = "root";

    static {
        loadConfiguration();
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("WARNING: MySQL JDBC Driver (mysql-connector-j) not found on classpath!");
            System.err.println("Please ensure mysql-connector-j.jar is inside the lib/ folder.");
        }
    }

    /**
     * Reads database settings from data/aerogrid.cfg if the file exists.
     */
    private static void loadConfiguration() {
        File cfgFile = new File("data/aerogrid.cfg");
        if (!cfgFile.exists()) {
            return;
        }

        try (Scanner sc = new Scanner(cfgFile)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(" ");
                if (parts.length >= 2) {
                    String key = parts[0].toLowerCase();
                    String val = parts[1];
                    if (key.equals("db_host")) dbHost = val;
                    else if (key.equals("db_port")) dbPort = val;
                    else if (key.equals("db_name")) dbName = val;
                    else if (key.equals("db_user")) dbUser = val;
                    else if (key.equals("db_password")) dbPassword = val.equals("\"\"") ? "" : val;
                }
            }
        } catch (Exception e) {
            System.err.println("Notice: Could not read database config file: " + e.getMessage());
        }
    }

    /**
     * Builds and returns the MySQL JDBC URL.
     */
    public static String getJdbcUrl() {
        return "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName +
               "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    /**
     * Opens and returns a connection to the MySQL database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), dbUser, dbPassword);
    }

    /**
     * Checks if the MySQL database is reachable.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Creates required tables in MySQL if they do not already exist.
     */
    public static void initializeDatabaseTables() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS aircraft (" +
                    "aircraft_id VARCHAR(20) PRIMARY KEY, " +
                    "model VARCHAR(50) NOT NULL, " +
                    "aircraft_type VARCHAR(30) NOT NULL, " +
                    "capacity INT NOT NULL, " +
                    "airline VARCHAR(50) NOT NULL)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS gates (" +
                    "gate_number VARCHAR(10) PRIMARY KEY, " +
                    "terminal VARCHAR(10) NOT NULL, " +
                    "is_available BOOLEAN DEFAULT TRUE)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS runways (" +
                    "runway_id VARCHAR(10) PRIMARY KEY, " +
                    "runway_name VARCHAR(50) NOT NULL, " +
                    "is_available BOOLEAN DEFAULT TRUE)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS flights (" +
                    "flight_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "flight_number VARCHAR(20) NOT NULL UNIQUE, " +
                    "airline VARCHAR(50) NOT NULL, " +
                    "source VARCHAR(50) NOT NULL, " +
                    "destination VARCHAR(50) NOT NULL, " +
                    "priority VARCHAR(20) NOT NULL, " +
                    "status VARCHAR(20) NOT NULL DEFAULT 'Scheduled', " +
                    "gate_number VARCHAR(10) NULL, " +
                    "runway_id VARCHAR(10) NULL)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS passengers (" +
                    "passenger_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "seat_number VARCHAR(10) NOT NULL, " +
                    "age INT NOT NULL)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS baggage (" +
                    "baggage_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "passenger_name VARCHAR(100) NOT NULL, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "weight DOUBLE NOT NULL, " +
                    "status VARCHAR(30) NOT NULL DEFAULT 'Checked-In')");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS gate_allocations (" +
                    "allocation_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "gate_number VARCHAR(10) NOT NULL, " +
                    "allocated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS runway_operations (" +
                    "operation_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "runway_name VARCHAR(50) NOT NULL, " +
                    "operation_type VARCHAR(20) NOT NULL, " +
                    "status VARCHAR(20) NOT NULL, " +
                    "operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

        } catch (SQLException e) {
            System.err.println("Notice during database initialization: " + e.getMessage());
        }
    }

    public static String getDbName() {
        return dbName;
    }
}
