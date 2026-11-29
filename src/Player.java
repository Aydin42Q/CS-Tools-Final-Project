import java.util.ArrayList;

/**
 * CS Tools Final Project, Player class
 *
 * This class represents the Vagabond and handles movement, captures,
 * body doubles, and check.
 *
 * @author Aydin Qazi
 *
 * @version Nov 29, 2026
 *
 */
public class Player extends Entity {
    static final int MAX_BODY_DOUBLES = 3;
    private int bodyDoubles;
    private boolean inCheck;

    public Player(Map map) {
        this(map, MAX_BODY_DOUBLES);
    }

    public Player(Map map, int bodyDoubles) {
        super(getSpawn(map));
        this.bodyDoubles = bodyDoubles;
        map.getCell(super.getPosition()).setOccupied(true);
        map.getCell(super.getPosition()).addState("Player");
        
    }

    public static int[] getSpawn(Map map) {
        int x = map.getDimensions()[0];
        // The Vagabond starts in the lower half of the board.
        return map.getSpawn(x/2, x - 2);
    }

    @Override 
    public void move(int[] position, Map map) {
        int[] old = super.getPosition();
        map.getCell(old).setOccupied(false);
        map.getCell(old).removeState("Player");
        map.getCell(position).setOccupied(true);
        map.getCell(position).addState("Player");
        super.setPosition(position);
    }

    @Override
    public void take(Entity entity, Map map) {
        if (super.getPosition() != null && entity instanceof Enemy enemy && enemy.getPosition() != null) {
            // Keep the enemy's square before removal clears its position.
            int[] position = enemy.getPosition();
            enemy.remove(map);
            move(position, map);
        }
    }

    public int getBodyDoubles() {
        return bodyDoubles;
    }

    public boolean isInCheck() {
        return inCheck;
    }

    public void setInCheck(boolean inCheck) {
        this.inCheck = inCheck;
    }

    public void loseBodyDouble(Map map) {
        if (bodyDoubles > 0) {
            bodyDoubles--;
        } else {
            // The next capture after the last body double removes the Vagabond.
            int[] position = super.getPosition();
            map.getCell(position).setOccupied(false);
            map.getCell(position).removeState("Player");
            super.setPosition(null);
            inCheck = false;
        }
    }

    @Override 
    public int[][] getAvailableMoves(Map map) {
        ArrayList<int[]> moves = new ArrayList<>();
        int[] position = super.getPosition();
        int x = position[0];
        int y = position[1];

        // Enemy squares stay in the move list so the Vagabond can capture them.
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++){
                if (map.getCell(new int[]{x + i, y + j}).isTraverseable() && (i != 0 || j != 0)) {
                    moves.add(new int[]{x + i, y + j});
                }
            }
        }

        return moves.toArray(new int[0][0]);
    }

}
