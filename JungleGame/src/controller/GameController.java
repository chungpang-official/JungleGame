// File: src/controller/GameController.java
package controller;

import model.*;
import view.ConsoleView;
import io.GameSaver;
import io.GameRecorder;

import java.util.Scanner;

public class GameController {
    private Game game;
    private ConsoleView view;
    private Scanner scanner;
    private GameRecorder recorder;
    private boolean recording;

    public GameController() {
        this.view = new ConsoleView();
        this.scanner = new Scanner(System.in);
        this.recording = false;
    }

    // Start new game
    public void startNewGame() {
        view.displayWelcome();

        // Get player names
        System.out.print("Enter Player 0 name (or press Enter for random): ");
        String player0Name = scanner.nextLine().trim();
        if (player0Name.isEmpty()) {
            player0Name = generateRandomName();
        }

        System.out.print("Enter Player 1 name (or press Enter for random): ");
        String player1Name = scanner.nextLine().trim();
        if (player1Name.isEmpty()) {
            player1Name = generateRandomName();
        }

        game = new Game(player0Name, player1Name);
        view.displayInfo("Game started! " + player0Name + " vs " + player1Name);

        gameLoop();
    }

    // Main game loop
    private void gameLoop() {
        while (!game.isGameOver()) {
            view.displayBoard(game.getBoard());
            view.displayStatus(game);

            System.out.print("Enter command (or 'help' for commands): ");
            String input = scanner.nextLine().trim();

            processCommand(input);
        }

        view.displayWinner(game);
    }

    // Process user command
    private void processCommand(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length == 0) return;

        String command = parts[0].toLowerCase();

        switch (command) {
            case "move":
                if (parts.length == 5) handleMove(parts);
                else view.displayError("Usage: move <fromRow> <fromCol> <toRow> <toCol>");
                break;
            case "undo":
                handleUndo();
                break;
            case "save":
                if (parts.length == 2) handleSave(parts[1]);
                else view.displayError("Usage: save <filename>");
                break;
            case "load":
                if (parts.length == 2) handleLoad(parts[1]);
                else view.displayError("Usage: load <filename>");
                break;
            case "record":
                if (parts.length == 2) handleStartRecording(parts[1]);
                else view.displayError("Usage: record <filename>");
                break;
            case "replay":
                if (parts.length == 2) handleReplay(parts[1]);
                else view.displayError("Usage: replay <filename>");
                break;
            case "help":
                view.displayHelp();
                break;
            case "quit":
                handleQuit();
                break;
            default:
                view.displayError("Unknown command: " + command);
                view.displayHelp();
        }
    }

    // Handle move command
    private void handleMove(String[] parts) {
        try {
            int fromRow = Integer.parseInt(parts[1]);
            int fromCol = Integer.parseInt(parts[2]);
            int toRow = Integer.parseInt(parts[3]);
            int toCol = Integer.parseInt(parts[4]);

            Position from = new Position(fromRow, fromCol);
            Position to = new Position(toRow, toCol);

            boolean success = game.makeMove(from, to);

            if (success) {
                view.displayInfo("Move executed: " + from + " -> " + to);
                if (recording && recorder != null) recorder.recordMove(from, to);
            } else {
                view.displayError("Move failed");
            }
        } catch (NumberFormatException e) {
            view.displayError("Invalid coordinates. Use numbers only.");
        }
    }

    // Handle undo command
    private void handleUndo() {
        boolean success = game.undo();
        if (success) view.displayInfo("Move undone!");
        else view.displayError("Cannot undo!");
    }

    // Handle save command
    private void handleSave(String filename) {
        if (!filename.endsWith(".jungle")) filename += ".jungle";

        try {
            GameSaver.saveGame(game, filename);
            view.displayInfo("Game saved to " + filename);
        } catch (Exception e) {
            view.displayError("Failed to save game: " + e.getMessage());
        }
    }

    // Handle load command
    private void handleLoad(String filename) {
        if (!filename.endsWith(".jungle")) filename += ".jungle";

        try {
            game = GameSaver.loadGame(filename);
            view.displayInfo("Game loaded from " + filename);
        } catch (Exception e) {
            view.displayError("Failed to load game: " + e.getMessage());
        }
    }

    // Handle start recording
    private void handleStartRecording(String filename) {
        if (!filename.endsWith(".record")) filename += ".record";

        try {
            recorder = new GameRecorder(filename, game);
            recording = true;
            view.displayInfo("Recording started to " + filename);
        } catch (Exception e) {
            view.displayError("Failed to start recording: " + e.getMessage());
        }
    }

    // Handle replay
    private void handleReplay(String filename) {
        if (!filename.endsWith(".record")) filename += ".record";

        try {
            GameRecorder.replayGame(filename, view);
            view.displayInfo("Replay finished");
        } catch (Exception e) {
            view.displayError("Failed to replay game: " + e.getMessage());
        }
    }

    // Handle quit
    private void handleQuit() {
        System.out.print("Are you sure you want to quit? (y/n): ");
        String response = scanner.nextLine().trim().toLowerCase();
        if (response.equals("y") || response.equals("yes")) {
            if (recording && recorder != null) recorder.close();
            view.displayInfo("Thanks for playing!");
            System.exit(0);
        }
    }

    // Generate random name
    private String generateRandomName() {
        String[] names = {"Alpha", "Beta", "Gamma", "Delta", "Epsilon",
                "Zeta", "Eta", "Theta", "Iota", "Kappa"};
        int index = (int) (Math.random() * names.length);
        return names[index];
    }
}