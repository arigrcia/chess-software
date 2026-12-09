package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.NoCaptureOfOwnPiecesRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class NoCaptureOfOwnPiecesRuleTest {

    private final Rule rule = new NoCaptureOfOwnPiecesRule(Position.startingPosition());

    @Test
    @DisplayName("Piece can move to an empty square")
    void moveToEmptySquareShouldBeAllowed() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("Opponent piece can be captured")
    void captureOfOpponentPieceShouldBeAllowed() {
        assertThat(rule.check(Move.of("d1", "d8"))).isTrue();
    }

    @Test
    @DisplayName("Own piece cannot be captured")
    void captureOfOwnPieceShouldBeRejected() {
        assertThat(rule.check(Move.of("a1", "a2"))).isFalse();
    }
}