import java.util.ArrayList;
import java.util.Random;

/**
 * CS Tools Final Project, MapGenerator class
 *
 * This class creates a board and places walls based on the level.
 *
 * @author Aydin Qazi
 *
 * @version Nov 29, 2026
 *
 */
public class MapGenerator {
    private final Random random = new Random();

    public Map createMap(int level) {
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("The level must be from 1 to 5.");
        }

        int rows = 9 + random.nextInt(3);
        int columns = 9 + random.nextInt(3);
        Map map = new Map(new int[]{rows, columns}, "Dungeon", level);
        int walls = (level - 1) * 2;
        for (int i = 0; i < walls; i++) {
            placeWall(map);
        }
        return map;
    }

    private void placeWall(Map map) {
        ArrayList<int[]> tiles = map.getSpawnTiles(1, map.getDimensions()[0] - 2);
        // Try each open tile at most once for this wall.
        while (!tiles.isEmpty()) {
            int[] position = tiles.remove(random.nextInt(tiles.size()));
            Map.Cell cell = map.getCell(position);
            cell.addState("inaccessible");
            if (isConnected(map)) {
                return;
            }
            cell.removeState("inaccessible");
        }
        throw new IllegalStateException("Could not place a wall without blocking part of the board.");
    }

    private boolean isConnected(Map map) {
        int[] dimensions = map.getDimensions();
        ArrayList<int[]> openTiles = map.getSpawnTiles(1, dimensions[0] - 2);
        boolean[][] visited = new boolean[dimensions[0]][dimensions[1]];
        ArrayList<int[]> connectedTiles = new ArrayList<>();
        int[] start = openTiles.get(0);
        connectedTiles.add(start);
        visited[start[0]][start[1]] = true;

        // Check reachability using the Vagabond's eight directions.
        for (int k = 0; k < connectedTiles.size(); k++) {
            int[] position = connectedTiles.get(k);
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    int row = position[0] + i;
                    int column = position[1] + j;
                    int[] next = {row, column};
                    if (!visited[row][column] && map.getCell(next).isTraverseable()) {
                        visited[row][column] = true;
                        connectedTiles.add(next);
                    }
                }
            }
        }
        return connectedTiles.size() == openTiles.size();
    }
}
