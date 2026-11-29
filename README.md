# Aydin Qazi's CS Tools Final Project (Java Chess Roguelike Dungeon Crawler)

A single-player terminal game where the Vagabond moves like a chess king and clears a board of enemies.

## The Problem

I wanted to turn chess movement into a single-player game where the player has to decide which pieces to capture and when to risk a body double. I built the project to practice object-oriented programming, collision detection, and managing a turn-based game in Java.

## How It Works

I started with a dungeon made of rooms and corridors, then switched to a chess board so I could get one board working first. The current game uses a fixed 10×10 test board with random starting positions for the Vagabond, two Pages, and two Knights.

`GameController` sets up the board, reads a player move, resolves captures, and then gives the remaining enemies their turns. `Map` stores the tiles and displays the board. `Player` and `Enemy` extend `Entity`, which stores their positions. Each piece supplies its own movement rules.

![System diagram showing the game loop, board, and piece classes](docs/CSToolsSystemDiagram.drawio.png)

- The Vagabond (`V`) moves one square in any direction and captures an enemy by moving onto its square.
- Pages (`P`) move one square horizontally or vertically and capture diagonally. Knights (`N`) move and capture in an L shape.
- The Vagabond starts with three body doubles. When an enemy captures the Vagabond, the enemy sacrifices itself and removes one double. A capture at zero doubles ends the game.
- `X` shows where an enemy can move. Check uses each enemy's capture pattern and warns the player, who can still move into or stay in check.
- Clearing every enemy wins the board. After a win, enter `y` or `yes` to play the test board again with fresh spawns and three body doubles.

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

Enter a move as `row,column` or `row column`, using the row on the left and the column across the top. `+` marks an open move, `O` is open terrain, and `*` is the border. Type `Exit` to quit.

In this run, I entered `4,6` to capture a Page. The starting positions change each run, so use the moves listed on your board.

```text
test: Level -1
    0 1 2 3 4 5 6 7 8 9
0 | * * * * * * * * * *
1 | * N O O O X O O O *
2 | * O O N O O O O O *
3 | * X X P X X X O O *
4 | * O X X X X P X O *
5 | * O O O O + V + O *
6 | * O O O O + + + O *
7 | * O O O O O O O O *
8 | * O O O O O O O O *
9 | * * * * * * * * * *
Body Doubles: 3
Enter a move from the list (row,column), or Exit.
4,5 4,6 4,7 5,5 5,7 6,5 6,6 6,7
4,6
You took a Page.
```

## Roadmap

- [x] Set up the Java project and Maven build.
- [x] Display a numbered board and validate coordinate input.
- [x] Add random spawns and movement rules for Pages and Knights.
- [x] Add captures, body doubles, check warnings, and win and loss conditions.
- [x] Let the player restart after clearing the board.
- [x] Add 11 JUnit tests for input, spawning, and combat.
- [ ] Generate new boards and let the player progress through levels.
- [ ] Add interior obstacles, Bishops, Rooks, Queens, and turn cooldowns.
- [ ] Add player upgrades and improve enemy AI.
- [ ] Add a graphical interface, sprites, and animations.

## Demo

<!-- Add the video walkthrough link here. -->
