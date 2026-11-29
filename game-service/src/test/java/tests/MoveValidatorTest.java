package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class MoveValidatorTest {

    private final MoveValidator validator = new MoveValidator(Position.startingPosition());

    @Test
    @DisplayName("Un movimiento que cumple todas las reglas es válido")
    void moveThatPassesAllRulesShouldBeValid() {
        assertThat(validator.isValid(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("Un movimiento desde una casilla vacía no es válido")
    void moveFromEmptySquareShouldNotBeValid() {
        assertThat(validator.isValid(Move.of("e4", "e5"))).isFalse();
    }

    @Test
    @DisplayName("En el turno de las blancas no se puede mover una pieza negra")
    void opponentPieceShouldNotBeMovable() {
        assertThat(validator.isValid(Move.of("e7", "e5"))).isFalse();
    }

    @Test
    @DisplayName("No se puede capturar una pieza del propio color")
    void ownPieceShouldNotBeCaptured() {
        assertThat(validator.isValid(Move.of("a1", "a2"))).isFalse();
    }

    @Test
    @DisplayName("La torre no puede saltar por encima de otras piezas")
    void rookShouldNotJumpOverPieces() {
        assertThat(validator.isValid(Move.of("a1", "a3"))).isFalse();
    }

    @Test
    @DisplayName("El alfil no puede saltar por encima de otras piezas")
    void bishopShouldNotJumpOverPieces() {
        assertThat(validator.isValid(Move.of("c1", "e3"))).isFalse();
    }

    @Test
    @DisplayName("La dama no puede saltar por encima de otras piezas")
    void queenShouldNotJumpOverPieces() {
        assertThat(validator.isValid(Move.of("d1", "d3"))).isFalse();
    }
}