import java.util.ArrayList;
import java.util.Random;

/**
 * CS Tools Final Project, Map class
 *
 * This class stores the board and displays its tiles and coordinates in the terminal.
 *
 * @author Aydin Qazi
 * @version Nov 29, 2026
 */
public class Map {
    private Cell[][] map;
    
    private String mapName;
    private int mapLevel;
    private int[] dimensions;


    public Map (int[] dimensions, String mapName, int mapLevel) {
        this.dimensions = dimensions;
        map = new Cell[dimensions[0]][dimensions[1]];
        for (int i = 0; i < dimensions[0]; i++) {
            for (int j = 0; j < dimensions[1]; j++) {
                if (i != 0 && i != dimensions[0] - 1 && j != 0 && j != dimensions[1] - 1){
                    map[i][j] = new Cell(new String[]{"terrain", "normal"});
                } else {
                    map[i][j] = new Cell(new String[]{"border", "inaccessible"});
                }
            }
        }
        this.mapName = mapName;
        this.mapLevel = mapLevel;

    }

    public int[] getDimensions() {
        return dimensions;
    }

    public void displayMap() {
        IO.println(mapName + ": Level " + mapLevel);
        // Use the largest coordinates to keep the labels lined up with the tiles.
        int rowWidth = String.valueOf(map.length - 1).length();
        int colWidth = String.valueOf(dimensions[1] - 1).length();
        String rowFormat = "%" + rowWidth + "s |";
        String colFormat = " %" + colWidth + "s";

        IO.print(" ".repeat(rowWidth + 2));
        for (int j = 0; j < dimensions[1]; j++) {
            IO.print(String.format(colFormat, j));
        }
        IO.println();

        for (int i = 0; i < map.length; i++) {
            IO.print(String.format(rowFormat, i));
            for (Cell cell : map[i]) {
                IO.print(String.format(colFormat, cell));
            }
            IO.println();
        }
    }

    public Cell getCell(int[] position) {
        return map[position[0]][position[1]];
    }

    int[] getSpawn(int firstRow, int lastRow) {
        ArrayList<int[]> spawnTiles = getSpawnTiles(firstRow, lastRow);
        if (spawnTiles.isEmpty()) {
            throw new IllegalStateException("No free spawn tiles in rows " + firstRow + " through " + lastRow + ".");
        }

        Random random = new Random();
        return spawnTiles.get(random.nextInt(spawnTiles.size()));
    }

    ArrayList<int[]> getSpawnTiles(int firstRow, int lastRow) {
        if (dimensions[0] < 3 || dimensions[1] < 3) {
            throw new IllegalStateException("No free spawn tiles. The board must be at least 3 rows by 3 columns.");
        }

        // Find the free tiles first so spawning always finishes.
        ArrayList<int[]> spawnTiles = new ArrayList<>();
        for (int i = firstRow; i <= lastRow; i++) {
            for (int j = 1; j < dimensions[1] - 1; j++) {
                int[] position = new int[]{i, j};
                Cell cell = getCell(position);
                if (!cell.getOccupied() && cell.isTraverseable()) {
                    spawnTiles.add(position);
                }
            }
        }

        return spawnTiles;
    }

    public int[] getPlayer() {
        for (int x = 0; x < dimensions[0]; x++) {
            for (int y = 0; y < dimensions[1]; y++) {
                for (String state : getCell(new int[]{x, y}).getState()) {
                    if (state.equals("Player")) {
                        return new int[]{x, y};
                    }
                }
            }
        }
        return null;
    }



    /**
     * CS Tools Final Project, Cell class
     *
     * This class tracks the state of one tile and determines its display symbol.
     *
     * @author Aydin Qazi
     * @version Nov 28, 2026
     */
    public class Cell {
        private ArrayList<String> state = new ArrayList<>();
        private boolean isOccupied;
        
        private Cell (String[] state) {
            for (String s : state) {
                this.state.add(s);
            }
            isOccupied = false;
        }

    

        public boolean getOccupied() {
            return isOccupied;
        }

        public void setOccupied(boolean b) {
            isOccupied = b;
        }

        public void addState(String state) {
            this.state.add(state);
        }

        public void removeState(String state) {
            this.state.remove(state);
        }

        public String[] getState() {
            return state.toArray(new String[0]);
        }

        public boolean isTraverseable() {
            return !state.contains("inaccessible");
        }

        @Override
        public String toString() {
            // Show the enemy marker when an empty tile has both markers.
            if (!isOccupied && state.indexOf("threatened") != -1) {
                return "X";
            } else if (!isOccupied && state.indexOf("move") != -1) {
                return "+";
            } else if (!isOccupied) {
                switch (state.get(0)) {
                    case "border" -> {return "*";}
                    case "terrain" -> {return isTraverseable() ? "O" : "#";}
                    default -> {return null;}
                }
            } else {
                switch (state.get(state.size() - 1)) {
                    case "Player" -> {return "V";}
                    case "Page" -> {return "P";}
                    case "Knight" -> {return "N";}
                    case "Bishop" -> {return "B";}
                    case "Rook" -> {return "R";}
                    case "Queen" -> {return "Q";}
                    default -> throw new AssertionError();
                }
            }
        }
    }
    
}
