package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public record NoMoveFromEmptySquareRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from()).isPresent();
    }
}