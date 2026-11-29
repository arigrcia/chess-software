package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record RookMovementRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isRook)
                .map(rook -> isStraightLine(move) && position.board().isPathClear(move.from(), move.to()))
                .orElse(true);
    }

    private boolean isStraightLine(Move move) {
        return move.fileDistance() == 0 || move.rankDistance() == 0;
    }
}