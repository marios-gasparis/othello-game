import javax.swing.*;

public class OthelloGUI extends JFrame {
    public static final int WINDOW_SIZE = 640;

    private BoardPanel boardPanel;
    private Board board;
    private int human;

    public OthelloGUI(Board board, int human) {
        this.human = human;
        this.board = board;

        this.boardPanel = new BoardPanel(board, human);

        setTitle("Othello Game");
        setSize(WINDOW_SIZE, WINDOW_SIZE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(boardPanel);
        setVisible(true);
        pack();
    }

    public Move humanTurn() {
        return boardPanel.humanTurn();
    }

    public void aiTurn(Move aiMove) {
        boardPanel.aiTurn(aiMove);
    }
}
