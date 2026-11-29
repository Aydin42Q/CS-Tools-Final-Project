import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CS Tools Final Project, SlidingEnemyTest class
 *
 * This class contains JUnit tests for Rook, Bishop, and Queen movement, attacks, and cooldowns.
 *
 * @author Aydin Qazi
 *
 * @version Nov 29, 2026
 *
 */
public class SlidingEnemyTest {
    @Test
    void rookMovesStraightAndCannotAttackThroughAWall() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        int[] playerPosition = {4, 7};
        player.move(playerPosition, map);
        Enemy rook = new Enemy.Rook(map);
        int[] rookPosition = {4, 3};
        rook.move(rookPosition, map);

        assertEquals("R", map.getCell(rookPosition).toString());
        assertArrayEquals(playerPosition, rook.getAttack(map));
        assertFalse(containsMove(rook.getAvailableMoves(map), 4, 8));

        map.getCell(new int[]{4, 5}).addState("inaccessible");
        int[][] moves = rook.getAvailableMoves(map);
        assertTrue(containsMove(moves, 4, 4));
        assertTrue(containsMove(moves, 1, 3));
        assertFalse(containsMove(moves, 3, 4));
        assertFalse(containsMove(moves, 4, 5));
        assertFalse(containsMove(moves, 4, 6));
        assertNull(rook.getAttack(map));
    }

    @Test
    void bishopMovesDiagonallyAndCannotAttackThroughAnotherPiece() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        int[] playerPosition = {8, 8};
        player.move(playerPosition, map);
        Enemy bishop = new Enemy.Bishop(map);
        int[] bishopPosition = {4, 4};
        bishop.move(bishopPosition, map);

        assertEquals("B", map.getCell(bishopPosition).toString());
        assertArrayEquals(playerPosition, bishop.getAttack(map));

        Enemy page = new Enemy.Page(map);
        page.move(new int[]{6, 6}, map);
        int[][] moves = bishop.getAvailableMoves(map);
        assertTrue(containsMove(moves, 5, 5));
        assertTrue(containsMove(moves, 2, 2));
        assertFalse(containsMove(moves, 4, 5));
        assertFalse(containsMove(moves, 6, 6));
        assertFalse(containsMove(moves, 7, 7));
        assertNull(bishop.getAttack(map));
    }

    @Test
    void queenMovesAndAttacksOnStraightAndDiagonalPaths() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        int[] straightTarget = {4, 8};
        player.move(straightTarget, map);
        Enemy queen = new Enemy.Queen(map);
        int[] queenPosition = {4, 4};
        queen.move(queenPosition, map);

        assertEquals("Q", map.getCell(queenPosition).toString());
        assertArrayEquals(straightTarget, queen.getAttack(map));
        int[] diagonalTarget = {8, 8};
        player.move(diagonalTarget, map);
        assertArrayEquals(diagonalTarget, queen.getAttack(map));

        map.getCell(new int[]{4, 6}).addState("inaccessible");
        map.getCell(new int[]{6, 6}).addState("inaccessible");
        int[][] moves = queen.getAvailableMoves(map);
        assertTrue(containsMove(moves, 4, 5));
        assertTrue(containsMove(moves, 5, 5));
        assertFalse(containsMove(moves, 4, 7));
        assertFalse(containsMove(moves, 7, 7));
        assertFalse(containsMove(moves, 5, 6));
        assertNull(queen.getAttack(map));
        player.move(straightTarget, map);
        assertNull(queen.getAttack(map));
    }

    @Test
    void slidingEnemiesActOnTheirOwnScheduleAndStillThreatenDuringCooldown() {
        Map map = new Map(new int[]{10, 10}, "test", 1);
        Player player = new Player(map);
        int[] playerPosition = {8, 8};
        player.move(playerPosition, map);
        Enemy queen = new Enemy.Queen(map);
        queen.move(new int[]{4, 4}, map);
        Enemy rook = new Enemy.Rook(map);
        Enemy bishop = new Enemy.Bishop(map);

        for (int turn = 1; turn <= 7; turn++) {
            assertEquals(turn % 2 == 1, rook.canActThisTurn());
            assertEquals(turn % 2 == 1, bishop.canActThisTurn());
            assertEquals((turn - 1) % 3 == 0, queen.canActThisTurn());
            assertArrayEquals(playerPosition, queen.getAttack(map));
        }
    }

    private boolean containsMove(int[][] moves, int row, int col) {
        for (int[] move : moves) {
            if (move[0] == row && move[1] == col) {
                return true;
            }
        }
        return false;
    }
}
