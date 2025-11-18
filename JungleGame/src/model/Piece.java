// java
package model;

public class Piece {
    public enum PieceType {
        RAT(1, "鼠", "Rat"),
        CAT(2, "貓", "Cat"),
        DOG(3, "狗", "Dog"),
        WOLF(4, "狼", "Wolf"),
        LEOPARD(5, "豹", "Leopard"),
        TIGER(6, "虎", "Tiger"),
        LION(7, "獅", "Lion"),
        ELEPHANT(8, "象", "Elephant");

        private final int rank;
        private final String chineseName;
        private final String englishName;

        PieceType(int rank, String chineseName, String englishName) {
            this.rank = rank;
            this.chineseName = chineseName;
            this.englishName = englishName;
        }

        public int getRank() { return rank; }
        public String getChineseName() { return chineseName; }
        public String getEnglishName() { return englishName; }
    }

    private PieceType type;
    private int owner; // 0 or 1
    private Position position;

    public Piece(PieceType type, int owner, Position position) {
        this.type = type;
        this.owner = owner;
        this.position = position;
    }

    // Getters
    public PieceType getType() { return type; }
    public int getOwner() { return owner; }
    public Position getPosition() { return position; }
    public int getRank() { return type.getRank(); }

    // Move piece to new position
    public void moveTo(Position newPosition) {
        this.position = newPosition;
    }

    // Check if this piece can capture target piece
    public boolean canCapture(Piece target, boolean inTrap) {
        // Same owner cannot capture
        if (this.owner == target.owner) return false;

        // In trap, any piece can capture
        if (inTrap) return true;

        // Special case: Rat can capture Elephant
        if (this.type == PieceType.RAT && target.type == PieceType.ELEPHANT) {
            return true;
        }

        // Special case: Elephant cannot capture Rat
        if (this.type == PieceType.ELEPHANT && target.type == PieceType.RAT) {
            return false;
        }

        // Normal case: higher or equal rank can capture
        return this.getRank() >= target.getRank();
    }

    // Check if piece can move to position
    public boolean canMoveTo(Position target) {
        // Basic validation
        if (!target.isValid()) return false;

        // Cannot move to own den
        if (target.isDen(this.owner)) return false;

        // Only Rat can go to water
        if (target.isWater() && this.type != PieceType.RAT) {
            return false;
        }

        // Lion and Tiger can jump over river
        if ((this.type == PieceType.LION || this.type == PieceType.TIGER) &&
                canJumpToPosition(target)) {
            return true;
        }

        // Normal movement: one square horizontally or vertically
        int rowDiff = Math.abs(target.getRow() - position.getRow());
        int colDiff = Math.abs(target.getColumn() - position.getColumn());

        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1);
    }

    // Check if Lion/Tiger can jump to target position
    private boolean canJumpToPosition(Position target) {
        // Must be straight line
        if (position.getRow() != target.getRow() &&
                position.getColumn() != target.getColumn()) {
            return false;
        }

        // Check if crossing water and no rat in between
        // Implementation requires board state (e.g. Board class) to check intervening squares.
        // Return false as placeholder; implement when Board reference is available.
        return false;
    }

    @Override
    public String toString() {
        return type.getEnglishName() + " (P" + owner + ") at " + position;
    }
}
