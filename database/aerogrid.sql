-- ===============================================================
-- AeroGrid: Airport Ground Operations Control Console
-- Database Setup Script for MySQL Workbench
-- ===============================================================

-- 1. Create Database
CREATE DATABASE IF NOT EXISTS aerogrid;
USE aerogrid;

-- 2. Drop existing tables if re-running (in proper foreign key order)
DROP TABLE IF EXISTS runway_operations;
DROP TABLE IF EXISTS gate_allocations;
DROP TABLE IF EXISTS baggage;
DROP TABLE IF EXISTS passengers;
DROP TABLE IF EXISTS flights;
DROP TABLE IF EXISTS runways;
DROP TABLE IF EXISTS gates;
DROP TABLE IF EXISTS aircraft;

-- 3. Table: aircraft (Airport Fleet)
CREATE TABLE aircraft (
    aircraft_id VARCHAR(20) PRIMARY KEY,
    model VARCHAR(50) NOT NULL,
    aircraft_type VARCHAR(30) NOT NULL,
    capacity INT NOT NULL,
    airline VARCHAR(50) NOT NULL
);

-- 4. Table: gates (Airport Boarding Gates)
CREATE TABLE gates (
    gate_number VARCHAR(10) PRIMARY KEY,
    terminal VARCHAR(10) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE
);

-- 5. Table: runways (Airport Runways)
CREATE TABLE runways (
    runway_id VARCHAR(10) PRIMARY KEY,
    runway_name VARCHAR(50) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE
);

-- 6. Table: flights (Flight Schedules and Ground Operations)
CREATE TABLE flights (
    flight_id INT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(20) NOT NULL UNIQUE,
    airline VARCHAR(50) NOT NULL,
    source VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Scheduled',
    gate_number VARCHAR(10) NULL,
    runway_id VARCHAR(10) NULL,
    FOREIGN KEY (gate_number) REFERENCES gates(gate_number) ON DELETE SET NULL,
    FOREIGN KEY (runway_id) REFERENCES runways(runway_id) ON DELETE SET NULL
);

-- 7. Table: passengers (Passenger Manifest)
CREATE TABLE passengers (
    passenger_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    flight_number VARCHAR(20) NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    age INT NOT NULL,
    FOREIGN KEY (flight_number) REFERENCES flights(flight_number) ON DELETE CASCADE
);

-- 8. Table: baggage (Baggage Handling System)
CREATE TABLE baggage (
    baggage_id INT AUTO_INCREMENT PRIMARY KEY,
    passenger_name VARCHAR(100) NOT NULL,
    flight_number VARCHAR(20) NOT NULL,
    weight DOUBLE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Checked-In'
);

-- 9. Table: gate_allocations (Gate Allocation History)
CREATE TABLE gate_allocations (
    allocation_id INT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(20) NOT NULL,
    gate_number VARCHAR(10) NOT NULL,
    allocated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 10. Table: runway_operations (Runway Activity Logs)
CREATE TABLE runway_operations (
    operation_id INT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(20) NOT NULL,
    runway_name VARCHAR(50) NOT NULL,
    operation_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===============================================================
-- 11. Initial Sample Seed Data
-- ===============================================================

-- Insert Aircraft
INSERT INTO aircraft (aircraft_id, model, aircraft_type, capacity, airline) VALUES
('VT-AIX', 'Boeing 737-800', 'Passenger', 189, 'Air India'),
('VT-IGO', 'Airbus A320neo', 'Passenger', 180, 'IndiGo'),
('VT-CRG', 'Boeing 777F', 'Cargo', 102000, 'Blue Dart Cargo');

-- Insert Gates
INSERT INTO gates (gate_number, terminal, is_available) VALUES
('G1', 'T1', TRUE),
('G2', 'T1', TRUE),
('G3', 'T2', TRUE),
('G4', 'T2', TRUE);

-- Insert Runways
INSERT INTO runways (runway_id, runway_name, is_available) VALUES
('R-09L', 'Runway 09 Left (North)', TRUE),
('R-27R', 'Runway 27 Right (South)', TRUE);

-- Insert Initial Flights
INSERT INTO flights (flight_number, airline, source, destination, priority, status, gate_number, runway_id) VALUES
('AI-101', 'Air India', 'Delhi', 'Mumbai', 'Normal', 'Scheduled', NULL, NULL),
('6E-202', 'IndiGo', 'Bangalore', 'Delhi', 'VIP', 'Scheduled', NULL, NULL),
('EM-911', 'Air Ambulance', 'Mumbai', 'Chennai', 'Emergency', 'Scheduled', NULL, NULL),
('BD-505', 'Blue Dart', 'Kolkata', 'Hyderabad', 'Cargo', 'Scheduled', NULL, NULL);

-- Insert Initial Passengers
INSERT INTO passengers (name, flight_number, seat_number, age) VALUES
('Rahul Sharma', 'AI-101', '12A', 29),
('Priya Verma', 'AI-101', '12B', 27),
('Amit Patel', '6E-202', '1A', 45),
('Dr. Sneha Roy', 'EM-911', '01A', 36);

-- Insert Initial Baggage
INSERT INTO baggage (passenger_name, flight_number, weight, status) VALUES
('Rahul Sharma', 'AI-101', 18.5, 'Checked-In'),
('Priya Verma', 'AI-101', 14.0, 'Checked-In'),
('Amit Patel', '6E-202', 22.0, 'Checked-In');

-- ===============================================================
-- 12. Verification Queries (Run these to verify in MySQL Workbench)
-- ===============================================================
-- SELECT * FROM aircraft;
-- SELECT * FROM gates;
-- SELECT * FROM runways;
-- SELECT * FROM flights;
-- SELECT * FROM passengers;
-- SELECT * FROM baggage;
-- SELECT * FROM gate_allocations;
-- SELECT * FROM runway_operations;
