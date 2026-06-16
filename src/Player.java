import java.util.HashSet;

class Player {
    private int maxDepth;
    private int playerLetter;

    public Player() {
    }

    public Player(int maxDepth, int playerLetter) {
        this.maxDepth = maxDepth;
        this.playerLetter = playerLetter;
    }

    public Move MiniMax(Board board) {

        int last = board.getLastPlayer();
        int current = -last;

        if (current == Board.W) {
            return max(board, 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
        } else {
            return min(board, 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }
    }

    // ============================
    // MAX
    // ============================

    public Move max(Board board, int depth, int alpha, int beta) {

        if (depth == maxDepth || board.isTerminal()) {
            return new Move(-1, -1, board.evaluate());
        }

        HashSet<Move> moves = board.getMoves(Board.W);

        if (moves.isEmpty()) {
            return min(board, depth + 1, alpha, beta);
        }

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (Move m : moves) {

            Board child = new Board(board);
            child.makeMove(m);

            Move reply = min(child, depth + 1, alpha, beta);
            int score = reply.getValue();

            if (score > bestScore) {
                bestScore = score;
                bestMove = new Move(m.getRow(), m.getCol(), score);
            }

            alpha = Math.max(alpha, bestScore);

            if (beta <= alpha) {
                break;
            }
        }

        if (bestMove == null) {
            System.out.println("MAX bestMove null" + bestScore + " depth: " + depth);
            return new Move(-1, -1, board.evaluate());
        }

        return bestMove;
    }

    // ============================
    // MIN
    // ============================

    public Move min(Board board, int depth, int alpha, int beta) {

        if (depth == maxDepth || board.isTerminal()) {
            return new Move(-1, -1, board.evaluate());
        }

        HashSet<Move> moves = board.getMoves(Board.B);

        if (moves.isEmpty()) {
            return max(board, depth + 1, alpha, beta);
        }

        Move bestMove = null;
        int bestScore = Integer.MAX_VALUE;

        for (Move m : moves) {

            Board child = new Board(board);
            child.makeMove(m);

            Move reply = max(child, depth + 1, alpha, beta);
            int score = reply.getValue();

            if (score < bestScore) {
                bestScore = score;
                bestMove = new Move(m.getRow(), m.getCol(), score);
            }

            beta = Math.min(beta, bestScore);

            if (beta <= alpha) {
                break;
            }
        }

        if (bestMove == null) {
            System.out.println("MIN bestMove null" + bestScore + " depth: " + depth);
            return new Move(-1, -1, board.evaluate());
        }

        return bestMove;
    }
}
