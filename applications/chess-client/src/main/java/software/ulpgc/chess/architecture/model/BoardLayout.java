package software.ulpgc.chess.architecture.model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public record BoardLayout(List<String> rows) {
    private static final char EMPTY = '.';
    private static final Pattern DIGIT = Pattern.compile("[1-8]");
    public static final BoardLayout INITIAL = of("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1");

    public BoardLayout {
        if (rows.size() != 8 || rows.stream().anyMatch(row -> row.length() != 8)) {
            throw new IllegalArgumentException("A board needs 8 rows of 8 squares");
        }
        rows = List.copyOf(rows);
    }

    public static BoardLayout of(String fen) {
        return new BoardLayout(Arrays.stream(fen.split(" ")[0].split("/"))
                .map(row -> DIGIT.matcher(row).replaceAll(digit -> String.valueOf(EMPTY).repeat(Integer.parseInt(digit.group()))))
                .toList());
    }

    public Optional<Character> pieceAt(int column, int row) {
        return Optional.of(rows.get(row).charAt(column)).filter(symbol -> symbol != EMPTY);
    }

    public Optional<Character> pieceAt(String square) {
        return pieceAt(square.charAt(0) - 'a', '8' - square.charAt(1));
    }
}