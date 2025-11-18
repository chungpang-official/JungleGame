// File: src/io/GameSaver.java
package io;

import model.*;
import java.io.*;
import java.lang.reflect.Field;

public class GameSaver {

    // Save game to file
    public static void saveGame(Game game, String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {

            GameData data = new GameData(game);
            oos.writeObject(data);
        }
    }

    // Load game from file
    public static Game loadGame(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {

            GameData data = (GameData) ois.readObject();
            return data.reconstructGame();
        }
    }

    // Inner class for serializable game data
    private static class GameData implements Serializable {
        private static final long serialVersionUID = 1L;

        private String player0Name;
        private String player1Name;
        private int currentPlayer;
        private int undoCount;
        private PieceData[] pieces;

        public GameData(Game game) {
            this.player0Name = game.getPlayer(0).getName();
            this.player1Name = game.getPlayer(1).getName();
            this.currentPlayer = game.getCurrentPlayer();
            this.undoCount = game.getUndoCount();

            Board board = game.getBoard();
            int pieceCount = 0;
            for (int row = 0; row < Board.ROWS; row++) {
                for (int col = 0; col < Board.COLUMNS; col++) {
                    if (board.getPieceAt(new Position(row, col)) != null) {
                        pieceCount++;
                    }
                }
            }

            pieces = new PieceData[pieceCount];
            int index = 0;
            for (int row = 0; row < Board.ROWS; row++) {
                for (int col = 0; col < Board.COLUMNS; col++) {
                    Piece piece = board.getPieceAt(new Position(row, col));
                    if (piece != null) {
                        pieces[index++] = new PieceData(piece);
                    }
                }
            }
        }

        public Game reconstructGame() {
            try {
                Game game = new Game(player0Name, player1Name);
                Board board = game.getBoard();
                Player p0 = game.getPlayer(0);
                Player p1 = game.getPlayer(1);

                // Clear initial placement
                for (int row = 0; row < Board.ROWS; row++) {
                    for (int col = 0; col < Board.COLUMNS; col++) {
                        Position pos = new Position(row, col);
                        Piece existing = board.getPieceAt(pos);
                        if (existing != null) {
                            board.removePiece(pos);
                            if (existing.getOwner() == 0) p0.removePiece(existing);
                            else p1.removePiece(existing);
                        }
                    }
                }

                // Place saved pieces
                for (PieceData pd : pieces) {
                    Piece piece = new Piece(pd.type, pd.owner, new Position(pd.row, pd.col));
                    if (pd.owner == 0) p0.addPiece(piece);
                    else p1.addPiece(piece);
                    board.placePiece(piece);
                }

                // Restore currentPlayer and undoCount via reflection
                try {
                    Field cpField = Game.class.getDeclaredField("currentPlayer");
                    cpField.setAccessible(true);
                    cpField.setInt(game, this.currentPlayer);
                } catch (Exception ignored) {}

                try {
                    Field uField = Game.class.getDeclaredField("undoCount");
                    uField.setAccessible(true);
                    uField.setInt(game, this.undoCount);
                } catch (Exception ignored) {}

                return game;
            } catch (Exception ex) {
                // On failure, return basic game
                return new Game(player0Name, player1Name);
            }
        }
    }

    // Inner class for piece data
    private static class PieceData implements Serializable {
        private static final long serialVersionUID = 1L;

        private Piece.PieceType type;
        private int owner;
        private int row;
        private int col;

        public PieceData(Piece piece) {
            this.type = piece.getType();
            this.owner = piece.getOwner();
            this.row = piece.getPosition().getRow();
            this.col = piece.getPosition().getColumn();
        }
    }
}