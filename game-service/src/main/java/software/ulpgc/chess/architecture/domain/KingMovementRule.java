package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record KingMovementRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isKing)
                .map(king -> isOneStep(move))
                .orElse(true);
    }

    private boolean isOneStep(Move move) {
        return Math.max(move.fileDistance(), move.rankDistance()) == 1;
    }
}