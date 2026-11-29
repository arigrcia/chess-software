package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record BishopMovementRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isBishop)
                .map(bishop -> isDiagonal(move) && position.board().isPathClear(move.from(), move.to()))
                .orElse(true);
    }

    private boolean isDiagonal(Move move) {
        return move.fileDistance() == move.rankDistance();
    }
}