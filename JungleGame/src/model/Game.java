package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Game {
    private Board board;
    private Player player0;
    private Player player1;
    private int currentPlayer; // 0 or 1
    private boolean gameOver;
    private int winner; // -1 if no winner yet
    private Stack<GameState> moveHistory; // For undo functionality
    private int undoCount; // Track number of undos used
    private static final int MAX_UNDOS = 3;

    public Game(String player0Name, String player1Name) {
        this.board = new Board();
        // Player constructor in project: Player(int id, String name, List<Piece> initialPieces)
        List<Piece> p0Pieces = createInitialPiecesForPlayer(0);
        List<Piece> p1Pieces = createInitialPiecesForPlayer(1);

        this.player0 = new Player(0, player0Name, p0Pieces);
        this.player1 = new Player(1, player1Name, p1Pieces);
        this.currentPlayer = 0;
        this.gameOver = false;
        this.winner = -1;
        this.moveHistory = new Stack<>();
        this.undoCount = 0;

        // Initialize board with pieces
        board.initializeBoard(player0, player1);
    }


    // Helper to create a default initial setup; playerId 1 will be mirrored vertically
    private List<Piece> createInitialPiecesForPlayer(int playerId) {
        List<Piece> list = new ArrayList<>();

        // Define base layout for player 0 (top). Positions chosen on valid land squares.
        // Order: LION, TIGER, DOG, CAT, RAT, ELEPHANT, LEOPARD, WOLF
        Object[][] base = new Object[][] {
                { Piece.PieceType.LION,      0, 0 },
                { Piece.PieceType.TIGER,     0, 6 },
                { Piece.PieceType.DOG,       1, 1 },
                { Piece.PieceType.CAT,       1, 5 },
                { Piece.PieceType.RAT,       2, 0 },
                { Piece.PieceType.ELEPHANT,  2, 6 },
                { Piece.PieceType.LEOPARD,   2, 2 },
                { Piece.PieceType.WOLF,      2, 4 }
        };

        for (Object[] entry : base) {
            @SuppressWarnings("unchecked")
            Piece.PieceType type = (Piece.PieceType) entry[0];
            int row = (int) entry[1];
            int col = (int) entry[2];

            int useRow = (playerId == 0) ? row : (Board.ROWS - 1 - row);
            int owner = playerId;
            list.add(new Piece(type, owner, new Position(useRow, col)));
        }

        return list;
    }

    // Getters
    public Board getBoard() { return board; }
    public Player getPlayer(int id) { return id == 0 ? player0 : player1; }
    public int getCurrentPlayer() { return currentPlayer; }
    public boolean isGameOver() { return gameOver; }
    public int getWinner() { return winner; }
    public int getUndoCount() { return undoCount; }

    // Attempt to make a move
    public boolean makeMove(Position from, Position to) {
        if (gameOver) {
            System.out.println("Game is over!");
            return false;
        }

        Piece piece = board.getPieceAt(from);

        // Validate piece exists and belongs to current player
        if (piece == null) {
            System.out.println("No piece at " + from);
            return false;
        }

        if (piece.getOwner() != currentPlayer) {
            System.out.println("Not your piece!");
            return false;
        }

        // Validate move
        if (!isValidMove(piece, to)) {
            System.out.println("Invalid move!");
            return false;
        }

        // Save current state for undo
        saveState();

        // Check for capture
        Piece targetPiece = board.getPieceAt(to);
        if (targetPiece != null) {
            // Capture the piece
            Player opponent = getPlayer(1 - currentPlayer);
            opponent.removePiece(targetPiece);
            board.removePiece(to);
        }

        // Make the move
        board.movePiece(from, to);

        // Check for win conditions
        checkWinConditions();

        // Switch player if game not over
        if (!gameOver) {
            currentPlayer = 1 - currentPlayer;
        }

        return true;
    }

    // Validate if a move is legal
    private boolean isValidMove(Piece piece, Position to) {
        if (to == null || !to.isValid()) return false;

        // Basic movement rules
        if (!piece.canMoveTo(to)) {
            // canMoveTo handles many rules except board-level jump checks
            // continue to special checks
        }

        // Special handling for Lion/Tiger jumps
        if (piece.getType() == Piece.PieceType.LION ||
            piece.getType() == Piece.PieceType.TIGER) {
            if (isJumpMove(piece.getPosition(), to)) {
                if (board.hasRatInWaterBetween(piece.getPosition(), to)) {
                    return false; // Cannot jump if rat in water
                }
                // Landing square
                Piece targetPiece = board.getPieceAt(to);
                if (targetPiece != null) {
                    if (targetPiece.getOwner() == piece.getOwner()) {
                        return false; // Cannot capture own piece
                    }
                    boolean inTrap = to.isTrap(targetPiece.getOwner());
                    return piece.canCapture(targetPiece, inTrap);
                }
                return true;
            }
        }

        // Rat special rules
        if (piece.getType() == Piece.PieceType.RAT) {
            Piece targetPiece = board.getPieceAt(to);
            if (targetPiece != null && targetPiece.getType() == Piece.PieceType.RAT) {
                boolean fromWater = piece.getPosition().isWater();
                boolean toWater = to.isWater();
                if (fromWater != toWater) {
                    return false;
                }
            }
            if (piece.getPosition().isWater() && targetPiece != null &&
                targetPiece.getType() == Piece.PieceType.ELEPHANT) {
                return false;
            }
        }

        // Destination occupancy checks
        Piece targetPiece = board.getPieceAt(to);
        if (targetPiece != null) {
            if (targetPiece.getOwner() == piece.getOwner()) {
                return false;
            }
            boolean inTrap = to.isTrap(targetPiece.getOwner());
            return piece.canCapture(targetPiece, inTrap);
        }

        // Fallback to piece.canMoveTo for basic one-step movement (and terrain checks)
        return piece.canMoveTo(to);
    }

    // Check if move is a jump (for Lion/Tiger)
    private boolean isJumpMove(Position from, Position to) {
        if (from == null || to == null) return false;
        if (from.getRow() != to.getRow() && from.getColumn() != to.getColumn()) {
            return false;
        }
        int distance = Math.abs(from.getRow() - to.getRow()) +
                       Math.abs(from.getColumn() - to.getColumn());
        return distance > 1;
    }

    // Check win conditions
    private void checkWinConditions() {
        Player current = getPlayer(currentPlayer);
        Player opponent = getPlayer(1 - currentPlayer);

        // Win condition 1: All opponent pieces captured
        if (opponent.getPieces().isEmpty()) {
            gameOver = true;
            winner = currentPlayer;
            return;
        }

        // Win condition 2: Piece reaches opponent's den
        for (Piece piece : current.getPieces()) {
            Position pos = piece.getPosition();
            if (pos.isDen(1 - currentPlayer)) {
                gameOver = true;
                winner = currentPlayer;
                return;
            }
        }
    }

    // Save current game state for undo
    private void saveState() {
        GameState state = new GameState(board, player0, player1, currentPlayer);
        moveHistory.push(state);
    }

    // Undo last move
    public boolean undo() {
        if (undoCount >= MAX_UNDOS) {
            System.out.println("Maximum undos (" + MAX_UNDOS + ") reached!");
            return false;
        }

        if (moveHistory.isEmpty()) {
            System.out.println("No moves to undo!");
            return false;
        }

        // Restore previous state
        GameState previousState = moveHistory.pop();
        restoreState(previousState);

        undoCount++;
        return true;
    }

    // Restore game state from GameState snapshot
    private void restoreState(GameState state) {
        if (state == null) return;

        // Rebuild player piece lists from snapshot
        List<Piece> p0Pieces = new ArrayList<>();
        List<Piece> p1Pieces = new ArrayList<>();

        for (Piece p : state.getPiecePositions().values()) {
            if (p.getOwner() == 0) p0Pieces.add(new Piece(p.getType(), p.getOwner(), p.getPosition()));
            else p1Pieces.add(new Piece(p.getType(), p.getOwner(), p.getPosition()));
        }

        this.player0 = new Player(0, state.getPlayer0Name(), p0Pieces);
        this.player1 = new Player(1, state.getPlayer1Name(), p1Pieces);

        // Rebuild board
        this.board = new Board();
        board.initializeBoard(player0, player1);

        // Restore current player and reset runtime end-state flags
        this.currentPlayer = state.getCurrentPlayer();
        this.gameOver = false;
        this.winner = -1;
    }

    // Get list of valid moves for a piece
    public List<Position> getValidMoves(Position piecePos) {
        List<Position> validMoves = new ArrayList<>();
        Piece piece = board.getPieceAt(piecePos);

        if (piece == null || piece.getOwner() != currentPlayer) {
            return validMoves;
        }

        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLUMNS; col++) {
                Position target = new Position(row, col);
                if (isValidMove(piece, target)) {
                    validMoves.add(target);
                }
            }
        }

        return validMoves;
    }
}