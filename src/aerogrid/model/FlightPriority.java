package aerogrid.model;

/**
 * Enum defining flight priority levels for PriorityQueue sorting.
 * 1 = EMERGENCY (Highest)
 * 2 = VIP
 * 3 = NORMAL
 * 4 = CARGO (Lowest)
 * Demonstrates: Enums, Constants, and Priority ranks 
 */
public enum FlightPriority {
    EMERGENCY(1, "Emergency"),
    VIP(2, "VIP"),
    NORMAL(3, "Normal"),
    CARGO(4, "Cargo");

    private final int rank;
    private final String displayName;

    FlightPriority(int rank, String displayName) {
        this.rank = rank;
        this.displayName = displayName;
    }

    public int getRank() {
        return rank;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Helper method to parse priority from user input string safely.
     */
    public static FlightPriority fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return NORMAL;
        }
        String clean = text.trim().toUpperCase();
        for (FlightPriority p : values()) {
            if (p.name().equalsIgnoreCase(clean) || p.displayName.equalsIgnoreCase(clean)) {
                return p;
            }
        }
        return NORMAL;
    }
}
