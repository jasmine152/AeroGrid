package aerogrid.model;

/**
 * Model class representing a Passenger.
 * Demonstrates: Encapsulation and Constructors .
 */
public class Passenger {
    private int passengerId;
    private String name;
    private String flightNumber;
    private String seatNumber;
    private int age;

    public Passenger() {}

    public Passenger(String name, String flightNumber, String seatNumber, int age) {
        this.name = name;
        this.flightNumber = flightNumber;
        this.seatNumber = seatNumber;
        this.age = age;
    }

    public Passenger(int passengerId, String name, String flightNumber, String seatNumber, int age) {
        this.passengerId = passengerId;
        this.name = name;
        this.flightNumber = flightNumber;
        this.seatNumber = seatNumber;
        this.age = age;
    }

    public int getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(int passengerId) {
        this.passengerId = passengerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return String.format("Passenger [ID: %d | Name: %-15s | Flight: %-8s | Seat: %-4s | Age: %d]",
                passengerId, name, flightNumber, seatNumber, age);
    }
}
