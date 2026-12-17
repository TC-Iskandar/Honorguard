package Units;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DiceRollTest {
    @Test
    public void basicTest(){
        DiceRoll skirmish = new DiceRoll(4, 3, 1);
        int overflow = skirmish.roll(2, 0);
        assertTrue(overflow > -1);
        assertTrue(overflow < 14);

    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    public void rejectsFewerThanOneDie(int numberOfDice) {
        assertThrows(IllegalArgumentException.class, () -> new DiceRoll(6, numberOfDice, 0),
                "Expected a DiceRoll with " + numberOfDice + " dice to be illegal but was not");
    }

    @ParameterizedTest(name = "d{0} with {1} dice, roll={2}, dc={3}, modifier={4} returns overflow {5}")
    @org.junit.jupiter.params.provider.CsvSource({
            "20, 1, 20, 30, 0, 10",
            "20, 1, 20, 17, 0, 10",
            "20, 1, 20, 10, 0, 10",
            "20, 1, 20, 5, 0, 15",
            "20, 1, 19, 30, 0, -11",
            "20, 2, 20, 30, 0, -10",
            "6, 1, 6, 10, 0, -4"
    })
    public void naturalTwentyRuleOnlyRaisesSingleD20OverflowBelowTen(
            int dieSize, int numberOfDice, int fixedRoll, int difficultyClass, int modifier, int expectedOverflow) {
        Dice mockDice = mock(Dice.class);
        when(mockDice.getSize()).thenReturn(dieSize);
        when(mockDice.roll(numberOfDice)).thenReturn(fixedRoll);

        DiceRoll diceRoll = new DiceRoll(mockDice, numberOfDice, 0);

        assertEquals(expectedOverflow, diceRoll.roll(difficultyClass, modifier));
    }
}
