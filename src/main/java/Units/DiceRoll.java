package Units;

public class DiceRoll {
    private Dice dice;
    private int numberOfDice;
    private int baseModifier;

    public DiceRoll (int dieSize, int numberOfDice, int baseModifier){
        this(new Dice(dieSize), numberOfDice, baseModifier);
    }

    DiceRoll(Dice dice, int numberOfDice, int baseModifier) {
        if (numberOfDice < 1) {
            throw new IllegalArgumentException("Number of dice must be at least 1");
        }
        this.dice = dice;
        this.numberOfDice =numberOfDice;
        this.baseModifier = baseModifier;
    }

    public int roll(int difficultyClass, int additionalModifier){
        int totalModifier= baseModifier + additionalModifier;
        int overflow = 0;
        System.out.println("Rolling "+this.toString()+":");

        int roll = dice.roll(numberOfDice);
        System.out.println("Rolling " + numberOfDice+"d"+dice.getSize()+" = "+ roll);
        int sum = roll + totalModifier;
        System.out.println("Dice + Modifier of " +totalModifier+ " = "+ sum);
        overflow= sum - difficultyClass;
        if (dice.getSize() == 20 && numberOfDice == 1 && roll == 20 && overflow < 10) {
            overflow = 10;
        }
        return overflow;
    }

    public int getDieSize() { return dice.getSize(); }

    public int getNumberOfDice() { return numberOfDice; }

    public int getBaseModifier() { return baseModifier; }

    @Override
    public String toString() {
        return numberOfDice+"d"+dice.getSize()+" + "+ baseModifier;
    }
}

