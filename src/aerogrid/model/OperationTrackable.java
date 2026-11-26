package aerogrid.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Interface representing trackable ground operations in the airport.
 * Demonstrates: Interfaces and Abstraction .
 */
public interface OperationTrackable {
    
    /**
     * Abstract method to get a summary of the operation.
     */
    String getOperationSummary();

    /**
     * Default method to provide tracking timestamp.
     */
    default String getTrackingTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
