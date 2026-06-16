import java.util.ArrayList;
import java.util.HashSet;

class Board {
    public static final int W = 1;
    public static final int B = -1;
    public static final int EMPTY = 0;
    public static final int DIMENSION = 8;

    // single step directions on the board
    private static final int[][] dirs = {
            { -1, 0 }, // up
            { 1, 0 }, // down
            { 0, -1 }, // left
            { 0, 1 }, // right
            { -1, -1 }, // up-left
            { -1, 1 }, // up-right
            { 1, -1 }, // down-left
            { 1, 1 } // down-right
    };

    // wight per position on the board
    private static final int[][] score_pos = {
            { 120, -20, 20, 5, 5, 20, -20, 120 },
            { -20, -40, -5, -5, -5, -5, -40, -20 },
            { 20, -5, 15, 3, 3, 15, -5, 20 },
            { 5, -5, 3, 3, 3, 3, -5, 5 },
            { 5, -5, 3, 3, 3, 3, -5, 5 },
            { 20, -5, 15, 3, 3, 15, -5, 20 },
            { -20, -40, -5, -5, -5, -5, -40, -20 },
            { 120, -20, 20, 5, 5, 20, -20, 120 }
    };

    private int[][] gameBoard;

    private int lastPlayer;

    private Move lastMove;

    public Board() {
        this.gameBoard = new int[DIMENSION][DIMENSION];

        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                this.gameBoard[i][j] = EMPTY;
            }
        }

        this.gameBoard[3][3] = W;
        this.gameBoard[4][4] = W;
        this.gameBoard[3][4] = B;
        this.gameBoard[4][3] = B;

        this.lastPlayer = W;
        this.lastMove = null;
    }

    // copy constructor
    public Board(Board board) {
        this.gameBoard = new int[DIMENSION][DIMENSION];

        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                this.gameBoard[i][j] = board.gameBoard[i][j];
            }
        }

        this.lastMove = board.lastMove;
        this.lastPlayer = board.lastPlayer;
    }

    public void print() {
        System.out.print("   ");
        for (int j = 0; j < DIMENSION; j++)
            System.out.print(j + " ");
        System.out.println();

        for (int i = 0; i < DIMENSION; i++) {
            System.out.print(i + "  ");
            for (int j = 0; j < DIMENSION; j++) {
                if (this.gameBoard[i][j] == W)
                    System.out.print("W ");
                else if (this.gameBoard[i][j] == B)
                    System.out.print("B ");
                else
                    System.out.print("- ");
            }
            System.out.println();
        }
    }

    ArrayList<Board> getChildren(int letter) {
        ArrayList<Board> children = new ArrayList<>();

        HashSet<Move> moves = getMoves(letter);

        for (Move m : moves) {
            Board child = new Board(this);
            child.makeMove(m);
            children.add(child);
        }

        return children;
    }

    public int evaluate() {
        // f1 = Black's Sum Position Scores - White's Sum Position Score
        int f1 = 0;

        // f3 = Black Disks - White Disks
        int f3 = 0;

        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                f1 += score_pos[i][j] * this.gameBoard[i][j];
                f3 += this.gameBoard[i][j];
            }
        }

        int f2 = getMoves(W).size() - getMoves(B).size();

        if (this.isTerminal()) {
            return Integer.signum(f3) * 100000;
        }

        return 3 * f1 + 2 * f2 + f3;
    }

    public boolean isTerminal() {
        boolean terminal = true;
        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                if (this.gameBoard[i][j] == EMPTY) {
                    terminal = false;
                    break;
                }
            }
            if (!terminal)
                break;
        }

        if (this.getMoves(W).isEmpty() && this.getMoves(B).isEmpty()) {
            return true;
        }

        return terminal;
    }

    public HashSet<Move> getMoves(int letter) {
        HashSet<Move> moves = new HashSet<>();
        for (int row = 0; row < DIMENSION; row++)
            for (int col = 0; col < DIMENSION; col++)
                if (this.gameBoard[row][col] == letter) {

                    for (Move m : getMovesLinkedWith(row, col, letter)) {
                        boolean unique = true;
                        for (Move valid_move : moves) {
                            if (valid_move.getRow() == m.getRow() && valid_move.getCol() == m.getCol()) {
                                unique = false;
                                break;
                            }
                        }
                        if (unique) {
                            moves.add(m);
                        }
                    }

                }
        return moves;
    }

    public Move getLastMove() {
        return this.lastMove;
    }

    public int getLastPlayer() {
        return this.lastPlayer;
    }

    public int[][] getGameBoard() {
        return this.gameBoard;
    }

    void setGameBoard(int[][] gameBoard) {
        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                this.gameBoard[i][j] = gameBoard[i][j];
            }
        }
    }

    void setLastMove(Move lastMove) {
        this.lastMove.setRow(lastMove.getRow());
        this.lastMove.setCol(lastMove.getCol());
        this.lastMove.setValue(lastMove.getValue());
    }

    void setLastPlayer(int lastPlayer) {
        this.lastPlayer = lastPlayer;
    }

    private HashSet<Move> getMovesLinkedWith(int row, int col, int letter) {
        HashSet<Move> moves = new HashSet<>();

        for (int[] d : dirs) {
            int r = row + d[0];
            int c = col + d[1];

            // Check for opponent's disk next to current position
            if (!inBounds(r, c) || this.gameBoard[r][c] != -letter) {
                continue;
            }
            // Keep same direction
            while (inBounds(r, c) && this.gameBoard[r][c] == -letter) {
                r += d[0];
                c += d[1];
            }

            // If we reach an empty cell after opponent's disks, it's a valid move
            if (inBounds(r, c) && this.gameBoard[r][c] == EMPTY) {
                moves.add(new Move(r, c, letter));
            }
        }

        return moves;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < DIMENSION && col >= 0 && col < DIMENSION;
    }

    public boolean makeMove(Move move) {
        int row = move.getRow();
        int col = move.getCol();
        int letter = move.getValue();

        if (this.gameBoard[row][col] != EMPTY) {
            return false;
        }

        // place new disk
        this.gameBoard[row][col] = letter;

        // flip opponent disks
        for (int[] d : dirs) {
            int r = row + d[0];
            int c = col + d[1];

            if (!inBounds(r, c) || this.gameBoard[r][c] != -letter) {
                continue;
            }

            ArrayList<int[]> flips = new ArrayList<>();

            while (inBounds(r, c) && this.gameBoard[r][c] == -letter) {
                flips.add(new int[] { r, c });
                r += d[0];
                c += d[1];
            }

            // If we reach one of our disks, flip all in between
            if (inBounds(r, c) && this.gameBoard[r][c] == letter) {
                for (int[] pos : flips) {
                    this.gameBoard[pos[0]][pos[1]] = letter;
                }
            }
        }

        this.lastMove = move;
        this.lastPlayer = letter;

        return true;
    }

}