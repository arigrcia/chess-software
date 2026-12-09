package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class GameStateTest {

    @Test
    @DisplayName("A game in progress says whose turn it is")
    void gameInProgressShouldShowTurn() {
        GameState state = new GameState("1", BoardLayout.INITIAL, "White", "InProgress", List.of());

        assertThat(state.summary()).isEqualTo("White to move");
    }

    @Test
    @DisplayName("A finished game shows its status")
    void finishedGameShouldShowStatus() {
        GameState state = new GameState("1", BoardLayout.INITIAL, "White", "Checkmate", List.of("f2f3", "e7e5", "g2g4", "d8h4"));

        assertThat(state.summary()).isEqualTo("Checkmate");
    }

    @Test
    @DisplayName("The moves of a game cannot be changed")
    void movesShouldBeImmutable() {
        GameState state = new GameState("1", BoardLayout.INITIAL, "Black", "InProgress", List.of("e2e4"));

        assertThat(state.moves()).isUnmodifiable();
    }
}