import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CS Tools Final Project, MapGeneratorTest class
 *
 * This class contains JUnit tests for generated board layouts.
 *
 * @author Aydin Qazi
 *
 * @version Nov 29, 2026
 *
 */
public class MapGeneratorTest {
    @Test
    void generatedMapsKeepTheirBordersAndUseTheLevelWallCount() {
        MapGenerator generator = new MapGenerator();
        for (int level : new int[]{1, 2, 5}) {
            Map map = generator.createMap(level);
            int[] dimensions = map.getDimensions();
            int rows = dimensions[0];
            int cols = dimensions[1];
            assertTrue(rows >= 9 && rows <= 11);
            assertTrue(cols >= 9 && cols <= 11);

            int walls = 0;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    Map.Cell cell = map.getCell(new int[]{row, col});
                    if (row == 0 || row == rows - 1 || col == 0 || col == cols - 1) {
                        assertEquals("*", cell.toString());
                        assertFalse(cell.isTraverseable());
                    } else if (cell.isTraverseable()) {
                        assertEquals("O", cell.toString());
                    } else {
                        assertEquals("#", cell.toString());
                        walls++;
                    }
                }
            }
            assertEquals((level - 1) * 2, walls);
        }
    }

    @Test
    void everyOpenSquareCanBeReachedUsingVagabondMoves() {
        Map map = new MapGenerator().createMap(5);
        int[] dimensions = map.getDimensions();
        boolean[][] visited = new boolean[dimensions[0]][dimensions[1]];
        ArrayList<int[]> reached = new ArrayList<>();
        int openSquares = 0;

        for (int row = 1; row < dimensions[0] - 1; row++) {
            for (int col = 1; col < dimensions[1] - 1; col++) {
                int[] position = {row, col};
                if (map.getCell(position).isTraverseable()) {
                    openSquares++;
                    if (reached.isEmpty()) {
                        reached.add(position);
                        visited[row][col] = true;
                    }
                }
            }
        }
        assertTrue(openSquares > 0);

        // Each reachable square can lead to any of its eight neighbors.
        for (int index = 0; index < reached.size(); index++) {
            int[] position = reached.get(index);
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    int row = position[0] + i;
                    int col = position[1] + j;
                    int[] neighbor = {row, col};
                    if (!visited[row][col] && map.getCell(neighbor).isTraverseable()) {
                        visited[row][col] = true;
                        reached.add(neighbor);
                    }
                }
            }
        }
        assertEquals(openSquares, reached.size());
    }
}
