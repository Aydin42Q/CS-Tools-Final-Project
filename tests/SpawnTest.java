import java.time.Duration;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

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

    @Test
    void enemyBudgetUsesOnlyFreeSquaresInTheStartingRegion() {
        int level = 3;
        Map map = new Map(new int[]{9, 9}, "test", level);
        Player player = new Player(map);
        int[] playerPosition = {4, 1};
        player.move(playerPosition, map);
        for (int col = 1; col <= 3; col++) {
            map.getCell(new int[]{1, col}).addState("inaccessible");
        }
        map.getCell(new int[]{2, 1}).setOccupied(true);

        ArrayList<Enemy> enemies = new GameController().spawnEnemies(map, level);

        boolean[][] occupied = new boolean[9][9];
        occupied[4][1] = true;
        occupied[2][1] = true;
        int tokens = 0;
        for (Enemy enemy : enemies) {
            int[] position = enemy.getPosition();
            int row = position[0];
            int col = position[1];
            assertTrue(row >= 1 && row <= 4 && col >= 1 && col <= 7);
            assertTrue(map.getCell(position).isTraverseable());
            assertTrue(map.getCell(position).getOccupied());
            assertFalse(occupied[row][col]);
            occupied[row][col] = true;
            if (enemy instanceof Enemy.Page) {
                tokens++;
            } else if (enemy instanceof Enemy.Knight) {
                tokens += 2;
            } else {
                assertTrue(enemy instanceof Enemy.Rook || enemy instanceof Enemy.Bishop);
                tokens += 3;
            }
        }
        // Level 3 divides its 23 free squares by four, which gives five tokens.
        assertEquals(5, tokens);
        assertEquals("V", map.getCell(playerPosition).toString());
    }

    @Test
    void enemySpawnWeightsChangeAtLevelsThreeAndFive() {
        int[][] weights = {{2, 1, 0, 0, 0}, {2, 1, 0, 0, 0}, {3, 2, 2, 2, 0},
            {3, 2, 2, 2, 0}, {4, 2, 2, 2, 1}};
        for (int level = 1; level <= weights.length; level++) {
            assertArrayEquals(weights[level - 1], GameController.getSpawnWeights(level), "Level " + level);
        }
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
