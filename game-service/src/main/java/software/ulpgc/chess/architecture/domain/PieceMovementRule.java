package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public interface PieceMovementRule extends Rule {

    Position position();

    boolean appliesTo(Piece piece);

    boolean followsPattern(Move move);

    @Override
    default boolean check(Move move) {
        return position().board().pieceAt(move.from())
                .filter(this::appliesTo)
                .map(piece -> followsPattern(move))
                .orElse(true);
    }
}