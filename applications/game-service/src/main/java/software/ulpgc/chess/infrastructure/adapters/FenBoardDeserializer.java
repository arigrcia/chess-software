package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.BoardDeserializer;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class FenBoardDeserializer implements BoardDeserializer {

    @Override
    public Board deserialize(String value) {
        String[] ranks = value.split(" ")[0].split("/");
        return new Board(IntStream.range(0, ranks.length)
                .boxed()
                .flatMap(row -> piecesIn(7 - row, expand(ranks[row])))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
    }

    private String expand(String rank) {
        return rank.chars()
                .mapToObj(symbol -> Character.isDigit(symbol) ? ".".repeat(symbol - '0') : Character.toString(symbol))
                .collect(Collectors.joining());
    }

    private Stream<Map.Entry<Square, Piece>> piecesIn(int rank, String squares) {
        return IntStream.range(0, squares.length())
                .filter(file -> squares.charAt(file) != '.')
                .mapToObj(file -> Map.entry(Square.of(file, rank), Piece.of(squares.charAt(file))));
    }
}