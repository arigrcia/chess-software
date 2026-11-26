package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public record OnlyMoveOwnPiecesRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .map(piece -> piece.color() == position.state().side())
                .orElse(false);
    }
}