package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record KnightMovementRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isKnight)
                .map(knight -> isKnightJump(move))
                .orElse(true);
    }

    private boolean isKnightJump(Move move) {
        return move.fileDistance() + move.rankDistance() == 3;
    }
}