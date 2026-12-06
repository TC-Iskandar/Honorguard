package Scripts;

import Units.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;
import java.util.function.IntPredicate;

public class InitializationScript {
    private  static final Traits traits = Traits.getInstance();
    /***
     * Prompts the user for necessary arguments to make a squad.
     * @param in Scanner to get input from user
     * @return A completed usermade Squad.
     */
    public static Squad userMadeSquad(Scanner in) {
        System.out.println("\n Please enter a name: ");
        String name = in.nextLine();
        System.out.println("Please enter a squad type: ");
        String squadType = in.nextLine();
        System.out.println("");
        Factions faction = readFaction(in);
        int morale = readInt(in, "Please enter a morale value: ");
        int discipline = readInt(in, "Please enter a discipline value: ");
        int casualties = readInt(in, "Please enter a casualty value: ");
        int skirmishDefense = readInt(in, "Please enter an base Skirmish Defense value: ");
        int meleeDefense = readInt(in, "Please enter an base Melee Defense value: ");
        int chargeDefence = readInt(in, "Please enter a base Charge Defence value: ");
        System.out.println("Adding Traits: ");
        HashMap<String, Trait> unitTraits = getCustomTraits(in);
        int baseChargeAttack = readInt(in, "Please enter a base Charge Attack value: ");
        int chargeMinRange = readInt(in, "Please enter the minimum charge range in feet: ", 0);
        int chargeMaxRange = readInt(in, "Please enter the maximum charge range in feet: ",
                range -> range >= chargeMinRange, "Maximum charge range must be at least the minimum charge range.");
        DiceRoll charge = new DiceRoll(20, 1, baseChargeAttack);
        System.out.println("Adding Skirmish Attacks: ");
        HashMap<String, SkirmishWeapon> skirmishWeapons = getCustomSkirmishWeapons(in);
        System.out.println("Adding Melee Attacks: ");
        HashMap<String, MeleeWeapon> meleeWeapons = getCustomMeleeWeapons(in);
        return new Squad(name, squadType, faction, morale, discipline, casualties, skirmishDefense, meleeDefense, chargeDefence, skirmishWeapons, charge, chargeMinRange, chargeMaxRange, meleeWeapons, unitTraits);
    }

    /**
     * Prompts the user for known trait names and returns the selected traits.
     * Trait names must be unique for the squad and must exist in the Traits singleton.
     * @param in Scanner to get input from user
     * @return A HashMap of trait names and their matching Traits singleton entries.
     */
    private static HashMap<String, Trait> getCustomTraits(Scanner in) {
        HashMap<String, Trait> unitTraits = new HashMap<>();
        int numberOfTraits = readInt(in, "How many Traits would you like to add?", 0);
        for (int i = 0; i < numberOfTraits; i++) {
            System.out.println("Adding Trait number " + (i + 1));
            String traitName = readTraitName(in, unitTraits.keySet());
            unitTraits.put(traitName, traits.getTrait(traitName));
        }
        return unitTraits;
    }

    /**
     * Takes input from the user to get Skirmish Weapons with modes and SkirmishAttacks for the customSquad
     * @param in Scanner to get input from user
     * @return A HashMap of SkirmishWeapon.name and SkirmishWeapons containing a HashMap of SkirmishAttacks complete with
     * name, DiceRoll, isInfinite, and number of uses.
     */
    private static HashMap<String, SkirmishWeapon> getCustomSkirmishWeapons(Scanner in){
        HashMap<String, SkirmishWeapon> skirmishWeapons = new HashMap<>();
        int numberOfSkirmishWeapons = readInt(in, "How many Skirmish Weapons would you like to add?", 1);
        for (int i = 0; i < numberOfSkirmishWeapons; i++) {
            System.out.println("Adding Skirmish Weapon number "+(i+1));
            String weaponName = readNewName(in, "What is the name of this Skirmish Weapon?", skirmishWeapons.keySet());
            HashMap<String, SkirmishAttack> skirmishAttacks = new HashMap<>();
            int modes = readInt(in, "How many modes does this Skirmish Weapon have?", 1);
            for (int j = 0; j < modes; j++) {
                System.out.println("Adding mode number " + (j + 1));
                String attackName = readNewName(in, "What is the mode name?", skirmishAttacks.keySet());
                int dieSize = readDieSize(in);
                int numDice = readInt(in, "What is the number of dice?", 1);
                int modifier = readInt(in, "What is base modifier");
                int minRange = readInt(in, "What is the minimum range in feet?", 0);
                int maxRange = readInt(in, "What is the maximum range in feet?",
                        range -> range >= minRange, "Maximum range must be at least the minimum range.");
                boolean infinite = readBoolean(in, "Is it infinite (true/false)?");
                int numberOfUses = -1;
                if (!infinite) {
                    numberOfUses = readInt(in, "What is the number of uses?", 1);
                }
                SkirmishAttack attack = new SkirmishAttack(attackName, new DiceRoll(dieSize, numDice, modifier), infinite, numberOfUses, minRange, maxRange);
                skirmishAttacks.put(attackName, attack);
            }
            skirmishWeapons.put(weaponName, new SkirmishWeapon(weaponName, skirmishAttacks));
        }
        return skirmishWeapons;
    }

    /**
     *
     * @param in Scanner to get User Input
     * @return A HashMap of MeleeWeapon.name and MeleeWeapons containing a HashMap of MeleeAttacks.
     */
    private static HashMap<String, MeleeWeapon> getCustomMeleeWeapons(Scanner in) {
        HashMap<String, MeleeWeapon> meleeWeapons = new HashMap<>();
        int numberOfMeleeWeapons = readInt(in, "How many Melee Weapons would you like to add?", 1);
        for (int i = 0; i < numberOfMeleeWeapons; i++) {
            System.out.println("Adding Melee Weapon number "+(i+1));
            String weaponName = readNewName(in, "What is the name of this Melee Weapon?", meleeWeapons.keySet());
            HashMap<String, MeleeAttack> meleeAttacks = new HashMap<>();
            int modes = readInt(in, "How many modes does this Melee Weapon have?", 1);
            for (int j = 0; j < modes; j++) {
                System.out.println("Adding mode number " + (j + 1));
                String attackName = readNewName(in, "What is the attack name?", meleeAttacks.keySet());
                int dieSize = readDieSize(in);
                int numDice = readInt(in, "What is the number of dice?", 1);
                int modifier = readInt(in, "What is base modifier");
                int minRange = readInt(in, "What is the minimum range in feet?", 0);
                int maxRange = readInt(in, "What is the maximum range in feet?",
                        range -> range >= minRange, "Maximum range must be at least the minimum range.");
                MeleeAttack newMeleeAttack = new MeleeAttack(attackName, new DiceRoll(dieSize, numDice, modifier), minRange, maxRange);
                meleeAttacks.put(attackName, newMeleeAttack);
            }
            meleeWeapons.put(weaponName, new MeleeWeapon(weaponName, meleeAttacks));
        }
        return meleeWeapons;
    }

    private static int readInt(Scanner in, String question) {
        return readInt(in, question, Integer.MIN_VALUE);
    }

    private static int readInt(Scanner in, String question, int min) {
        return readInt(in, question, value -> value >= min, "Must be at least " + min + ".");
    }

    private static int readInt(Scanner in, String question, IntPredicate isValid, String rule) {
        while (true) {
            System.out.println(question);
            String input = in.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (isValid.test(value)) {
                    System.out.println("");
                    return value;
                }
                System.out.println(rule + " Try again.");
            } catch (NumberFormatException e) {
                System.out.println("\"" + input + "\" is not a valid whole number. Try again.");
            }
        }
    }

    /**
     * Asks for a die size until it is one of Dice.validDiceSizes.
     */
    private static int readDieSize(Scanner in) {
        return readInt(in, "What is the die size?",
                size -> Arrays.stream(Dice.validDiceSizes).anyMatch(valid -> valid == size),
                "Not a valid die size. Accepted die sizes are: " + Arrays.toString(Dice.validDiceSizes) + ".");
    }

    /**
     * Asks the question until the answer is true or false.
     */
    private static boolean readBoolean(Scanner in, String question) {
        while (true) {
            System.out.println(question);
            String input = in.nextLine().trim();
            if (input.equalsIgnoreCase("true") || input.equalsIgnoreCase("false")) {
                System.out.println("");
                return input.equalsIgnoreCase("true");
            }
            System.out.println("Please enter true or false.");
        }
    }

    /**
     * Asks the question until the answer is a name that is not already in takenNames.
     */
    private static String readNewName(Scanner in, String question, Set<String> takenNames) {
        while (true) {
            System.out.println(question);
            String name = in.nextLine().trim();
            if (!takenNames.contains(name)) {
                System.out.println("");
                return name;
            }
            System.out.println("\"" + name + "\" is already used. Choose a different name.");
        }
    }

    private static String readTraitName(Scanner in, Set<String> takenNames) {
        while (true) {
            System.out.println("What is the trait name?");
            String traitName = in.nextLine().trim();
            if (takenNames.contains(traitName)) {
                System.out.println("\"" + traitName + "\" is already used. Choose a different trait.");
            } else if (!traits.getAllTraits().containsKey(traitName)) {
                System.out.println("\"" + traitName + "\" is not a known trait. Choose a trait from the Traits list.");
            } else {
                System.out.println("Enter");
                return traitName;
            }
        }
    }

    /**
     * Lists the factions and asks until one is picked by its number.
     */
    private static Factions readFaction(Scanner in) {
        Factions[] factions = Factions.values();
        String question = "Choose a faction:";
        for (int i = 0; i < factions.length; i++) {
            question += "\n " + (i + 1) + ". " + factions[i];
        }
        int choice = readInt(in, question, number -> number >= 1 && number <= factions.length,
                "Please choose a number from 1 to " + factions.length + ".");
        return factions[choice - 1];
    }

    public static Squad makeGoblins() {
        HashMap<String, SkirmishWeapon> skirmishWeapons = new HashMap<>();
        HashMap<String, SkirmishAttack> dogslicerModes = new HashMap<>();
        SkirmishAttack DogslicerAttack = new SkirmishAttack("Dogslicers", new DiceRoll(4, 4, 2), true, -1, 0, 25);
        dogslicerModes.put("Dogslicers", DogslicerAttack);
        skirmishWeapons.put("Dogslicers", new SkirmishWeapon("Dogslicers", dogslicerModes));
        HashMap<String, SkirmishAttack> slingsModes = new HashMap<>();
        SkirmishAttack slingsAttack = new SkirmishAttack("Slings", new DiceRoll(4, 4, 2),  false, 15, 0, 50);
        slingsModes.put("Slings", slingsAttack);
        skirmishWeapons.put("Slings", new SkirmishWeapon("Slings", slingsModes));
        DiceRoll charge = new DiceRoll(20, 1, 1);
        HashMap<String, MeleeWeapon> meleeWeapons = new HashMap<>();
        HashMap<String, MeleeAttack> dogslicerMeleeModes = new HashMap<>();
        dogslicerMeleeModes.put("Dogslicers", new MeleeAttack("Dogslicers", new DiceRoll(6, 5, 5), 0, 5));
        meleeWeapons.put("Dogslicers", new MeleeWeapon("Dogslicers", dogslicerMeleeModes));
        HashMap<String, Trait> goblinMobTraits = new HashMap<>();
        goblinMobTraits.put("Loose Formation", traits.getTrait("Loose Formation"));
        return new Squad("Goblin 1", "Goblin Mob", Factions.GOBLIN, 8, 0, 14, 1, 3, 0, skirmishWeapons, charge, 0, 30, meleeWeapons, goblinMobTraits);
    }

    static Squad makeGarrison() {
        HashMap<String, SkirmishWeapon> skirmishWeapons = new HashMap<>();
        HashMap<String, SkirmishAttack> spearModes = new HashMap<>();
        SkirmishAttack spearThrow = new SkirmishAttack("Throw!!",  new DiceRoll(6, 6, 3), false, 1, 0, 30);
        SkirmishAttack spearNormal = new SkirmishAttack("Spears", new DiceRoll(6, 4, 2), true, -1, 0, 25);
        spearModes.put("Spears", spearNormal);
        spearModes.put("Throw!!", spearThrow);
        skirmishWeapons.put("Spears", new SkirmishWeapon("Spears", spearModes));
        HashMap<String, SkirmishAttack> sidearmsModes = new HashMap<>();
        SkirmishAttack sidearmsNormal = new SkirmishAttack("Sidearms", new DiceRoll(4, 4, 2), true, -1, 0, 25);
        sidearmsModes.put("Sidearms", sidearmsNormal);
        skirmishWeapons.put("Sidearms", new SkirmishWeapon("Sidearms", sidearmsModes));
        DiceRoll charge = new DiceRoll(20, 1, 3);
        HashMap<String, MeleeWeapon> meleeWeapons = new HashMap<>();
        HashMap<String, MeleeAttack> spearMeleeModes = new HashMap<>();
        spearMeleeModes.put("Spears", new MeleeAttack("Spears", new DiceRoll(8, 4, 2), 0, 10));
        meleeWeapons.put("Spears", new MeleeWeapon("Spears", spearMeleeModes));
        HashMap<String, MeleeAttack> sidearmMeleeModes = new HashMap<>();
        sidearmMeleeModes.put("Sidearms", new MeleeAttack("Sidearms", new DiceRoll(4, 4, 2), 0, 5));
        meleeWeapons.put("Sidearms", new MeleeWeapon("Sidearms", sidearmMeleeModes));
        HashMap<String, Trait> garrisonSpearmenTraits = new HashMap<>();
        garrisonSpearmenTraits.put("Combined Arms (Infantry +2)", traits.getTrait("Combined Arms (Infantry +2)"));
        garrisonSpearmenTraits.put("Raise Spears (+2)", traits.getTrait("Raise Spears (+2)"));
        garrisonSpearmenTraits.put("Shields Up (+2)", traits.getTrait("Shields Up (+2)"));
        garrisonSpearmenTraits.put("Shield Wall", traits.getTrait("Shield Wall"));
        return new Squad("Garrison 1", "Lorrainean Garrison Spearmen", Factions.VAL_DELAURE, 12, 3, 8, 5, 5, 3, skirmishWeapons, charge, 0, 25, meleeWeapons, garrisonSpearmenTraits);
    }
}
