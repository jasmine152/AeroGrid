package aerogrid.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


/**
 * Reusable Database Connection Manager for MySQL using JDBC.
 * Connects to MySQL database named 'aerogrid' using MySQL Connector/J driver.
 */
public class DatabaseConnection {

    // Default connection parameters (can be overridden by data/aerogrid.cfg)
    private static String dbHost = "localhost";
    private static String dbPort = "3306";
    private static String dbName = "aerogrid";
    private static String dbUser = "root";
    private static String dbPassword = "root";

    private static boolean driverLoaded = false;

    static {
        loadConfiguration();
        try {
            // Register MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            System.err.println("WARNING: MySQL JDBC Driver (mysql-connector-j) not found on classpath!");
            System.err.println("Please ensure mysql-connector-j.jar is inside the lib/ folder.");
        }
    }
    public static boolean isDriverLoaded() {
    return driverLoaded;
}

    /**
     * Loads database credentials from configuration file if available.
     */
    private static void loadConfiguration() {
        File cfgFile = new File("data/aerogrid.cfg");
        if (cfgFile.exists()) {
            try (java.util.Scanner sc = new java.util.Scanner(cfgFile)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    String[] parts = line.split("\\s+");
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
            } catch (Exception ignored) {}
        }
    }

    /**
     * Constructs and returns the JDBC URL.
     */
    public static String getJdbcUrl() {
        return "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName +
               "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    /**
     * Establishes and returns an active reusable MySQL JDBC Connection.
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), dbUser, dbPassword);
    }

    /**
     * Tests if the MySQL database is reachable.
     */
public static boolean testConnection() {
    try (Connection conn = getConnection()) {

        System.out.println("MySQL Connected Successfully!");
        System.out.println("Database: " + dbName);

        return conn != null && !conn.isClosed();

    } catch (SQLException e) {

        System.out.println("MySQL Connection Failed!");
        e.printStackTrace();

        return false;
    }
}

    /**
     * Automatically ensures all required tables exist in MySQL on application startup.
     */
    public static void initializeDatabaseTables() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Table: aircraft
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS aircraft (" +
                    "aircraft_id VARCHAR(20) PRIMARY KEY, " +
                    "model VARCHAR(50) NOT NULL, " +
                    "aircraft_type VARCHAR(30) NOT NULL, " +
                    "capacity INT NOT NULL, " +
                    "airline VARCHAR(50) NOT NULL)");

            // Table: gates
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS gates (" +
                    "gate_number VARCHAR(10) PRIMARY KEY, " +
                    "terminal VARCHAR(10) NOT NULL, " +
                    "is_available BOOLEAN DEFAULT TRUE)");

            // Table: runways
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS runways (" +
                    "runway_id VARCHAR(10) PRIMARY KEY, " +
                    "runway_name VARCHAR(50) NOT NULL, " +
                    "is_available BOOLEAN DEFAULT TRUE)");

            // Table: flights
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

            // Table: passengers
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS passengers (" +
                    "passenger_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "seat_number VARCHAR(10) NOT NULL, " +
                    "age INT NOT NULL)");

            // Table: baggage
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS baggage (" +
                    "baggage_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "passenger_name VARCHAR(100) NOT NULL, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "weight DOUBLE NOT NULL, " +
                    "status VARCHAR(30) NOT NULL DEFAULT 'Checked-In')");

            // Table: gate_allocations
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS gate_allocations (" +
                    "allocation_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "flight_number VARCHAR(20) NOT NULL, " +
                    "gate_number VARCHAR(10) NOT NULL, " +
                    "allocated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // Table: runway_operations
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

    // Setters for dynamic credential configuration if needed
    public static void setDbCredentials(String user, String password) {
        dbUser = user;
        dbPassword = password;
    }

    public static String getDbUser() { return dbUser; }
    public static String getDbName() { return dbName; }
    public static String getDbHost() { return dbHost; }
    public static String getDbPort() { return dbPort; }
}
