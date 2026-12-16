package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Move;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MoveTest {

    @Test
    @DisplayName("File distance is positive in both directions")
    void fileDistanceShouldBePositiveInBothDirections() {
        assertThat(Move.of("b1", "d2").fileDistance()).isEqualTo(2);
        assertThat(Move.of("d2", "b1").fileDistance()).isEqualTo(2);
    }

    @Test
    @DisplayName("Rank distance is positive in both directions")
    void rankDistanceShouldBePositiveInBothDirections() {
        assertThat(Move.of("e2", "e4").rankDistance()).isEqualTo(2);
        assertThat(Move.of("e4", "e2").rankDistance()).isEqualTo(2);
    }

    @Test
    @DisplayName("Vertical move does not change file")
    void verticalMoveShouldHaveNoFileDistance() {
        assertThat(Move.of("a1", "a8").fileDistance()).isZero();
    }

    @Test
    @DisplayName("Move is shown as origin and destination together")
    void moveShouldBeShownAsOriginAndDestination() {
        assertThat(Move.of("e2", "e4")).hasToString("e2e4");
    }

    @Test
    @DisplayName("Move is read from origin and destination written together")
    void moveShouldBeReadFromText() {
        assertThat(Move.of("e2e4")).isEqualTo(Move.of("e2", "e4"));
    }

    @Test
    @DisplayName("A move that is not four characters long is rejected")
    void shortMoveShouldBeRejected() {
        assertThatThrownBy(() -> Move.of("e2"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid move: e2");
    }
}