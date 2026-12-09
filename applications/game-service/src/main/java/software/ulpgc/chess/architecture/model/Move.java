package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to) {

    public Move {
        if (from == null || to == null) {
            throw new IllegalArgumentException("A move needs an origin and a destination");
        }
        if (from.equals(to)) {
            throw new IllegalArgumentException("A move must change square: " + from);
        }
    }

    public static Move of(String from, String to) {
        return new Move(Square.of(from), Square.of(to));
    }

    public int fileDistance() {
        return Math.abs(to.fileIndex() - from.fileIndex());
    }

    public int rankDistance() {
        return Math.abs(to.rankIndex() - from.rankIndex());
    }

    public boolean isStraight() {
        return fileDistance() == 0 || rankDistance() == 0;
    }

    public boolean isDiagonal() {
        return fileDistance() == rankDistance();
    }

    public static Move of(String move) {
        return of(move.substring(0, 2), move.substring(2, 4));
    }

    @Override
    public String toString() {
        return from.value() + to.value();
    }
}