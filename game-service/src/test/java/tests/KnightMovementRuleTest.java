package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.KnightMovementRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class KnightMovementRuleTest {

    private final Rule rule = new KnightMovementRule(Position.startingPosition());

    @Test
    @DisplayName("Knight can jump forward in an L")
    void knightShouldJumpForwardInL() {
        assertThat(rule.check(Move.of("g1", "f3"))).isTrue();
    }

    @Test
    @DisplayName("Knight can jump sideways in an L")
    void knightShouldJumpSidewaysInL() {
        assertThat(rule.check(Move.of("b1", "d2"))).isTrue();
    }

    @Test
    @DisplayName("Knight cannot move two squares straight")
    void knightShouldNotMoveTwoSquaresStraight() {
        assertThat(rule.check(Move.of("g1", "g3"))).isFalse();
    }

    @Test
    @DisplayName("Knight cannot move three squares straight")
    void knightShouldNotMoveThreeSquaresStraight() {
        assertThat(rule.check(Move.of("g1", "g4"))).isFalse();
    }

    @Test
    @DisplayName("Rule ignores pieces that are not knights")
    void ruleShouldIgnoreOtherPieces() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }
}