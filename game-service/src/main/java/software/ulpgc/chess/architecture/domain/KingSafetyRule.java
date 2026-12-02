package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

public record KingSafetyRule(Position position) implements Rule {

    @Override
    public boolean check(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isKing)
                .map(king -> !isAttackedAfter(move, king.color().opposite()))
                .orElse(true);
    }

    private boolean isAttackedAfter(Move move, Color attacker) {
        return new AttackDetector(position.play(move)).isAttacked(move.to(), attacker);
    }
}