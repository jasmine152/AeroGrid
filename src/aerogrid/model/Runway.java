package aerogrid.model;

/**
 * Model class representing an Airport Runway.
 * Demonstrates: Encapsulation .
 */
public class Runway {
    private String runwayId;
    private String runwayName;
    private boolean isAvailable;

    public Runway() {}

    public Runway(String runwayId, String runwayName, boolean isAvailable) {
        this.runwayId = runwayId;
        this.runwayName = runwayName;
        this.isAvailable = isAvailable;
    }

    public synchronized boolean allocate() {
        if (isAvailable) {
            isAvailable = false;
            return true;
        }
        return false;
    }

    public synchronized void release() {
        isAvailable = true;
    }

    public String getRunwayId() {
        return runwayId;
    }

    public void setRunwayId(String runwayId) {
        this.runwayId = runwayId;
    }

    public String getRunwayName() {
        return runwayName;
    }

    public void setRunwayName(String runwayName) {
        this.runwayName = runwayName;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return runwayName + " [" + runwayId + "] (Available: " + (isAvailable ? "YES" : "NO") + ")";
    }
}
