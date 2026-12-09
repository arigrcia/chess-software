package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.BoardLayout;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BoardLayoutTest {

    @Test
    @DisplayName("The initial layout has the black rook on the top left and the white king on e1")
    void initialLayoutShouldHavePiecesInPlace() {
        assertThat(BoardLayout.INITIAL.pieceAt(0, 0)).contains('r');
        assertThat(BoardLayout.INITIAL.pieceAt(4, 7)).contains('K');
    }

    @Test
    @DisplayName("Digits in the FEN become empty squares")
    void digitsShouldBecomeEmptySquares() {
        assertThat(BoardLayout.INITIAL.pieceAt(3, 4)).isEmpty();
        assertThat(BoardLayout.INITIAL.rows().get(4)).isEqualTo("........");
    }

    @Test
    @DisplayName("A layout after 1. e4 shows the pawn on e4 and an empty e2")
    void layoutAfterE4ShouldShowMovedPawn() {
        BoardLayout layout = BoardLayout.of("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b - - 0 1");

        assertThat(layout.pieceAt(4, 4)).contains('P');
        assertThat(layout.pieceAt(4, 6)).isEmpty();
    }

    @Test
    @DisplayName("A board without 8 rows of 8 squares is rejected")
    void wrongSizeShouldBeRejected() {
        assertThatThrownBy(() -> new BoardLayout(List.of("rnbqkbnr")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}