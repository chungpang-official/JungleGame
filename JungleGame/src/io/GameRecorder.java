// File: src/io/GameRecorder.java
package io;

import model.*;
import view.ConsoleView;
import java.io.*;

public class GameRecorder {
    private PrintWriter writer;
    private String filename;
    private Game game;

    public GameRecorder(String filename, Game game) throws IOException {
        this.filename = filename;
        this.game = game;
        this.writer = new PrintWriter(new FileWriter(filename));

        // Write header
        writer.println("JUNGLE_GAME_RECORD");
        writer.println("Player0=" + game.getPlayer(0).getName());
        writer.println("Player1=" + game.getPlayer(1).getName());
        writer.println("MOVES:");
        writer.flush();
    }

    // Record a move
    public void recordMove(Position from, Position to) {
        if (writer != null && from != null && to != null) {
            writer.println(from.getRow() + "," + from.getColumn() + "," +
                           to.getRow() + "," + to.getColumn());
            writer.flush();
        }
    }

    // Close recorder
    public void close() {
        if (writer != null) {
            writer.flush();
            writer.close();
            writer = null;
        }
    }

    // Replay game from file
    public static void replayGame(String filename, ConsoleView view) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine();
            if (!"JUNGLE_GAME_RECORD".equals(line)) {
                throw new IOException("Invalid record file format");
            }

            String player0 = reader.readLine().split("=", 2)[1];
            String player1 = reader.readLine().split("=", 2)[1];

            // Skip "MOVES:" line
            reader.readLine();

            Game game = new Game(player0, player1);

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length != 4) continue;

                int fromRow = Integer.parseInt(parts[0]);
                int fromCol = Integer.parseInt(parts[1]);
                int toRow = Integer.parseInt(parts[2]);
                int toCol = Integer.parseInt(parts[3]);

                Position from = new Position(fromRow, fromCol);
                Position to = new Position(toRow, toCol);

                game.makeMove(from, to);

                view.displayBoard(game.getBoard());
                view.displayStatus(game);

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                if (game.isGameOver()) break;
            }

            view.displayWinner(game);
        }
    }
}