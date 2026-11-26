package aerogrid.exceptions;

/**
 * Custom Checked Exception representing operational failures in airport operations.
 * Must be declared in method throws or caught with try-catch.
 */
public class AirportException extends Exception {

    public AirportException(String message) {
        super(message);
    }

    public AirportException(String message, Throwable cause) {
        super(message, cause);
    }
}
