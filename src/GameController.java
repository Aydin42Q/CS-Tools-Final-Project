import java.util.ArrayList;
import java.util.Arrays;

/**
 * CS Tools Final Project, GameController class
 *
 * This class runs the game loop and handles player input, enemy turns,
 * win and loss messages, and restarting after a board is cleared.
 *
 * @author Aydin Qazi
 *
 * @version Nov 28, 2026
 *
 */
public class GameController implements Runnable{
    
    public GameController() {
    }

    @Override 
    public void run() {
        while (playBoard()) {
            if (!restartBoard()) {
                break;
            }
        }
    }

    // A board clear returns true so the player can choose to restart.
    boolean playBoard() {
        Map map = new Map(new int[]{10, 10}, "test", -1);
        map.displayMap();
        Player player;
        ArrayList<Enemy> enemies = new ArrayList<>();
        try {
            player = new Player(map);
            enemies.add(new Enemy.Page(map));
            enemies.add(new Enemy.Knight(map));
            enemies.add(new Enemy.Page(map));
            enemies.add(new Enemy.Knight(map));
        } catch (IllegalStateException e) {
            IO.println("Could not start the board. " + e.getMessage());
            return false;
        }

        for (Enemy enemy : enemies) {
            IO.println(enemy.getClass().getSimpleName() + " spawned at " +
                Arrays.toString(enemy.getPosition()));

            // The X markers show where each enemy can move.
            int[][] moves = enemy.getAvailableMoves(map);
            
            for (int[] move : moves) {
                if (!map.getCell(move).getOccupied()) {
                    map.getCell(move).addState("threatened");
                }
            }
        }
        while (true) {
            // Check uses each enemy's capture pattern.
            player.setInCheck(false);
            for (Enemy enemy : enemies) {
                if (enemy.getAttack(map) != null) {
                    player.setInCheck(true);
                    break;
                }
            }
            int[][] movelist = player.getAvailableMoves(map);
            for (int[] move : movelist) {
                if (!map.getCell(move).getOccupied()) {
                    map.getCell(move).addState("move");
                }
            }
            map.displayMap();
            IO.println("Body Doubles: " + player.getBodyDoubles());
            if (player.isInCheck()) {
                IO.println("You are in check!");
            }
            int[] move = readMove(movelist);
            if (move == null) {
                return false;
            }
            // Clear the old markers before any pieces move.
            for (Enemy enemy : enemies) {
                int[][] moves = enemy.getAvailableMoves(map);
                for (int[] m : moves) {
                    map.getCell(m).removeState("threatened");
                }
                
            }
            for (int[] m : movelist) {
                map.getCell(m).removeState("move");
            }
            Enemy target = null;
            for (Enemy enemy : enemies) {
                if (Arrays.equals(enemy.getPosition(), move)) {
                    target = enemy;
                    break;
                }
            }
            if (target == null) {
                player.move(move, map);
            } else {
                player.take(target, map);
                enemies.remove(target);
                IO.println("You took a " + target.getClass().getSimpleName() + ".");
            }
            moveEnemies(enemies, map, player);

            // The last enemy can sacrifice itself and take the Vagabond in the same turn.
            if (player.getPosition() == null) {
                IO.println("You lost! The Vagabond was taken with no body doubles left.");
                return false;
            }
            if (enemies.isEmpty()) {
                IO.println("You won! You cleared the board.");
                return true;
            }

            for (Enemy enemy : enemies) {
                int[][] moves = enemy.getAvailableMoves(map);
                
                for (int[] m : moves) {
                    if (!map.getCell(m).getOccupied()) {
                        map.getCell(m).addState("threatened");
                    }
                }
            }
            

        }
    }

    private int[] readMove(int[][] movelist) {
        while (true) {
            IO.println("Enter a move from the list (row,column), or Exit.");
            for (int[] move : movelist) {
                IO.print(move[0] + "," + move[1] + " ");
            }
            IO.println();

            String input = IO.readln();
            if (input == null || input.strip().equalsIgnoreCase("Exit")) {
                return null;
            }
            int[] move = getMove(input);
            if (move == null) {
                IO.println("Enter two whole numbers separated by a comma or space.");
                continue;
            }
            for (int[] availableMove : movelist) {
                if (Arrays.equals(availableMove, move)) {
                    return move;
                }
            }
            IO.println("Choose a move from the list.");
        }
    }

    static int[] getMove(String input) {
        if (input == null) {
            return null;
        }
        // Keep empty fields so a missing coordinate can be rejected.
        String[] coordinates = input.strip().split("\\s*,\\s*|\\s+", -1);
        if (coordinates.length != 2) {
            return null;
        }
        try {
            return new int[]{Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1])};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean restartBoard() {
        while (true) {
            IO.println("Play again? (y/N)");
            String answer = IO.readln();
            if (answer == null) {
                return false;
            }
            answer = answer.strip();
            if (answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.isEmpty() || answer.equalsIgnoreCase("no") || answer.equalsIgnoreCase("n") ||
                answer.equalsIgnoreCase("exit")) {
                return false;
            }
            IO.println("Enter yes to play again or no to exit.");
        }
    }

    public void moveEnemies(ArrayList<Enemy> enemies, Map map, Player player) {
        
        for (int i = 0; i < enemies.size() && player.getPosition() != null; i++) {
            Enemy enemy = enemies.get(i);
            if (enemy.getAttack(map) != null) {
                int bodyDoubles = player.getBodyDoubles();
                enemy.take(player, map);
                if (player.getBodyDoubles() < bodyDoubles) {
                    IO.println("You lost a body double to a " + enemy.getClass().getSimpleName() + ".");
                }
                enemies.remove(i);
                // The next enemy has shifted into this index.
                i--;
            } else {
                int[] playerPos = map.getPlayer();
                int xDiff;
                int yDiff;
                int bestDistance = Integer.MAX_VALUE;
                int[] bestMove = null;
                // Count row and column steps to find the move closest to the Vagabond.
                for (int[] move : enemy.getAvailableMoves(map)){
                    xDiff = Math.abs(move[0] - playerPos[0]);
                    yDiff = Math.abs(move[1] - playerPos[1]);
                    int distance = xDiff + yDiff;
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        bestMove = move;
                    }

                }
                
                if (bestMove != null) {
                    enemy.move(bestMove, map);
                }
            }
        }
    }
    

}
