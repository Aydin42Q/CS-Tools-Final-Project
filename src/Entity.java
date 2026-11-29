/**
 * CS Tools Final Project, Entity class
 *
 * This class stores a piece's position and defines its movement and capture methods.
 *
 * @author Aydin Qazi
 * @version Nov 28, 2026
 */
public abstract class Entity {
    // Positions store the row and column. A piece removed from the board has a null position.
    private int[] position;

    public Entity(int[] position) {
        this.position = position;
    }

    public int[] getPosition() {
        return position;
    }

    public void setPosition(int[] position) {
        this.position = position;
    }
    
    
    public abstract void move(int[] position, Map map);
    public abstract void take(Entity entity, Map map);
    public abstract int[][] getAvailableMoves(Map map);

}
