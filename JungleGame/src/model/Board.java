// File: src/model/Board.java
package model;

import java.util.List;

public class Board {
    public static final int ROWS = 9;
    public static final int COLUMNS = 7;

    private final Piece[][] grid;
    private Player player0;
    private Player player1;

    public Board() {
        grid = new Piece[ROWS][COLUMNS];
    }

    public Piece getPieceAt(Position pos) {
        if (pos == null || !pos.isValid()) return null;
        return grid[pos.getRow()][pos.getColumn()];
    }

    public void placePiece(Piece piece) {
        if (piece == null) return;
        Position pos = piece.getPosition();
        if (pos != null && pos.isValid()) {
            grid[pos.getRow()][pos.getColumn()] = piece;
        }
    }

    public void removePiece(Position pos) {
        if (pos == null || !pos.isValid()) return;
        grid[pos.getRow()][pos.getColumn()] = null;
    }

    // Check if there's a rat in water between two positions (used by Lion/Tiger jump rules)
    public boolean hasRatInWaterBetween(Position from, Position to) {
        if (from == null || to == null) return false;

        // Horizontal
        if (from.getRow() == to.getRow()) {
            int minCol = Math.min(from.getColumn(), to.getColumn());
            int maxCol = Math.max(from.getColumn(), to.getColumn());
            for (int col = minCol + 1; col < maxCol; col++) {
                Position p = new Position(from.getRow(), col);
                if (p.isWater()) {
                    Piece piece = getPieceAt(p);
                    if (piece != null && piece.getType() == Piece.PieceType.RAT) {
                        return true;
                    }
                }
            }
        }

        // Vertical
        if (from.getColumn() == to.getColumn()) {
            int minRow = Math.min(from.getRow(), to.getRow());
            int maxRow = Math.max(from.getRow(), to.getRow());
            for (int row = minRow + 1; row < maxRow; row++) {
                Position p = new Position(row, from.getColumn());
                if (p.isWater()) {
                    Piece piece = getPieceAt(p);
                    if (piece != null && piece.getType() == Piece.PieceType.RAT) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    // Move piece from one position to another. Handles capture and updates player lists if initialized.
    public boolean movePiece(Position from, Position to) {
        if (from == null || to == null || !to.isValid()) return false;
        Piece mover = getPieceAt(from);
        if (mover == null) return false;

        Piece target = getPieceAt(to);
        // Capture handling
        if (target != null) {
            // remove target from board grid
            removePiece(to);
            // remove from owner's player list if available
            if (player0 != null && target.getOwner() == player0.getId()) player0.removePiece(target);
            if (player1 != null && target.getOwner() == player1.getId()) player1.removePiece(target);
        }

        // move on grid and update piece position
        removePiece(from);
        mover.moveTo(to);
        placePiece(mover);
        return true;
    }

    // Initialize board and place pieces for both players
    public void initializeBoard(Player p0, Player p1) {
        this.player0 = p0;
        this.player1 = p1;

        if (p0 != null) {
            List<Piece> p0Pieces = p0.getPieces();
            for (Piece piece : p0Pieces) {
                placePiece(piece);
            }
        }
        if (p1 != null) {
            List<Piece> p1Pieces = p1.getPieces();
            for (Piece piece : p1Pieces) {
                placePiece(piece);
            }
        }
    }

    // Simple text representation for debugging
    public String toStringRepresentation() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Piece piece = grid[row][col];
                if (piece == null) sb.append("[ ]");
                else sb.append("[").append(piece.getType().getChineseName()).append("]");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}