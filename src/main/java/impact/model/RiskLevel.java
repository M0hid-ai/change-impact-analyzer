package impact.model;

/** How soon a change is likely to be felt, based on its distance in the dependency chain. */
public enum RiskLevel {
    HIGH, MEDIUM, LOW;

    public static RiskLevel fromDistance(int distance) {
        if (distance < 1) {
            throw new IllegalArgumentException("distance must be at least 1 but was " + distance);
        }
        return switch (distance) {
            case 1 -> HIGH;
            case 2 -> MEDIUM;
            default -> LOW;
        };
    }
}
