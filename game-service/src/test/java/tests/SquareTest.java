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
    @DisplayName("Creates a square from its notation")
    void shouldCreateSquareFromNotation() {
        Square square = Square.of("e4");

        assertThat(square.file()).isEqualTo(File.E);
        assertThat(square.rank()).isEqualTo(Rank.Four);
        assertThat(square.value()).isEqualTo("e4");
    }

    @Test
    @DisplayName("Creates the corners from zero-based indexes")
    void shouldCreateCornersFromIndexes() {
        assertThat(Square.of(0, 0)).isEqualTo(Square.of("a1"));
        assertThat(Square.of(7, 0)).isEqualTo(Square.of("h1"));
        assertThat(Square.of(0, 7)).isEqualTo(Square.of("a8"));
        assertThat(Square.of(7, 7)).isEqualTo(Square.of("h8"));
    }

    @Test
    @DisplayName("Rejects invalid notation with a clear error")
    void shouldRejectInvalidNotation() {
        assertThatThrownBy(() -> Square.of("z9")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of("e")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of((String) null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Rejects indexes outside the board")
    void shouldRejectIndexesOutsideBoard() {
        assertThatThrownBy(() -> Square.of(8, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of(0, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Only ranks 1 and 8 are last ranks")
    void onlyFirstAndEighthRanksShouldBeLastRank() {
        assertThat(Square.of("e1").isLastRank()).isTrue();
        assertThat(Square.of("e8").isLastRank()).isTrue();
        assertThat(Square.of("e4").isLastRank()).isFalse();
    }

    @Test
    @DisplayName("Steps straight or diagonally towards another square")
    void shouldStepTowardsAnotherSquare() {
        assertThat(Square.of("e1").towards(Square.of("e4"))).isEqualTo(Square.of("e2"));
        assertThat(Square.of("a1").towards(Square.of("h8"))).isEqualTo(Square.of("b2"));
        assertThat(Square.of("h4").towards(Square.of("a4"))).isEqualTo(Square.of("g4"));
        assertThat(Square.of("d5").towards(Square.of("d5"))).isEqualTo(Square.of("d5"));
    }
}