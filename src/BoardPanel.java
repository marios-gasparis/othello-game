import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import javax.swing.*;

public class BoardPanel extends JPanel {

    private static final int DIMENSION = Board.DIMENSION;
    private static final int TILE_SIZE = OthelloGUI.WINDOW_SIZE / DIMENSION;
    private static final Color BOARD_GREEN = new Color(0, 128, 0);
    private static final Color HIGHLIGHT_COLOR = new Color(255, 255, 0, 128);

    private int currentPlayer;
    private HashSet<Point> validMoves;
    private Board board;
    private int human;

    private Move selectedMove;
    private Point aiLastMove;

    private final Object moveLock = new Object();
    private volatile boolean moveMade = false;

    public BoardPanel(Board board, int human) {
        setPreferredSize(new Dimension(DIMENSION * TILE_SIZE, DIMENSION * TILE_SIZE));
        this.board = board;
        this.human = human;

        this.currentPlayer = -this.board.getLastPlayer();
        this.validMoves = new HashSet<Point>();

    }

    public Move humanTurn() {
        // refresh current player and valid moves
        this.currentPlayer = -this.board.getLastPlayer();
        updateValidMoves();

        // prepare to wait for human action
        moveMade = false;

        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Point clickedPoint = new Point(e.getX() / TILE_SIZE, e.getY() / TILE_SIZE);
                if (validMoves.contains(clickedPoint)) {
                    play(clickedPoint);
                    validMoves.clear();
                    repaint();
                    // remove this listener
                    removeMouseListener(this);
                    // notify waiting thread that a move was made
                    synchronized (moveLock) {
                        moveMade = true;
                        moveLock.notifyAll();
                    }
                }
            }
        };

        this.addMouseListener(listener);

        // Block until the human has made a move (not on the EDT)
        synchronized (moveLock) {
            while (!moveMade) {
                try {
                    moveLock.wait();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        return this.selectedMove;
    }

    public void aiTurn(Move aiLastMove) {
        this.aiLastMove = new Point(aiLastMove.getCol(), aiLastMove.getRow());
        validMoves.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(BOARD_GREEN);
        g.fillRect(0, 0, DIMENSION * TILE_SIZE, DIMENSION * TILE_SIZE);

        // Draw grid lines
        g.setColor(Color.BLACK);
        for (int i = 0; i <= DIMENSION; i++) {
            g.drawLine(0, i * TILE_SIZE, DIMENSION * TILE_SIZE, i * TILE_SIZE); // horizontal
            g.drawLine(i * TILE_SIZE, 0, i * TILE_SIZE, DIMENSION * TILE_SIZE); // vertical
        }

        // Highlight AI's last move
        if (aiLastMove != null) {
            g.setColor(HIGHLIGHT_COLOR);
            g.fillRect(aiLastMove.x * TILE_SIZE, aiLastMove.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }

        // Draw disks
        for (int row = 0; row < DIMENSION; row++) {
            for (int col = 0; col < DIMENSION; col++) {
                if (this.board.getGameBoard()[row][col] == -1) {
                    g.setColor(Color.BLACK);
                    g.fillOval(col * TILE_SIZE + 5, row * TILE_SIZE + 5, TILE_SIZE - 10, TILE_SIZE - 10);
                } else if (this.board.getGameBoard()[row][col] == 1) {
                    g.setColor(Color.WHITE);
                    g.fillOval(col * TILE_SIZE + 5, row * TILE_SIZE + 5, TILE_SIZE - 10, TILE_SIZE - 10);
                }
            }
        }

        // Draw valid tiles
        for (Point p : this.validMoves) {
            g.setColor(new Color(255, 255, 0, 128));
            g.fillOval(p.x * TILE_SIZE + (int) (0.15 * TILE_SIZE), p.y * TILE_SIZE + (int) (0.15 * TILE_SIZE),
                    (int) (0.7 * TILE_SIZE), (int) (0.7 * TILE_SIZE));
        }

    }

    private void play(Point p) {
        this.selectedMove = new Move(p.y, p.x, this.currentPlayer);
    }

    private void updateValidMoves() {
        this.validMoves.clear();
        for (Move m : board.getMoves(this.currentPlayer)) {
            validMoves.add(new Point(m.getCol(), m.getRow()));
        }
    }
}
