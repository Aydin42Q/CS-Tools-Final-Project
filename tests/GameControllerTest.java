import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * CS Tools Final Project, GameControllerTest class
 *
 * This class contains JUnit tests for reading moves entered by the player.
 *
 * @author Aydin Qazi
 *
 * @version Nov 28, 2026
 *
 */
public class GameControllerTest {
    @Test
    void acceptsCommaSeparatedCoordinatesWithOptionalSpaces() {
        assertArrayEquals(new int[]{4, 7}, GameController.getMove("4,7"));
        assertArrayEquals(new int[]{4, 7}, GameController.getMove(" 4 , 7 "));
    }

    @Test
    void acceptsWhitespaceSeparatedCoordinates() {
        assertArrayEquals(new int[]{4, 7}, GameController.getMove("4 7"));
        assertArrayEquals(new int[]{4, 7}, GameController.getMove("\t4\t  7 "));
    }

    @Test
    void rejectsMalformedCoordinatesAndWrongNumberOfFields() {
        String[] invalid = {"", "   ", "foo", "4", "4,", ",7", ",", "4,,7",
            "4,7,", "4,7,8", "4 7 8", "4.5,7", "4,seven"};

        for (String input : invalid) {
            assertNull(GameController.getMove(input), "Input: " + input);
        }
        assertNull(GameController.getMove(null));
    }

    @Test
    void rejectsCoordinatesOutsideTheIntegerRange() {
        assertNull(GameController.getMove("2147483648, 7"));
        assertNull(GameController.getMove("4, -2147483649"));
    }
}
