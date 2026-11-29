# Aydin Qazi's CS Tools Final Project (Java Chess Roguelike Dungeon Crawler)

A single-player terminal game where the Vagabond moves like a chess king and clears five boards of enemies.

## The Problem

I wanted to turn chess movement into a single-player game where the player has to decide which pieces to capture and when to risk a body double. I built the project to practice object-oriented programming, collision detection, and managing a turn-based game in Java.

## How It Works

I started with a dungeon made of rooms and corridors, then switched to a chess board so I could get one board working first. The game now generates five boards with 9–11 rows and columns each, including the border. Level 1 starts with an open interior, and each later level adds two more walls.

`MapGenerator` creates the board and keeps the open tiles connected. `GameController` spawns the pieces, reads player moves, resolves captures, and runs enemy turns. `Map` stores the tiles and displays the board. `Player` and `Enemy` extend `Entity`, which stores their positions. Each piece supplies its own movement rules.

![System diagram showing the game loop, board, and piece classes](docs/CSToolsSystemDiagram.drawio.png)

- The Vagabond (`V`) moves one square in any direction and captures an enemy by moving onto its square.
- Pages (`P`) move one square horizontally or vertically and capture diagonally. Knights (`N`) move and capture in an L shape.
- Rooks (`R`) move along rows and columns. Bishops (`B`) move diagonally, and Queens (`Q`) can do both. Walls and occupied tiles stop their movement.
- Every enemy can act on its first turn. Pages and Knights act every turn, Rooks and Bishops every two turns, and Queens every three turns. An enemy can still give check while on cooldown.
- The Vagabond starts with three body doubles. When an enemy captures the Vagabond, the enemy sacrifices itself and removes one double. A capture at zero doubles ends the game.
- `X` shows where an enemy can move. Check uses each enemy's capture pattern and warns the player, who can still move into or stay in check.
- Clearing every enemy clears the level. Press Enter to advance and recover one body double, up to three. Clearing level 5 wins the game.

### Enemy Spawning

The enemy spawn budget is `free spawn tiles / (7 - level)`, rounded down. It counts open, unoccupied tiles in the enemy spawn area after the Vagabond is placed. Pages cost one token, Knights cost two, Rooks and Bishops cost three, and Queens cost five.

Each roll uses the weights of the pieces that can still be afforded.

| Levels | Page | Knight | Rook | Bishop | Queen |
| --- | --- | --- | --- | --- | --- |
| 1–2 | 2 | 1 | 0 | 0 | 0 |
| 3–4 | 3 | 2 | 2 | 2 | 0 |
| 5 | 4 | 2 | 2 | 2 | 1 |

## Tech Stack

| Category | What I used |
| --- | --- |
| Language | Java 25 |
| Libraries | Java standard library (`ArrayList`, `Arrays`, `Random`, and `IO`) for game logic and terminal input and output. JUnit Jupiter 6.0.1 for tests. |
| Tools | Apache Maven for builds and tests, Git and GitHub for version control, and Visual Studio Code for development. |
| Data storage | A two-dimensional array of `Map.Cell` objects for the board, an `ArrayList` for enemies, and Java objects for the player and enemy state. Game state lives in memory for the current run. |

## Setup and Run

1. Install Git, JDK 25, and Apache Maven. Add their commands to your `PATH` and set `JAVA_HOME` to your JDK 25 folder. Open a new terminal and check that both `java -version` and `mvn -version` report Java 25. [Git installation](https://git-scm.com/install/) · [JDK 25 downloads](https://adoptium.net/temurin/releases/?version=25) · [Maven installation](https://maven.apache.org/install.html)

2. Clone the repository and open its folder in your terminal.

   ```sh
   git clone https://github.com/Aydin42Q/CS-Tools-Final-Project.git
   cd CS-Tools-Final-Project
   ```

3. Compile and start the game. Maven may need an internet connection to download dependencies on the first build. The game runs locally after that.

   ```sh
   mvn compile
   java -cp target/classes main
   ```

4. Run the JUnit tests from the same folder.

   ```sh
   mvn test
   ```

### Example Run

Enter a move as `row,column` or `row column`, using the row on the left and the column across the top. `+` marks an open move, `O` is open terrain, `#` is a wall, and `*` is the border. Type `Exit` to quit.

In this run, I entered `5,4` to capture a Page. The starting positions change each run, so use the moves listed on your board.

```text
Dungeon: Level 1
     0 1 2 3 4 5 6 7 8
 0 | * * * * * * * * *
 1 | * O O O X O O O *
 2 | * X O X P X O O *
 3 | * P X O X O O O *
 4 | * X O X X O O O *
 5 | * N + X P X O O *
 6 | * O + V X O O O *
 7 | * O X + + O O O *
 8 | * O O O O O O O *
 9 | * O O O O O O O *
10 | * * * * * * * * *
Body Doubles: 3
You are in check!
Enter a move from the list (row,column), or Exit.
5,2 5,3 5,4 6,2 6,4 7,2 7,3 7,4
5,4
You took a Page.
```

## Roadmap

- [x] Initialize the repository and plan the project.
- [x] Add initial map grid rendering.
- [x] Add player movement and the game loop.
- [x] Add enemy spawning.
- [x] Add enemy movement.
- [x] Add combat and check.
- [x] Add win and loss conditions and format the board.
- [x] Finish MVP polish with bug fixes, board restart, and JUnit tests.
- [x] Generate boards with interior walls and add five-level progression.
- [x] Add Bishops, Rooks, Queens, and turn cooldowns.
- [ ] Add player upgrades and improve enemy AI.
- [ ] Add a graphical interface, sprites, and animations.

## Demo

https://youtu.be/lC0YLV7P4dY
