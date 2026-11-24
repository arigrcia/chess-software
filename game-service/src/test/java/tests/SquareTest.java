package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SquareTest {

    @Test
    @DisplayName("Debe crear una casilla a partir de su notación")
    void shouldCreateSquareFromNotation() {
        Square square = Square.of("e4");

        assertThat(square.file()).isEqualTo(File.E);
        assertThat(square.rank()).isEqualTo(Rank.Four);
        assertThat(square.value()).isEqualTo("e4");
    }

    @Test
    @DisplayName("Debe crear las esquinas a partir de índices que empiezan en 0")
    void shouldCreateCornersFromIndexes() {
        assertThat(Square.of(0, 0)).isEqualTo(Square.of("a1"));
        assertThat(Square.of(7, 0)).isEqualTo(Square.of("h1"));
        assertThat(Square.of(0, 7)).isEqualTo(Square.of("a8"));
        assertThat(Square.of(7, 7)).isEqualTo(Square.of("h8"));
    }

    @Test
    @DisplayName("Debe rechazar notaciones incorrectas con un error claro")
    void shouldRejectInvalidNotation() {
        assertThatThrownBy(() -> Square.of("z9")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of("e")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of((String) null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Debe rechazar índices fuera del tablero")
    void shouldRejectIndexesOutsideBoard() {
        assertThatThrownBy(() -> Square.of(8, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of(0, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Solo las filas 1 y 8 deben ser la última fila")
    void onlyFirstAndEighthRanksShouldBeLastRank() {
        assertThat(Square.of("e1").isLastRank()).isTrue();
        assertThat(Square.of("e8").isLastRank()).isTrue();
        assertThat(Square.of("e4").isLastRank()).isFalse();
    }

    @Test
    @DisplayName("Debe dar el siguiente paso en línea recta o en diagonal hacia otra casilla")
    void shouldStepTowardsAnotherSquare() {
        assertThat(Square.of("e1").towards(Square.of("e4"))).isEqualTo(Square.of("e2"));
        assertThat(Square.of("a1").towards(Square.of("h8"))).isEqualTo(Square.of("b2"));
        assertThat(Square.of("h4").towards(Square.of("a4"))).isEqualTo(Square.of("g4"));
        assertThat(Square.of("d5").towards(Square.of("d5"))).isEqualTo(Square.of("d5"));
    }
}