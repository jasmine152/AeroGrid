package aerogrid.exceptions;

/**
 * Custom Unchecked Exception representing validation failures and illegal user input.
 * Subclasses RuntimeException, does not force checked throws clause.
 */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
