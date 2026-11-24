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

    @Override
    public String toString() {
        return from.value() + to.value();
    }
}