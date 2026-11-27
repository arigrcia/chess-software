package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Move;

import static org.assertj.core.api.Assertions.assertThat;

public class MoveTest {

    @Test
    @DisplayName("La distancia en columnas es positiva en ambos sentidos")
    void fileDistanceShouldBePositiveInBothDirections() {
        assertThat(Move.of("b1", "d2").fileDistance()).isEqualTo(2);
        assertThat(Move.of("d2", "b1").fileDistance()).isEqualTo(2);
    }

    @Test
    @DisplayName("La distancia en filas es positiva en ambos sentidos")
    void rankDistanceShouldBePositiveInBothDirections() {
        assertThat(Move.of("e2", "e4").rankDistance()).isEqualTo(2);
        assertThat(Move.of("e4", "e2").rankDistance()).isEqualTo(2);
    }

    @Test
    @DisplayName("Un movimiento vertical no cambia de columna")
    void verticalMoveShouldHaveNoFileDistance() {
        assertThat(Move.of("a1", "a8").fileDistance()).isZero();
    }

    @Test
    @DisplayName("Se muestra como origen y destino juntos")
    void moveShouldBeShownAsOriginAndDestination() {
        assertThat(Move.of("e2", "e4")).hasToString("e2e4");
    }
}