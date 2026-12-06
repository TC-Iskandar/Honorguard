package Units;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class SquadJsonTest {
    @TempDir
    Path tempDir;

    // Every stat is different, so a value read into the wrong place shows up in the status report.
    private static final String RANGERS = """
            {
              "squadName": "Ranger 1",
              "squadType": "Wood Elf Rangers",
              "faction": "Wood Elves",
              "morale": 10,
              "discipline": 2,
              "casualties": 6,
              "skirmishDefense": 4,
              "meleeDefense": 5,
              "chargeDefense": 3,
              "chargeAttack": 1,
              "chargeMinRange": 0,
              "chargeMaxRange": 25,
              "skirmishAgainstPlayers": "Fortitude",
              "meleeAgainstPlayers": "Will",
              "traits": ["Loose Formation"],
              "skirmishWeapons": [
                {
                  "name": "Bow",
                  "modes": [
                    { "name": "Volley", "numberOfDice": 2, "dieSize": 6, "modifier": 3, "minRange": 0, "maxRange": 100, "uses": 3 },
                    { "name": "Aimed", "numberOfDice": 1, "dieSize": 8, "modifier": 4, "minRange": 0, "maxRange": 100 }
                  ]
                },
                {
                  "name": "Knives",
                  "modes": [
                    { "name": "Throw", "numberOfDice": 2, "dieSize": 4, "modifier": 0, "minRange": 0, "maxRange": 25, "uses": 2 }
                  ]
                }
              ],
              "meleeWeapons": [
                {
                  "name": "Sword",
                  "modes": [
                    { "name": "Slash", "numberOfDice": 1, "dieSize": 6, "modifier": 2, "minRange": 0, "maxRange": 5 }
                  ]
                }
              ]
            }
            """;

    private static List<String> statusLines(Squad squad) {
        return squad.getCurrentStatus().lines().map(String::strip).toList();
    }

    /** RANGERS with one piece of text replaced. Fails if the text is not there, so a test cannot pass by accident. */
    private static String rangersWith(String text, String replacement) {
        assertTrue(RANGERS.contains(text), "RANGERS does not contain " + text);
        return RANGERS.replace(text, replacement);
    }

    private static String importError(String json) {
        return assertThrows(IllegalArgumentException.class, () -> SquadJson.fromJson(json)).getMessage();
    }

    @Test
    public void importsTheSquadsStatsAndWeapons() {
        Squad squad = SquadJson.fromJson(RANGERS);

        List<String> lines = statusLines(squad);
        for (String expected : List.of(
                "Status Report for Ranger 1",
                "Squad Type: Wood Elf Rangers",
                "Faction: Wood Elves",
                "Casualty: 6/6",
                "Morale: 10/10",
                "Discipline: 2/2",
                "Skirmish Defence: 6",          // 4 + discipline 2
                "Melee Defence: 17",            // 5 + morale 10 + discipline 2
                "Charge Defence: 25",           // 10 + 3 + morale 10 + discipline 2
                "Name: Loose Formation",
                "Name: Bow",
                "Volley: 2d6 + 3 [0-100 ft] 3/3", // has uses, so it is limited
                "Aimed: 1d8 + 4 [0-100 ft]",      // no uses, so it is unlimited
                "Name: Knives",
                "Throw: 2d4 + 0 [0-25 ft] 2/2",
                "Name: Sword",
                "Slash: 1d6 + 2 [0-5 ft]",
                "Charge Attack: 6 times 1d20 + 1 + 12 [0-25ft]",
                "Skirmish Against Players: Fortitude Save DC 12", // 10 + discipline 2
                "Melee Against Players: Will Save DC 12")) {
            assertTrue(lines.contains(expected), "missing \"" + expected + "\" in:\n" + squad.getCurrentStatus());
        }
    }

    @Test
    public void serializesSquadToImportableJson() {
        Squad original = SquadJson.fromJson(RANGERS);

        String json = SquadJson.toJson(original);
        Squad imported = SquadJson.fromJson(json);

        assertEquals(statusLines(original), statusLines(imported));
        assertTrue(json.contains("\"uses\" : 3"), json);
        assertTrue(json.contains("\"uses\" : 2"), json);
        assertTrue(json.contains("\"uses\" : null"), "Unlimited mode should remain unlimited: " + json);
    }

    @Test
    public void savesSquadAsImportableJsonFile() throws IOException {
        Squad original = SquadJson.fromJson(RANGERS);
        Path file = tempDir.resolve("Ranger.json");

        SquadJson.save(original, file);

        assertTrue(Files.exists(file));
        assertEquals(statusLines(original), statusLines(SquadJson.load(file)));
    }

    @Test
    public void importsTheGarrisonExampleFile() throws IOException {
        Squad squad = SquadJson.load(Path.of("squads", "LorraineanGarrisonSpearmen.json"));

        List<String> lines = statusLines(squad);
        assertTrue(lines.contains("Status Report for Garrison 1"), squad.getCurrentStatus());
        assertTrue(lines.contains("Squad Type: Lorrainean Garrison Spearmen"), squad.getCurrentStatus());
        assertTrue(lines.contains("Spears: 4d6 + 2 [0-25 ft]"), squad.getCurrentStatus());
        assertTrue(lines.contains("Throw!!: 6d6 + 3 [0-30 ft] 1/1"), squad.getCurrentStatus());
        assertTrue(lines.contains("Sidearms: 4d4 + 2 [0-25 ft]"), squad.getCurrentStatus());
        assertTrue(lines.contains("Spears: 4d8 + 2 [0-10 ft]"), squad.getCurrentStatus());
        assertTrue(lines.contains("Sidearms: 4d4 + 2 [0-5 ft]"), squad.getCurrentStatus());
        assertTrue(lines.contains("Charge Attack: 8 times 1d20 + 3 + 15 [0-25ft]"), squad.getCurrentStatus());
        assertTrue(lines.contains("Name: Shield Wall"), squad.getCurrentStatus());
    }

    @Test
    public void importsTheGoblinMobFile() throws IOException {
        Squad squad = SquadJson.load(Path.of("squads", "GoblinMob.json"));

        List<String> lines = statusLines(squad);
        for (String expected : List.of(
                "Status Report for Goblin 1",
                "Squad Type: Goblin Mob",
                "Faction: Goblin",
                "Casualty: 14/14",
                "Morale: 8/8",
                "Discipline: 0/0",
                "Skirmish Defence: 1",          // 1 + discipline 0
                "Melee Defence: 11",            // 3 + morale 8 + discipline 0
                "Charge Defence: 18",           // 10 + 0 + morale 8 + discipline 0
                "Name: Loose Formation",
                "Dogslicers: 4d4 + 4 [0-25 ft]",
                "Slings: 4d4 + 2 [0-50 ft] 15/15",
                "Dogslicers: 5d6 + 5 [0-5 ft]",
                "Charge Attack: 14 times 1d20 + 1 + 8 [0-30ft]",
                "Skirmish Against Players: Reflex Save DC 10",
                "Melee Against Players: Reflex Save DC 10")) {
            assertTrue(lines.contains(expected), "missing \"" + expected + "\" in:\n" + squad.getCurrentStatus());
        }
    }

    @Test
    public void rejectsAMisspelledFieldAndSaysWhichLine() {
        String message = importError(rangersWith("\"morale\"", "\"moral\""));

        assertTrue(message.contains("\"moral\""), message);
        assertTrue(message.contains("Line 5"), message);
    }

    @Test
    public void rejectsBrokenJsonAndSaysWhichLine() {
        String message = importError(rangersWith("\"discipline\": 2,", "\"discipline\": 2"));

        assertTrue(message.contains("Line 7"), message);
    }

    @Test
    public void rejectsAMissingField() {
        String message = importError(rangersWith("\"casualties\": 6,\n", ""));

        assertTrue(message.contains("\"casualties\""), message);
    }

    @Test
    public void rejectsAModeWithAMissingFieldAndSaysWhichMode() {
        String message = importError(rangersWith("\"name\": \"Aimed\", \"numberOfDice\": 1, ", "\"name\": \"Aimed\", "));

        assertTrue(message.contains("\"numberOfDice\""), message);
        assertTrue(message.contains("Bow"), message);
        assertTrue(message.contains("Aimed"), message);
    }

    @Test
    public void rejectsAnInvalidDieSizeAndSaysWhichMode() {
        String message = importError(rangersWith("\"dieSize\": 8", "\"dieSize\": 7"));

        assertTrue(message.contains("d7"), message);
        assertTrue(message.contains("Bow"), message);
        assertTrue(message.contains("Aimed"), message);
    }

    @Test
    public void rejectsZeroUsesAndSaysWhichMode() {
        String message = importError(rangersWith("\"maxRange\": 100, \"uses\": 3", "\"maxRange\": 100, \"uses\": 0"));

        assertTrue(message.contains("Bow"), message);
        assertTrue(message.contains("Volley"), message);
    }

    @Test
    public void rejectsTwoModesWithTheSameName() {
        String message = importError(rangersWith("\"Aimed\"", "\"Volley\""));

        assertTrue(message.contains("Bow"), message);
        assertTrue(message.contains("Volley"), message);
    }

    @Test
    public void rejectsTwoWeaponsWithTheSameName() {
        String message = importError(rangersWith("\"Knives\"", "\"Bow\""));

        assertTrue(message.contains("Bow"), message);
    }

    @Test
    public void rejectsTwoMeleeModesWithTheSameName() {
        String slash = "{ \"name\": \"Slash\", \"numberOfDice\": 1, \"dieSize\": 6, \"modifier\": 2, \"minRange\": 0, \"maxRange\": 5 }";
        String message = importError(rangersWith(slash, slash + ", " + slash));

        assertTrue(message.contains("Sword"), message);
        assertTrue(message.contains("Slash"), message);
    }

    @Test
    public void rejectsTwoMeleeWeaponsWithTheSameName() {
        String message = importError(rangersWith("\"meleeWeapons\": [",
                "\"meleeWeapons\": [ { \"name\": \"Sword\", \"modes\": [ { \"name\": \"Stab\", \"numberOfDice\": 1, \"dieSize\": 4, \"modifier\": 0 } ] },"));

        assertTrue(message.contains("Sword"), message);
    }

    @Test
    public void rejectsAWeaponWithoutAName() {
        String message = importError(rangersWith("\"name\": \"Knives\",", ""));

        assertTrue(message.contains("\"name\""), message);
    }

    @Test
    public void rejectsAnUnknownFactionAndListsTheFactions() {
        String message = importError(rangersWith("Wood Elves", "Atlantis"));

        assertTrue(message.contains("Atlantis"), message);
        assertTrue(message.contains("Val DeLaure"), message);
    }

    @Test
    public void rejectsAnUnknownSaveAndListsTheSaves() {
        String message = importError(rangersWith("\"Fortitude\"", "\"Reflx\""));

        assertTrue(message.contains("Reflx"), message);
        assertTrue(message.contains("Reflex"), message);
    }

    @Test
    public void rejectsAnUnknownTrait() {
        String message = importError(rangersWith("\"Loose Formation\"", "\"Flying\""));

        assertTrue(message.contains("Flying"), message);
    }

    @Test
    public void rejectsTheSameTraitTwice() {
        String message = importError(rangersWith("\"Loose Formation\"", "\"Loose Formation\", \"Loose Formation\""));

        assertTrue(message.contains("Loose Formation"), message);
    }

    @Test
    public void acceptsAFactionNameInAnyCase() {
        Squad squad = SquadJson.fromJson(rangersWith("Wood Elves", "wood elves"));

        assertTrue(statusLines(squad).contains("Faction: Wood Elves"), squad.getCurrentStatus());
    }

    @Test
    public void rejectsUsesOnAMeleeMode() {
        String message = importError(rangersWith("\"maxRange\": 5 }", "\"maxRange\": 5, \"uses\": 2 }"));

        assertTrue(message.contains("Sword"), message);
        assertTrue(message.contains("Slash"), message);
        assertTrue(message.contains("\"uses\""), message);
    }
}
