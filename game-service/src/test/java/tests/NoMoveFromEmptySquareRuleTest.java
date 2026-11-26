package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.NoMoveFromEmptySquareRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class NoMoveFromEmptySquareRuleTest {

    private final Rule rule = new NoMoveFromEmptySquareRule(Position.startingPosition());

    @Test
    @DisplayName("Se puede mover si hay una pieza en la casilla de origen")
    void shouldAllowMoveWhenThereIsAPieceAtOrigin() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("No se puede mover desde una casilla vacía")
    void shouldRejectMoveFromEmptySquare() {
        assertThat(rule.check(Move.of("e4", "e5"))).isFalse();
    }
}