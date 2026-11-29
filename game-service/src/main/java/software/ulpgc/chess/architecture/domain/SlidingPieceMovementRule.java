package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;

public interface SlidingPieceMovementRule extends PieceMovementRule {

    boolean followsDirection(Move move);

    @Override
    default boolean followsPattern(Move move) {
        return followsDirection(move) && position().board().isPathClear(move.from(), move.to());
    }
}