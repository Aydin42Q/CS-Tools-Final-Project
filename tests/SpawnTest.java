import java.time.Duration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

/**
 * CS Tools Final Project, SpawnTest class
 *
 * This class contains JUnit tests for player and enemy spawn locations.
 *
 * @author Aydin Qazi
 *
 * @version Nov 28, 2026
 *
 */
public class SpawnTest {
    @Test
    void piecesUseTheOnlyAvailableSquaresInTheirSpawnRegions() {
        Map map = mapWithOneFreeSquarePerRegion();

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            Player player = new Player(map);
            Enemy enemy = new Enemy.Page(map);

            assertArrayEquals(new int[]{8, 8}, player.getPosition());
            assertArrayEquals(new int[]{4, 8}, enemy.getPosition());
            assertEquals("V", map.getCell(player.getPosition()).toString());
            assertEquals("P", map.getCell(enemy.getPosition()).toString());
        });
    }

    @Test
    void spawnFailsWhenEveryStartingSquareIsUnavailable() {
        Map map = mapWithOneFreeSquarePerRegion();
        Map.Cell playerCell = map.getCell(new int[]{8, 8});
        Map.Cell enemyCell = map.getCell(new int[]{4, 8});

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            playerCell.setOccupied(true);
            assertThrows(IllegalStateException.class, () -> Player.getSpawn(map));

            playerCell.setOccupied(false);
            enemyCell.addState("inaccessible");
            assertThrows(IllegalStateException.class, () -> Enemy.getSpawn(map));
        });
    }

    @Test
    void spawnFailsOnABoardWithoutAnInterior() {
        Map map = new Map(new int[]{2, 2}, "test", 1);

        assertThrows(IllegalStateException.class, () -> Player.getSpawn(map));
        assertThrows(IllegalStateException.class, () -> Enemy.getSpawn(map));
    }

    private Map mapWithOneFreeSquarePerRegion() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        // Block the other squares with both occupied cells and obstacles.
        for (int row = 1; row < 9; row++) {
            for (int col = 1; col < 9; col++) {
                if ((row == 4 || row == 8) && col == 8) {
                    continue;
                }
                Map.Cell cell = map.getCell(new int[]{row, col});
                if (col % 2 == 0) {
                    cell.setOccupied(true);
                } else {
                    cell.addState("inaccessible");
                }
            }
        }
        return map;
    }
}
