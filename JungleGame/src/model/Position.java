package model;

import java.util.Objects;

public class Position {
    private final int row;    // 0-8 (9 rows)
    private final int column; // 0-6 (7 columns)

    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() { return row; }
    public int getColumn() { return column; }

    public boolean isValid() {
        return row >= 0 && row < 9 && column >= 0 && column < 7;
    }

    public boolean isWater() {
        return (row >= 3 && row <= 5) &&
               ((column >= 1 && column <= 2) || (column >= 4 && column <= 5));
    }

    public boolean isTrap(int player) {
        if (player == 0) {
            return (row == 0 && (column == 2 || column == 4)) ||
                   (row == 1 && column == 3);
        } else {
            return (row == 8 && (column == 2 || column == 4)) ||
                   (row == 7 && column == 3);
        }
    }

    public boolean isDen(int player) {
        if (player == 0) return row == 0 && column == 3;
        else return row == 8 && column == 3;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Position)) return false;
        Position other = (Position) obj;
        return row == other.row && column == other.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    @Override
    public String toString() {
        return "(" + row + "," + column + ")";
    }
}