package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

public record KingSafetyRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.pieceAt(move.from())
                .map(piece -> !isKingAttackedAfter(move, piece.color()))
                .orElse(true);
    }

    private boolean isKingAttackedAfter(Move move, Color side) {
        Position next = position.play(move);
        return next.find(Piece.of(side, 'k'))
                .map(king -> new AttackDetector(next).isAttacked(king, side.opposite()))
                .orElse(false);
    }
}