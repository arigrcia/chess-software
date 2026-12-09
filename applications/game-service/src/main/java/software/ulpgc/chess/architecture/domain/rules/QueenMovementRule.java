package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record QueenMovementRule(Position position) implements SlidingPieceMovementRule {

    @Override
    public boolean appliesTo(Piece piece) {
        return piece.isQueen();
    }

    @Override
    public boolean followsDirection(Move move) {
        return move.isStraight() || move.isDiagonal();
    }
}