package software.ulpgc.chess.architecture.model.board;

public record Square(File file, Rank rank) {

    public Square {
        if (file == null || rank == null) {
            throw new IllegalArgumentException("A square needs a file and a rank");
        }
    }

    public static Square of(String value) {
        if (value == null || value.length() != 2) {
            throw new IllegalArgumentException("Invalid square: " + value);
        }
        return new Square(File.of(value.charAt(0)), Rank.of(value.charAt(1)));
    }

    public static Square of(File file, Rank rank) {
        return new Square(file, rank);
    }

    public static Square of(int file, int rank) {
        if (!isInsideBoard(file, rank)) {
            throw new IllegalArgumentException("Square outside the board: " + file + ", " + rank);
        }
        return new Square(File.values()[file], Rank.values()[rank]);
    }

    public static boolean isInsideBoard(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }

    public String value() {
        return "" + file.symbol() + rank.symbol();
    }

    public int fileIndex() {
        return file.ordinal();
    }

    public int rankIndex() {
        return rank.ordinal();
    }

    public boolean isLastRank() {
        return rank == Rank.One || rank == Rank.Eight;
    }

    public Square towards(Square to) {
        if (this.equals(to)) return this;
        int fileStep = Integer.compare(to.fileIndex(), this.fileIndex());
        int rankStep = Integer.compare(to.rankIndex(), this.rankIndex());
        return Square.of(fileIndex() + fileStep, rankIndex() + rankStep);
    }

    @Override
    public String toString() {
        return value();
    }
}