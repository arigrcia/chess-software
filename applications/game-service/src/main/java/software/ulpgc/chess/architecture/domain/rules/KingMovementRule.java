package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record KingMovementRule(Position position) implements PieceMovementRule {

    @Override
    public boolean appliesTo(Piece piece) {
        return piece.isKing();
    }

    @Override
    public boolean followsPattern(Move move) {
        return Math.max(move.fileDistance(), move.rankDistance()) == 1;
    }
}