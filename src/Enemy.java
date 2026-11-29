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

    public Enemy(Map map, String enemyType) {
        super(getSpawn(map));
        this.enemyType = enemyType;
        map.getCell(super.getPosition()).setOccupied(true);
        map.getCell(super.getPosition()).addState(enemyType);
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
}
