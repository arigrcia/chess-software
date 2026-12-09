package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record KnightMovementRule(Position position) implements PieceMovementRule {

    @Override
    public boolean appliesTo(Piece piece) {
        return piece.isKnight();
    }

    @Override
    public boolean followsPattern(Move move) {
        return move.fileDistance() * move.rankDistance() == 2;
    }
}