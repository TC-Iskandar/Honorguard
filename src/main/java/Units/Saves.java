package Units;

import java.util.Arrays;

/**
 * The save a player makes against a squad's attacks.
 */
public enum Saves {
    FORTITUDE("Fortitude"),
    REFLEX("Reflex"),
    WILL("Will");

    private final String displayName;

    Saves(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    /**
     * Finds the save with the given display name, ignoring case.
     */
    public static Saves fromDisplayName(String displayName) {
        for (Saves save : values()) {
            if (save.displayName.equalsIgnoreCase(displayName)) {
                return save;
            }
        }
        throw new IllegalArgumentException("\"" + displayName + "\" is not a save. The saves are: " + Arrays.toString(values()) + ".");
    }
}
