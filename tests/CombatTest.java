import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * CS Tools Final Project, CombatTest class
 *
 * This class contains JUnit tests for Page movement, captures, and body doubles.
 *
 * @author Aydin Qazi
 *
 * @version Nov 28, 2026
 *
 */
public class CombatTest {
    @Test
    void pageMovesOrthogonallyAndCapturesDiagonally() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        // Keep the player away from the Page so all four moves are open.
        player.move(new int[]{8, 8}, map);
        Enemy page = new Enemy.Page(map);
        int[] position = {5, 5};
        page.move(position, map);

        int[][] moves = page.getAvailableMoves(map);
        assertEquals(4, moves.length);
        for (int[] move : moves) {
            assertEquals(1, Math.abs(move[0] - position[0]) + Math.abs(move[1] - position[1]));
            player.move(move, map);
            assertNull(page.getAttack(map));
        }

        int[][] diagonals = {{4, 4}, {4, 6}, {6, 4}, {6, 6}};
        for (int[] diagonal : diagonals) {
            player.move(diagonal, map);
            assertArrayEquals(diagonal, page.getAttack(map));
        }
    }

    @Test
    void playerCapturesEnemyAndOccupiesItsSquare() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        Enemy enemy = new Enemy.Page(map);
        int[] playerPosition = {5, 5};
        int[] enemyPosition = {4, 4};
        player.move(playerPosition, map);
        enemy.move(enemyPosition, map);

        player.take(enemy, map);

        assertNull(enemy.getPosition());
        assertFalse(map.getCell(playerPosition).getOccupied());
        assertArrayEquals(enemyPosition, player.getPosition());
        assertArrayEquals(enemyPosition, map.getPlayer());
        assertEquals("V", map.getCell(enemyPosition).toString());
        assertEquals(3, player.getBodyDoubles());
    }

    @Test
    void attackingEnemySacrificesItselfAndUsesOneBodyDouble() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        Enemy enemy = new Enemy.Page(map);
        int[] playerPosition = {5, 5};
        int[] enemyPosition = {4, 4};
        player.move(playerPosition, map);
        enemy.move(enemyPosition, map);
        ArrayList<Enemy> enemies = new ArrayList<>();
        enemies.add(enemy);

        new GameController().moveEnemies(enemies, map, player);

        assertTrue(enemies.isEmpty());
        assertNull(enemy.getPosition());
        assertFalse(map.getCell(enemyPosition).getOccupied());
        assertArrayEquals(playerPosition, map.getPlayer());
        assertEquals(2, player.getBodyDoubles());
    }

    @Test
    void fatalCaptureStopsRemainingEnemyTurns() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        int[] playerPosition = {5, 5};
        player.move(playerPosition, map);
        // Use up all three body doubles so the next capture ends the game.
        for (int i = 0; i < 3; i++) {
            player.loseBodyDouble(map);
        }
        assertArrayEquals(playerPosition, map.getPlayer());
        assertEquals(0, player.getBodyDoubles());
        player.setInCheck(true);

        Enemy attackingEnemy = new Enemy.Knight(map);
        attackingEnemy.move(new int[]{3, 4}, map);
        Enemy remainingEnemy = new Enemy.Page(map);
        int[] remainingPosition = {1, 1};
        remainingEnemy.move(remainingPosition, map);
        ArrayList<Enemy> enemies = new ArrayList<>();
        enemies.add(attackingEnemy);
        enemies.add(remainingEnemy);

        new GameController().moveEnemies(enemies, map, player);

        assertNull(player.getPosition());
        assertNull(map.getPlayer());
        assertFalse(map.getCell(playerPosition).getOccupied());
        assertFalse(player.isInCheck());
        assertNull(attackingEnemy.getPosition());
        assertEquals(1, enemies.size());
        assertSame(remainingEnemy, enemies.get(0));
        assertArrayEquals(remainingPosition, remainingEnemy.getPosition());
    }
}
