import java.util.ArrayList;

/**
 * CS Tools Final Project, Enemy class
 *
 * This class handles the spawning and capture rules shared by all enemies.
 *
 * @author Aydin Qazi
 * @version Nov 29, 2026
 */
public abstract class Enemy extends Entity {
    private final String enemyType;
    private final int turnInterval;
    private int turnsUntilAct;

    public Enemy(Map map, String enemyType) {
        this(map, enemyType, 1);
    }

    private Enemy(Map map, String enemyType, int turnInterval) {
        super(getSpawn(map));
        this.enemyType = enemyType;
        this.turnInterval = turnInterval;
        map.getCell(super.getPosition()).setOccupied(true);
        map.getCell(super.getPosition()).addState(enemyType);
    }

    // A zero countdown lets a piece act on its first turn.
    boolean canActThisTurn() {
        if (turnsUntilAct > 0) {
            turnsUntilAct--;
            return false;
        }
        turnsUntilAct = turnInterval - 1;
        return true;
    }

    public static int[] getSpawn(Map map) {
        // Enemies start in the upper half of the board.
        return map.getSpawn(1, getLastSpawnRow(map));
    }

    static int getLastSpawnRow(Map map) {
        int x = map.getDimensions()[0];
        return x - (x/2) - 1;
    }

    @Override
    public void take(Entity entity, Map map) {
        if (super.getPosition() != null && entity instanceof Player player && player.getPosition() != null) {
            player.loseBodyDouble(map);
            // The attacker is removed even when the Vagabond has a body double.
            remove(map);
        }
    }

    void remove(Map map) {
        map.getCell(super.getPosition()).setOccupied(false);
        map.getCell(super.getPosition()).removeState(enemyType);
        super.setPosition(null);
    }

    // Return the Vagabond's position when it can be captured, or null otherwise.
    public abstract int[] getAttack(Map map);

    /**
     * CS Tools Final Project, Page class
     *
     * This class represents an enemy that moves one square horizontally or vertically and captures diagonally.
     *
     * @author Aydin Qazi
     * @version Nov 28, 2026
     */
    public static class Page extends Enemy {

        public Page(Map map) {
            super(map, "Page");
        }

        @Override 
        public void move(int[] position, Map map) {
            int[] old = super.getPosition();
            map.getCell(old).setOccupied(false);
            map.getCell(old).removeState("Page");
            map.getCell(position).setOccupied(true);
            map.getCell(position).addState("Page");
            super.setPosition(position);
        }

        @Override
        public int[][] getAvailableMoves(Map map) {
            ArrayList<int[]> moves = new ArrayList<>();
            int[] position = super.getPosition();
            int x = position[0];
            int y = position[1];

            for (int i = -1; i <= 1; i++) {
                if (map.getCell(new int[]{x + i, y}).isTraverseable() && i != 0 &&
                    !map.getCell(new int[]{x + i, y}).getOccupied()) {
                    moves.add(new int[]{x + i, y});
                }
            }
            for (int i = -1; i <= 1; i++){
                if (map.getCell(new int[]{x, y + i}).isTraverseable() && i != 0 &&
                    !map.getCell(new int[]{x, y + i}).getOccupied()) {
                    moves.add(new int[]{x, y + i});
                }
            }
            
            return moves.toArray(new int[0][0]);
        }

        @Override
        public int[] getAttack(Map map) {
            int[] position = super.getPosition();
            int x = position[0];
            int y = position[1];

            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++){
                    if ((i != 0 && j != 0) && map.getCell(new int[]{x + i, y + j})
                        .getState()[map.getCell(new int[]{x + i, y + j}).getState().length - 1]
                        .equals("Player")) {
                    return (new int[]{x + i, y + j});
                    }
                }
            }

            return null;
        }
    }

    /**
     * CS Tools Final Project, Knight class
     *
     * This class represents an enemy that jumps in an L shape to move or capture.
     *
     * @author Aydin Qazi
     * @version Nov 28, 2026
     */
    public static class Knight extends Enemy {

        public Knight(Map map) {
            super(map, "Knight");
        }

        @Override 
        public void move(int[] position, Map map) {
            int[] old = super.getPosition();
            map.getCell(old).setOccupied(false);
            map.getCell(old).removeState("Knight");
            map.getCell(position).setOccupied(true);
            map.getCell(position).addState("Knight");
            super.setPosition(position);
        }

        @Override
        public int[][] getAvailableMoves(Map map) {
            ArrayList<int[]> moves = new ArrayList<>();
            int[] dimensions = map.getDimensions();
            int xMax = dimensions[0];
            int yMax = dimensions[1];
            int[] position = super.getPosition();
            int x = position[0];
            int y = position[1];

            for (int i = -2; i <= 2; i++) {
                for (int j = -2; j <= 2; j++){
                    if ((x + i > 0) && (y + j > 0) && 
                        (x + i < xMax) && (y + j < yMax) && 
                        ((Math.abs(i) == 2 && Math.abs(j) == 1) || 
                        (Math.abs(i) == 1 && Math.abs(j) == 2)) && 
                        !map.getCell(new int[]{x + i, y + j}).getOccupied() &&
                        map.getCell(new int[]{x + i, y + j}).isTraverseable()) {
                        
                        moves.add(new int[]{x + i, y + j});
                    }
                }
            }

            
            
            return moves.toArray(new int[0][0]);
        }

        @Override
        public int[] getAttack(Map map) {
            int[] dimensions = map.getDimensions();
            int xMax = dimensions[0];
            int yMax = dimensions[1];
            int[] position = super.getPosition();
            int x = position[0];
            int y = position[1];

            for (int i = -2; i <= 2; i++) {
                for (int j = -2; j <= 2; j++){
                    if ((x + i > 0) && (y + j > 0) && 
                        (x + i < xMax) && (y + j < yMax) && 
                        ((Math.abs(i) == 2 && Math.abs(j) == 1) || 
                        (Math.abs(i) == 1 && Math.abs(j) == 2)) && 
                        map.getCell(new int[]{x + i, y + j})
                        .getState()[map.getCell(new int[]{x + i, y + j}).getState().length - 1]
                        .equals("Player")) {
                        return (new int[]{x + i, y + j});
                    }
                }
            }

            return null;
        }
    }

    /**
     * CS Tools Final Project, SlidingEnemy class
     *
     * This class shares straight and diagonal movement for Bishops, Rooks, and Queens.
     *
     * @author Aydin Qazi
     * @version Nov 29, 2026
     */
    private abstract static class SlidingEnemy extends Enemy {
        private final int[][] directions;

        private SlidingEnemy(Map map, String enemyType, int turnInterval, int[][] directions) {
            super(map, enemyType, turnInterval);
            this.directions = directions;
        }

        @Override
        public void move(int[] position, Map map) {
            int[] old = super.getPosition();
            map.getCell(old).setOccupied(false);
            map.getCell(old).removeState(super.enemyType);
            map.getCell(position).setOccupied(true);
            map.getCell(position).addState(super.enemyType);
            super.setPosition(position);
        }

        @Override
        public int[][] getAvailableMoves(Map map) {
            ArrayList<int[]> moves = new ArrayList<>();
            for (int[] position : getReachableTiles(map)) {
                if (!map.getCell(position).getOccupied()) {
                    moves.add(position);
                }
            }
            return moves.toArray(new int[0][0]);
        }

        @Override
        public int[] getAttack(Map map) {
            for (int[] position : getReachableTiles(map)) {
                Map.Cell cell = map.getCell(position);
                if (cell.getOccupied()) {
                    for (String state : cell.getState()) {
                        if (state.equals("Player")) {
                            return position;
                        }
                    }
                }
            }
            return null;
        }

        private ArrayList<int[]> getReachableTiles(Map map) {
            ArrayList<int[]> tiles = new ArrayList<>();
            int[] dimensions = map.getDimensions();
            int[] position = super.getPosition();

            for (int[] direction : directions) {
                int row = position[0] + direction[0];
                int col = position[1] + direction[1];
                while (row > 0 && row < dimensions[0] - 1 &&
                    col > 0 && col < dimensions[1] - 1) {
                    int[] next = {row, col};
                    Map.Cell cell = map.getCell(next);
                    if (!cell.isTraverseable()) {
                        break;
                    }
                    tiles.add(next);
                    // The first piece stops the ray. It can be captured if it is the Vagabond.
                    if (cell.getOccupied()) {
                        break;
                    }
                    row += direction[0];
                    col += direction[1];
                }
            }
            return tiles;
        }
    }

    /**
     * CS Tools Final Project, Bishop class
     *
     * This class represents an enemy that moves and captures diagonally.
     *
     * @author Aydin Qazi
     * @version Nov 29, 2026
     */
    public static class Bishop extends SlidingEnemy {

        public Bishop(Map map) {
            super(map, "Bishop", 2, new int[][]{{-1, -1}, {-1, 1}, {1, -1}, {1, 1}});
        }
    }

    /**
     * CS Tools Final Project, Rook class
     *
     * This class represents an enemy that moves and captures horizontally or vertically.
     *
     * @author Aydin Qazi
     * @version Nov 29, 2026
     */
    public static class Rook extends SlidingEnemy {

        public Rook(Map map) {
            super(map, "Rook", 2, new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}});
        }
    }

    /**
     * CS Tools Final Project, Queen class
     *
     * This class represents an enemy that combines the Bishop and Rook movement rules.
     *
     * @author Aydin Qazi
     * @version Nov 29, 2026
     */
    public static class Queen extends SlidingEnemy {

        public Queen(Map map) {
            super(map, "Queen", 3, new int[][]{
                {-1, -1}, {-1, 0}, {-1, 1}, {0, -1},
                {0, 1}, {1, -1}, {1, 0}, {1, 1}
            });
        }
    }
}
