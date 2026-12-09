package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.BishopMovementRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class BishopMovementRuleTest {

    private final Board lonelyBishop = new Board(Map.of(
            Square.of("d4"), Piece.WhiteBishop,
            Square.of("e1"), Piece.WhiteKing,
            Square.of("e8"), Piece.BlackKing
    ));
    private final Rule rule = new BishopMovementRule(new Position(lonelyBishop, State.initial()));

    @Test
    @DisplayName("Bishop can move diagonally forward")
    void bishopShouldMoveDiagonallyForward() {
        assertThat(rule.check(Move.of("d4", "g7"))).isTrue();
    }

    @Test
    @DisplayName("Bishop can move diagonally backward")
    void bishopShouldMoveDiagonallyBackward() {
        assertThat(rule.check(Move.of("d4", "a1"))).isTrue();
    }

    @Test
    @DisplayName("Bishop cannot move in a straight line")
    void bishopShouldNotMoveStraight() {
        assertThat(rule.check(Move.of("d4", "d6"))).isFalse();
    }
}