package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Orientation;

import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

public class OrientationTest {

    @Test
    @DisplayName("White keeps every row and column where it is")
    void whiteShouldKeepIndexes() {
        assertThat(Orientation.White.orient(0)).isEqualTo(0);
        assertThat(Orientation.White.orient(7)).isEqualTo(7);
    }

    @Test
    @DisplayName("Black turns the board around")
    void blackShouldMirrorIndexes() {
        assertThat(Orientation.Black.orient(0)).isEqualTo(7);
        assertThat(Orientation.Black.orient(3)).isEqualTo(4);
        assertThat(Orientation.Black.orient(7)).isEqualTo(0);
    }

    @Test
    @DisplayName("Turning the board twice leaves it as it was")
    void blackTwiceShouldGiveBackSameIndex() {
        assertThat(IntStream.range(0, 8).map(Orientation.Black::orient).map(Orientation.Black::orient))
                .containsExactly(0, 1, 2, 3, 4, 5, 6, 7);
    }
}