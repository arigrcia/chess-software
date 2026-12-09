package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.MoveSelection;

import static org.assertj.core.api.Assertions.assertThat;

public class MoveSelectionTest {

    private final BoardLayout board = BoardLayout.INITIAL;

    @Test
    @DisplayName("Squares are named from the top left a8 to the bottom right h1")
    void squaresShouldBeNamedInAlgebraicNotation() {
        assertThat(MoveSelection.nameOf(0, 0)).isEqualTo("a8");
        assertThat(MoveSelection.nameOf(4, 6)).isEqualTo("e2");
        assertThat(MoveSelection.nameOf(7, 7)).isEqualTo("h1");
    }

    @Test
    @DisplayName("The first click selects the origin square")
    void firstClickShouldSelectOrigin() {
        MoveSelection selection = MoveSelection.EMPTY.click(4, 6, board);

        assertThat(selection.origin()).contains("e2");
        assertThat(selection.move()).isEmpty();
    }

    @Test
    @DisplayName("The second click completes the move")
    void secondClickShouldCompleteMove() {
        MoveSelection selection = MoveSelection.EMPTY.click(4, 6, board).click(4, 4, board);

        assertThat(selection.move()).contains("e2e4");
        assertThat(selection.origin()).isEmpty();
    }

    @Test
    @DisplayName("Clicking leaves the previous selection unchanged")
    void clickingShouldNotChangePreviousSelection() {
        MoveSelection first = MoveSelection.EMPTY.click(4, 6, board);

        first.click(4, 4, board);

        assertThat(first.origin()).contains("e2");
    }

    @Test
    @DisplayName("Clicking an empty square does not select it as origin")
    void emptySquareShouldNotBeSelected() {
        MoveSelection selection = MoveSelection.EMPTY.click(3, 4, board);

        assertThat(selection.origin()).isEmpty();
    }

    @Test
    @DisplayName("Clicking another own piece changes the origin instead of making a move")
    void ownPieceShouldChangeOrigin() {
        MoveSelection selection = MoveSelection.EMPTY.click(4, 6, board).click(3, 6, board);

        assertThat(selection.origin()).contains("d2");
        assertThat(selection.move()).isEmpty();
    }

    @Test
    @DisplayName("Clicking an opponent piece completes the move")
    void opponentPieceShouldCompleteMove() {
        MoveSelection selection = MoveSelection.EMPTY.click(4, 6, board).click(4, 1, board);

        assertThat(selection.move()).contains("e2e7");
    }
}