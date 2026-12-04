package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;

public interface SlidingPieceMovementRule extends PieceMovementRule {

    boolean followsDirection(Move move);

    @Override
    default boolean followsPattern(Move move) {
        return followsDirection(move) && position().isPathClear(move.from(), move.to());
    }
}