package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class MoveValidator {
    private final List<Rule> rules;

    public MoveValidator(Position position) {
        this.rules = List.of(
                new NoMoveFromEmptySquareRule(position),
                new OnlyMoveOwnPiecesRule(position),
                new NoCaptureOfOwnPiecesRule(position),
                new KnightMovementRule(position),
                new KingMovementRule(position),
                new RookMovementRule(position),
                new BishopMovementRule(position),
                new QueenMovementRule(position),
                new PawnMovementRule(position),
                new KingSafetyRule(position)
        );
    }

    public boolean isValid(Move move) {
        return rules.stream().allMatch(rule -> rule.check(move));
    }
}