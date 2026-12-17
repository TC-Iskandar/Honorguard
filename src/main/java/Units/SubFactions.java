package Units;

import java.util.Arrays;
import java.util.List;

/** Canonical subfaction catalog and parent-faction relationships. */
public enum SubFactions {
    HOUSE_VERNOC(Factions.VAL_DELAURE, "House Vernoc"),
    ANTLERMEN(Factions.VAL_DELAURE, "Antlermen"),
    CALTONIA(Factions.KAL_EDAR, "Caltonia"),
    TERUELLOS(Factions.KAL_EDAR, "Teruellos");

    private final Factions faction;
    private final String displayName;

    SubFactions(Factions faction, String displayName) {
        this.faction = faction;
        this.displayName = displayName;
    }

    public Factions getFaction() { return faction; }

    @Override
    public String toString() { return displayName; }

    public static List<SubFactions> forFaction(Factions faction) {
        return Arrays.stream(values()).filter(subFaction -> subFaction.faction == faction).toList();
    }

    public static SubFactions fromDisplayName(Factions faction, String displayName) {
        return forFaction(faction).stream()
                .filter(subFaction -> subFaction.displayName.equalsIgnoreCase(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("\"" + displayName + "\" is not a subfaction of " + faction + "."));
    }
}
