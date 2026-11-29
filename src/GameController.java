import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * CS Tools Final Project, GameController class
 *
 * This class runs the game loop and handles player input, enemy turns,
 * win and loss messages, and moving to the next level.
 *
 * @author Aydin Qazi
 *
 * @version Nov 29, 2026
 *
 */
public class GameController implements Runnable{
    private static final int FINAL_LEVEL = 5;
    private static final int[] SKIP_MOVE = new int[0];

    public GameController() {
    }

    @Override 
    public void run() {
        MapGenerator mapGenerator = new MapGenerator();
        int bodyDoubles = Player.MAX_BODY_DOUBLES;
        for (int level = 1; level <= FINAL_LEVEL; level++) {
            Map map;
            Player player;
            ArrayList<Enemy> enemies;
            try {
                map = mapGenerator.createMap(level);
                player = new Player(map, bodyDoubles);
                enemies = spawnEnemies(map, level);
            } catch (IllegalStateException e) {
                IO.println("Could not start the board. " + e.getMessage());
                return;
            }
            if (!playBoard(map, player, enemies, level)) {
                return;
            }

            if (level < FINAL_LEVEL) {
                bodyDoubles = Math.min(Player.MAX_BODY_DOUBLES, player.getBodyDoubles() + 1);
            }
        }
        IO.println("You won! You cleared all " + FINAL_LEVEL + " levels.");
    }

    ArrayList<Enemy> spawnEnemies(Map map, int level) {
        int spawnTiles = map.getSpawnTiles(1, Enemy.getLastSpawnRow(map)).size();
        int spawnTokens = spawnTiles / (7 - level);
        if (spawnTokens > spawnTiles) {
            throw new IllegalStateException("Not enough free enemy spawn tiles for level " + level + ".");
        }

        ArrayList<Enemy> enemies = new ArrayList<>();
        // Costs and weights follow the order Page, Knight, Rook, Bishop, Queen.
        int[] costs = {1, 2, 3, 3, 5};
        int[] weights = getSpawnWeights(level);
        Random random = new Random();
        while (spawnTokens > 0) {
            int totalWeight = 0;
            // Only include pieces that fit in the remaining budget.
            for (int i = 0; i < costs.length && costs[i] <= spawnTokens; i++) {
                totalWeight += weights[i];
            }

            int roll = random.nextInt(totalWeight);
            int choice = 0;
            while (roll >= weights[choice]) {
                roll -= weights[choice];
                choice++;
            }
            switch (choice) {
                case 0 -> enemies.add(new Enemy.Page(map));
                case 1 -> enemies.add(new Enemy.Knight(map));
                case 2 -> enemies.add(new Enemy.Rook(map));
                case 3 -> enemies.add(new Enemy.Bishop(map));
                case 4 -> enemies.add(new Enemy.Queen(map));
                default -> throw new IllegalStateException("No enemy was selected.");
            }
            spawnTokens -= costs[choice];
        }
        return enemies;
    }

    static int[] getSpawnWeights(int level) {
        if (level == FINAL_LEVEL) {
            return new int[]{4, 2, 2, 2, 1};
        }
        if (level >= 3) {
            return new int[]{3, 2, 2, 2, 0};
        }
        return new int[]{2, 1, 0, 0, 0};
    }

    // Clearing or skipping the board lets the game advance.
    boolean playBoard(Map map, Player player, ArrayList<Enemy> enemies, int level) {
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
            if (move == SKIP_MOVE) {
                IO.println("Skipped level " + level + ".");
                return true;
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
                IO.println("Level " + level + " cleared!");
                return level == FINAL_LEVEL || continueToNextLevel();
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
            if (input.strip().equalsIgnoreCase("Skip")) {
                return SKIP_MOVE;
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

    private boolean continueToNextLevel() {
        while (true) {
            IO.println("Press Enter to continue, or type Exit.");
            String answer = IO.readln();
            if (answer == null || answer.strip().equalsIgnoreCase("Exit")) {
                return false;
            }
            if (answer.isBlank() || answer.strip().equalsIgnoreCase("Skip")) {
                return true;
            }
        }
    }

    public void moveEnemies(ArrayList<Enemy> enemies, Map map, Player player) {
        
        for (int i = 0; i < enemies.size() && player.getPosition() != null; i++) {
            Enemy enemy = enemies.get(i);
            if (!enemy.canActThisTurn()) {
                continue;
            }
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
