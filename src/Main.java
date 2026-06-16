import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Board board = new Board();

        System.out.println("Reversi Game");
        System.out.println("----------------------");
        System.out.println("1) I play first (WHITE = 1)");
        System.out.println("2) I play second (BLACK = -1)");
        System.out.print("Select: ");

        int choice;
        do {
            choice = sc.nextInt();
            if (choice != 1 && choice != 2)
                System.out.print("Invalid choice, try again: ");
        } while (choice != 1 && choice != 2);

        System.out.print("MaxDepth: ");
        int maxDepth;
        do {
            maxDepth = sc.nextInt();
            if (maxDepth < 1 || maxDepth > 10)
                System.out.print("Invalid depth, try again (1-10): ");
        } while (maxDepth < 1 || maxDepth > 10);

        int human, ai;
        int current;

        if (choice == 1) {
            human = Board.B;
            ai = Board.W;
            current = human;
        } else {
            human = Board.W;
            ai = Board.B;
            current = ai;
        }

        Player computer = new Player(maxDepth, ai);

        System.out.println("\nGame starts!");
        System.out.println();

        OthelloGUI gui = new OthelloGUI(board, human);

        while (!board.isTerminal()) {

            HashSet<Move> moves = board.getMoves(current);

            if (moves.isEmpty()) {
                System.out.println((current == human ? "Human" : "AI") + " has no moves → skipped!");
                current = board.getLastPlayer();
                continue;
            }

            if (current == human) {
                Move humanMove = gui.humanTurn();
                board.makeMove(humanMove);

            } else {

                System.out.println("AI thinking...");
                Move best = computer.MiniMax(board);
                best.setValue(ai);
                System.out.println("AI plays: " + best.getRow() + ", " + best.getCol());

                board.makeMove(best);

                gui.aiTurn(best);
            }

            current = -board.getLastPlayer();
        }

        System.out.println("Game Over!");
        int score = board.evaluate();

        if (score > 0)
            System.out.println("WHITE wins!");
        else if (score < 0)
            System.out.println("BLACK wins!");
        else
            System.out.println("Draw!");
    }
}
