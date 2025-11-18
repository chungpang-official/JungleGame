// File: src/model/Player.java
package model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private final int id;
    private final String name;
    private final List<Piece> pieces = new ArrayList<>();

    public Player(int id, String name, List<Piece> initialPieces) {
        this.id = id;
        this.name = name;
        if (initialPieces != null) {
            this.pieces.addAll(initialPieces);
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Piece> getPieces() {
        return pieces;
    }

    public boolean addPiece(Piece piece) {
        if (piece == null) return false;
        return pieces.add(piece);
    }

    public boolean removePiece(Piece piece) {
        if (piece == null) return false;
        return pieces.remove(piece);
    }
}