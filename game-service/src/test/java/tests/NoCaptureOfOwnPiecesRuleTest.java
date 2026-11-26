package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.NoCaptureOfOwnPiecesRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class NoCaptureOfOwnPiecesRuleTest {

    private final Rule rule = new NoCaptureOfOwnPiecesRule(Position.startingPosition());

    @Test
    @DisplayName("Se puede mover a una casilla vacía")
    void moveToEmptySquareShouldBeAllowed() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("Se puede capturar una pieza del rival")
    void captureOfOpponentPieceShouldBeAllowed() {
        assertThat(rule.check(Move.of("d1", "d8"))).isTrue();
    }

    @Test
    @DisplayName("No se puede capturar una pieza del propio color")
    void captureOfOwnPieceShouldBeRejected() {
        assertThat(rule.check(Move.of("a1", "a2"))).isFalse();
    }
}