// File: src/model/GameState.java
package model;

import java.util.HashMap;
import java.util.Map;

public class GameState {
    private final Map<Position, Piece> piecePositions;
    private final int currentPlayer;
    private final String player0Name;
    private final String player1Name;

    // Constructor - takes snapshot of current state
    public GameState(Board board, Player player0, Player player1, int currentPlayer) {
        this.currentPlayer = currentPlayer;
        this.player0Name = player0 != null ? player0.getName() : "";
        this.player1Name = player1 != null ? player1.getName() : "";
        this.piecePositions = new HashMap<>();

        // Deep copy of piece positions
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLUMNS; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.getPieceAt(pos);
                if (piece != null) {
                    // Create copy of piece with same position
                    Piece pieceCopy = new Piece(piece.getType(), piece.getOwner(), new Position(row, col));
                    this.piecePositions.put(pos, pieceCopy);
                }
            }
        }
    }

    // Getters
    public int getCurrentPlayer() { return currentPlayer; }
    public Map<Position, Piece> getPiecePositions() { return new HashMap<>(piecePositions); }
    public String getPlayer0Name() { return player0Name; }
    public String getPlayer1Name() { return player1Name; }
}