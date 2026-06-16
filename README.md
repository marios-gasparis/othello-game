# Othello / Reversi Game in Java

A classic implementation of the Othello (Reversi) board game in Java, featuring a Graphical User Interface (GUI) built with Swing and an AI opponent powered by the MiniMax algorithm.

## Features

- **Graphical User Interface**: An intuitive visual board to play the game, implemented using Java Swing.
- **AI Opponent**: Play against the computer, which uses the MiniMax algorithm to determine the best possible moves.
- **Adjustable Difficulty**: Configure the AI's search depth (between 1 and 10) to increase or decrease the difficulty.
- **Player Choice**: Choose to play first (as White) or second (as Black).

## How to Run

1. **Compile the Code**: 
   Navigate to the `src` directory and compile the Java files:
   ```bash
   javac *.java
   ```

2. **Run the Game**:
   Start the application by running the `Main` class:
   ```bash
   java Main
   ```

## Gameplay

1. Upon running the game, the console will prompt you to choose whether you want to play first or second.
2. You will be asked to enter the maximum search depth for the AI (from 1 to 10). Higher depths make the AI smarter but slower.
3. After the initial setup in the console, the Swing GUI will launch.
4. Click on the board to make your moves. The AI will respond automatically.
5. The game ends when neither player has any valid moves left. The console will announce the winner based on the final piece count.

## Project Structure

- `Main.java`: The entry point of the application. Handles console setup and the main game loop.
- `OthelloGUI.java` & `BoardPanel.java`: Handle the Swing-based graphical user interface and user interactions.
- `Board.java`: Manages the game state, board logic, and move validation.
- `Player.java`: Implements the AI opponent using the MiniMax algorithm.
- `Move.java`: Represents a move on the board (row, column, and value).
