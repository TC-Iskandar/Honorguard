package Units;

import java.util.Arrays;

public enum Tier {
    TIER_0("Tier 0"),
    TIER_1("Tier 1"),
    TIER_2("Tier 2"),
    TIER_3("Tier 3"),
    TIER_4("Tier 4");

    private final String displayName;

    Tier(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static Tier fromDisplayName(String displayName) {
        return Arrays.stream(values())
                .filter(tier -> tier.displayName.equalsIgnoreCase(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("\"" + displayName + "\" is not a valid tier. Tiers are: " + Arrays.toString(values()) + "."));
    }
}
