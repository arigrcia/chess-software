package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;
import java.util.stream.Stream;

public record Position(Board board, State state) {

    public Position {
        if (board == null || state == null) {
            throw new IllegalArgumentException("A position needs a board and a state");
        }
    }

    public static Position startingPosition() {
        return new Position(Board.startingPosition(), State.initial());
    }

    public Position play(Move move) {
        return new Position(board.next(move.from(), move.to()), state.nextTurn());
    }

    public Position with(Square square, Piece piece) {
        return new Position(board.with(square, piece), state);
    }

    public Color sideToMove() {
        return state.side();
    }

    public Optional<Piece> pieceAt(Square square) {
        return board.pieceAt(square);
    }

    public Optional<Square> find(Piece piece) {
        return board.find(piece);
    }

    public Stream<Square> squaresOf(Color color) {
        return board.squaresOf(color);
    }

    public boolean isPathClear(Square from, Square to) {
        return board.isPathClear(from, to);
    }
}