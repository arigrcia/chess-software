package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.NoMoveFromEmptySquareRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class NoMoveFromEmptySquareRuleTest {

    private final Rule rule = new NoMoveFromEmptySquareRule(Position.startingPosition());

    @Test
    @DisplayName("Move is allowed when there is a piece at the origin")
    void shouldAllowMoveWhenThereIsAPieceAtOrigin() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("Move from an empty square is rejected")
    void shouldRejectMoveFromEmptySquare() {
        assertThat(rule.check(Move.of("e4", "e5"))).isFalse();
    }
}