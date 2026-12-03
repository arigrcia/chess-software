package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public record LegalMoves(Position position) {

    public List<Move> all() {
        MoveValidator validator = new MoveValidator(position);
        return position.squaresOf(position.sideToMove())
                .flatMap(this::candidatesFrom)
                .filter(validator::isValid)
                .toList();
    }

    private Stream<Move> candidatesFrom(Square from) {
        return allSquares()
                .filter(to -> !to.equals(from))
                .map(to -> new Move(from, to));
    }

    private static Stream<Square> allSquares() {
        return IntStream.range(0, 64)
                .mapToObj(index -> Square.of(index % 8, index / 8));
    }
}