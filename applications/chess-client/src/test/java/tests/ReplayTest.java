package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.Replay;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ReplayTest {

    private static final BoardLayout AFTER_E4 = BoardLayout.of("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR");
    private static final BoardLayout AFTER_E5 = BoardLayout.of("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR");
    private final Replay replay = Replay.of(List.of(BoardLayout.INITIAL, AFTER_E4, AFTER_E5), List.of("e2e4", "e7e5"));

    @Test
    @DisplayName("A replay starts at the starting position")
    void replayShouldStartAtStartingPosition() {
        assertThat(replay.board()).isEqualTo(BoardLayout.INITIAL);
        assertThat(replay.description()).isEqualTo("Start position");
    }

    @Test
    @DisplayName("Going forward shows the board after the next move")
    void nextShouldShowNextMove() {
        Replay next = replay.next();

        assertThat(next.board()).isEqualTo(AFTER_E4);
        assertThat(next.description()).isEqualTo("Move 1/2: e2e4");
    }

    @Test
    @DisplayName("Going back returns to the previous board")
    void previousShouldReturnToPreviousBoard() {
        assertThat(replay.next().next().previous().board()).isEqualTo(AFTER_E4);
    }

    @Test
    @DisplayName("Moving through a replay leaves the original unchanged")
    void movingShouldNotChangeOriginal() {
        replay.next();

        assertThat(replay.step()).isZero();
    }

    @Test
    @DisplayName("Going back from the starting position stays there")
    void previousAtStartShouldStay() {
        assertThat(replay.previous().board()).isEqualTo(BoardLayout.INITIAL);
    }

    @Test
    @DisplayName("Going forward from the last position stays there")
    void nextAtEndShouldStay() {
        assertThat(replay.next().next().next().board()).isEqualTo(AFTER_E5);
    }
}