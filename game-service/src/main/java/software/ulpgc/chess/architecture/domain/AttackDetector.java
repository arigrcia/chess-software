package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;

public record AttackDetector(Position position) {

    public boolean isAttacked(Square square, Color attacker) {
        Position target = position.with(square, Piece.of(attacker.opposite(), 'p'));
        return position.squaresOf(attacker)
                .filter(from -> !from.equals(square))
                .anyMatch(from -> canReach(target, new Move(from, square)));
    }

    private boolean canReach(Position target, Move move) {
        return movementRules(target).stream().allMatch(rule -> rule.check(move));
    }

    private List<Rule> movementRules(Position target) {
        return List.of(
                new KnightMovementRule(target),
                new KingMovementRule(target),
                new RookMovementRule(target),
                new BishopMovementRule(target),
                new QueenMovementRule(target),
                new PawnMovementRule(target)
        );
    }
}