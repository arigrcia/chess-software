package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;

public record AttackDetector(Position position) {

    public boolean isAttacked(Square square, Color attacker) {
        Position target = withTargetAt(square, attacker);
        return position.board().pieces().entrySet().stream()
                .filter(entry -> entry.getValue().color() == attacker)
                .filter(entry -> !entry.getKey().equals(square))
                .anyMatch(entry -> canReach(target, new Move(entry.getKey(), square)));
    }

    private Position withTargetAt(Square square, Color attacker) {
        Board board = position.board().with(square, Piece.of(attacker.opposite(), 'p'));
        return new Position(board, position.state());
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