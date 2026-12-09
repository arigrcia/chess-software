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
        Optional<Character> target = board.pieceAt(column, row);
        return origin()
                .filter(from -> !sameSide(board.pieceAt(from), target))
                .map(from -> new MoveSelection(List.of(from, square)))
                .orElseGet(() -> target.map(piece -> new MoveSelection(List.of(square))).orElse(EMPTY));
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

    private static boolean sameSide(Optional<Character> first, Optional<Character> second) {
        return first.flatMap(one -> second.map(other -> Character.isUpperCase(one) == Character.isUpperCase(other))).orElse(false);
    }
}