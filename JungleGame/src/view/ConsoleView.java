package view;

import model.*;

public class ConsoleView {

    // Display the game board
    public void displayBoard(Board board) {
        System.out.println("\n=== JUNGLE GAME BOARD ===");
        System.out.println("  0  1  2  3  4  5  6");

        for (int row = 0; row < Board.ROWS; row++) {
            System.out.print(row + " ");
            for (int col = 0; col < Board.COLUMNS; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.getPieceAt(pos);

                if (piece != null) {
                    String symbol = getPieceSymbol(piece);
                    System.out.print(symbol + " ");
                } else {
                    String terrain = getTerrainSymbol(pos);
                    System.out.print(terrain + " ");
                }
            }
            System.out.println();
        }
        System.out.println("========================\n");
    }

    // Get piece symbol
    private String getPieceSymbol(Piece piece) {
        String owner = piece.getOwner() == 0 ? "A" : "B";
        switch (piece.getType()) {
            case RAT: return "R" + owner;
            case CAT: return "C" + owner;
            case DOG: return "D" + owner;
            case WOLF: return "W" + owner;
            case LEOPARD: return "L" + owner;
            case TIGER: return "T" + owner;
            case LION: return "I" + owner;
            case ELEPHANT: return "E" + owner;
            default: return "??";
        }
    }

    // Get terrain symbol
    private String getTerrainSymbol(Position pos) {
        if (pos.isDen(0)) return "D0";
        if (pos.isDen(1)) return "D1";
        if (pos.isTrap(0)) return "T0";
        if (pos.isTrap(1)) return "T1";
        if (pos.isWater()) return "~~";
        return "..";
    }

    // Display game status
    public void displayStatus(Game game) {
        Player current = game.getPlayer(game.getCurrentPlayer());
        System.out.println("Current Player: " + (current != null ? current.getName() : "N/A"));
        System.out.println("Player 0 pieces: " + game.getPlayer(0).getPieces().size());
        System.out.println("Player 1 pieces: " + game.getPlayer(1).getPieces().size());
        System.out.println("Undos used: " + game.getUndoCount() + "/3");
        System.out.println();
    }

    // Display welcome message
    public void displayWelcome() {
        System.out.println("================================");
        System.out.println("   WELCOME TO JUNGLE GAME!");
        System.out.println("================================");
        System.out.println("Symbols:");
        System.out.println("  RA/RB = Rat (Player A/B)");
        System.out.println("  CA/CB = Cat");
        System.out.println("  DA/DB = Dog");
        System.out.println("  WA/WB = Wolf");
        System.out.println("  LA/LB = Leopard");
        System.out.println("  TA/TB = Tiger");
        System.out.println("  IA/IB = Lion");
        System.out.println("  EA/EB = Elephant");
        System.out.println("\nTerrain:");
        System.out.println("  D0/D1 = Den");
        System.out.println("  T0/T1 = Trap");
        System.out.println("  ~~ = Water");
        System.out.println("  .. = Land");
        System.out.println("================================\n");
    }

    // Display help
    public void displayHelp() {
        System.out.println("\n=== COMMANDS ===");
        System.out.println("move <fromRow> <fromCol> <toRow> <toCol> - Make a move");
        System.out.println("undo - Undo last move (max 3 per game)");
        System.out.println("save <filename> - Save game");
        System.out.println("load <filename> - Load game");
        System.out.println("record <filename> - Start recording");
        System.out.println("replay <filename> - Replay recorded game");
        System.out.println("quit - Exit game");
        System.out.println("help - Show this help");
        System.out.println("================\n");
    }

    // Display winner
    public void displayWinner(Game game) {
        if (game.isGameOver()) {
            Player winner = game.getPlayer(game.getWinner());
            System.out.println("\n****************************");
            System.out.println("  GAME OVER!");
            System.out.println("  Winner: " + (winner != null ? winner.getName() : "N/A"));
            System.out.println("****************************\n");
        }
    }

    // Display error message
    public void displayError(String message) {
        System.out.println("ERROR: " + message);
    }

    // Display info message
    public void displayInfo(String message) {
        System.out.println("INFO: " + message);
    }
}