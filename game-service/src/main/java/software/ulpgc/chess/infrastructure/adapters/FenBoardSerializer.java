package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.BoardSerializer;

import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FenBoardSerializer implements BoardSerializer {
    private static final Pattern EMPTY_SQUARES = Pattern.compile("1+");

    @Override
    public String serialize(Board board) {
        return IntStream.iterate(7, rank -> rank >= 0, rank -> rank - 1)
                .mapToObj(rank -> serialize(board, rank))
                .collect(Collectors.joining("/"));
    }

    private String serialize(Board board, int rank) {
        String squares = IntStream.range(0, 8)
                .mapToObj(file -> symbolAt(board, Square.of(file, rank)))
                .collect(Collectors.joining());
        return EMPTY_SQUARES.matcher(squares).replaceAll(run -> String.valueOf(run.group().length()));
    }

    private String symbolAt(Board board, Square square) {
        return board.pieceAt(square)
                .map(piece -> String.valueOf(piece.symbol()))
                .orElse("1");
    }
}