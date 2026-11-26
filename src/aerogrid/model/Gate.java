package aerogrid.model;

/**
 * Model class representing an Airport Gate.
 * Demonstrates: Encapsulation .
 */
public class Gate {
    private String gateNumber;
    private String terminal;
    private boolean isAvailable;

    public Gate() {}

    public Gate(String gateNumber, String terminal, boolean isAvailable) {
        this.gateNumber = gateNumber;
        this.terminal = terminal;
        this.isAvailable = isAvailable;
    }

    public String getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(String gateNumber) {
        this.gateNumber = gateNumber;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return "Gate " + gateNumber + " (Terminal: " + terminal + ", Available: " + (isAvailable ? "YES" : "NO") + ")";
    }
}
