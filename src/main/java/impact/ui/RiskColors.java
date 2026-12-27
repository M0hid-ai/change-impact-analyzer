package impact.ui;

import impact.model.RiskLevel;

import java.awt.Color;

/** One colour per risk level, shared by the table and the map. */
final class RiskColors {

    static final Color CHANGED = new Color(0x1F4E79);

    private RiskColors() {
    }

    static Color of(RiskLevel level) {
        return switch (level) {
            case HIGH -> new Color(0xB3261E);
            case MEDIUM -> new Color(0x9A6700);
            case LOW -> new Color(0x2F6B3A);
        };
    }
}
