package Units;

/** A parent faction roster or one of its subfaction rosters. */
public record FactionRoster(Factions faction, SubFactions subFaction) {
    public FactionRoster {
        if (faction == null) throw new IllegalArgumentException("Roster faction must not be null.");
        if (subFaction != null && subFaction.getFaction() != faction) {
            throw new IllegalArgumentException(subFaction + " is not a subfaction of " + faction + ".");
        }
    }

    public static FactionRoster fromDisplayName(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Roster name must not be blank.");
        String[] parts = value.split("/", -1);
        if (parts.length > 2 || parts[0].isBlank() || (parts.length == 2 && parts[1].isBlank())) {
            throw new IllegalArgumentException("Invalid roster name \"" + value + "\".");
        }
        Factions faction = Factions.fromDisplayName(parts[0].trim());
        SubFactions subFaction = parts.length == 2 ? SubFactions.fromDisplayName(faction, parts[1].trim()) : null;
        return new FactionRoster(faction, subFaction);
    }

    @Override
    public String toString() {
        return subFaction == null ? faction.toString() : faction + "/" + subFaction;
    }
}
