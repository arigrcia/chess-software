package software.ulpgc.chess.architecture.model;

import java.util.List;
import java.util.Optional;

public record MoveSelection(List<String> squares) {
    public static final MoveSelection EMPTY = new MoveSelection(List.of());

    public MoveSelection {
        squares = List.copyOf(squares);
    }

    public MoveSelection click(int column, int row, BoardLayout board) {
        String square = nameOf(column, row);
        return squares.size() == 1
                ? new MoveSelection(List.of(squares.getFirst(), square))
                : board.pieceAt(column, row).map(piece -> new MoveSelection(List.of(square))).orElse(EMPTY);
    }

    public Optional<String> origin() {
        return squares.stream().findFirst().filter(square -> squares.size() == 1);
    }

    public Optional<String> move() {
        return Optional.of(squares).filter(selected -> selected.size() == 2).map(selected -> String.join("", selected));
    }

    public static String nameOf(int column, int row) {
        return "" + (char) ('a' + column) + (8 - row);
    }
}