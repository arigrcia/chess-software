package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public record QueenMovementRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isQueen)
                .map(queen -> isStraightLineOrDiagonal(move) && position.board().isPathClear(move.from(), move.to()))
                .orElse(true);
    }

    private boolean isStraightLineOrDiagonal(Move move) {
        return move.fileDistance() == 0 || move.rankDistance() == 0 || move.fileDistance() == move.rankDistance();
    }
}