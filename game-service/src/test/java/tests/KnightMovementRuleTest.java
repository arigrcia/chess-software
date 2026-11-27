package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.KnightMovementRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class KnightMovementRuleTest {

    private final Rule rule = new KnightMovementRule(Position.startingPosition());

    @Test
    @DisplayName("El caballo puede saltar en L hacia delante")
    void knightShouldJumpForwardInL() {
        assertThat(rule.check(Move.of("g1", "f3"))).isTrue();
    }

    @Test
    @DisplayName("El caballo puede saltar en L tumbada")
    void knightShouldJumpSidewaysInL() {
        assertThat(rule.check(Move.of("b1", "d2"))).isTrue();
    }

    @Test
    @DisplayName("El caballo no puede avanzar dos casillas en línea recta")
    void knightShouldNotMoveTwoSquaresStraight() {
        assertThat(rule.check(Move.of("g1", "g3"))).isFalse();
    }

    @Test
    @DisplayName("El caballo no puede avanzar tres casillas en línea recta")
    void knightShouldNotMoveThreeSquaresStraight() {
        assertThat(rule.check(Move.of("g1", "g4"))).isFalse();
    }

    @Test
    @DisplayName("La regla no afecta a las piezas que no son caballos")
    void ruleShouldIgnoreOtherPieces() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }
}