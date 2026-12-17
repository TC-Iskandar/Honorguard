package Units;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FactionRosterTest {
    @Test
    void parsesParentFactionRoster() {
        FactionRoster roster = FactionRoster.fromDisplayName("Kal Edar");

        assertEquals(Factions.KAL_EDAR, roster.faction());
        assertNull(roster.subFaction());
        assertEquals("Kal Edar", roster.toString());
    }

    @Test
    void parsesAndCanonicalizesSubFactionRoster() {
        FactionRoster roster = FactionRoster.fromDisplayName("val delaure/house vernoc");

        assertEquals(Factions.VAL_DELAURE, roster.faction());
        assertEquals(SubFactions.HOUSE_VERNOC, roster.subFaction());
        assertEquals("Val DeLaure/House Vernoc", roster.toString());
    }

    @Test
    void rejectsSubFactionThatBelongsToAnotherFaction() {
        assertThrows(IllegalArgumentException.class,
                () -> FactionRoster.fromDisplayName("Kal Edar/House Vernoc"));
    }

    @Test
    void rejectsUnknownFactionAndMalformedRosterNames() {
        assertThrows(IllegalArgumentException.class,
                () -> FactionRoster.fromDisplayName("Unknown Faction"));
        assertThrows(IllegalArgumentException.class,
                () -> FactionRoster.fromDisplayName("Val DeLaure/"));
        assertThrows(IllegalArgumentException.class,
                () -> FactionRoster.fromDisplayName("Val DeLaure/House Vernoc/Antlermen"));
    }

    @Test
    void constructorRejectsMismatchedFactionAndSubFaction() {
        assertThrows(IllegalArgumentException.class,
                () -> new FactionRoster(Factions.KAL_EDAR, SubFactions.HOUSE_VERNOC));
    }
}
