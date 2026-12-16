package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.infrastructure.adapters.MockGameGateway;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MockGameGatewayTest {

    private final GameGateway gateway = new MockGameGateway();

    @Test
    @DisplayName("A new game starts with the initial board and white to move")
    void newGameShouldStartWithInitialBoard() {
        GameState state = gateway.load(gateway.create("game-1", "alice", "bob"));

        assertThat(state.board()).isEqualTo(BoardLayout.INITIAL);
        assertThat(state.turn()).isEqualTo("White");
        assertThat(state.moves()).isEmpty();
    }

    @Test
    @DisplayName("Playing records the move and passes the turn")
    void playingShouldRecordMoveAndPassTurn() {
        String id = gateway.create("game-1", "alice", "bob");

        gateway.play(id, "alice", "e2e4");

        assertThat(gateway.load(id).moves()).containsExactly("e2e4");
        assertThat(gateway.load(id).turn()).isEqualTo("Black");
    }

    @Test
    @DisplayName("A game exists only after it is created")
    void gameShouldExistAfterCreation() {
        assertThat(gateway.exists("game-1")).isFalse();

        gateway.create("game-1", "alice", "bob");

        assertThat(gateway.exists("game-1")).isTrue();
    }

    @Test
    @DisplayName("The mock does not know the rules, so it gives no destinations")
    void mockShouldGiveNoDestinations() {
        assertThat(gateway.destinations(gateway.create("game-1", "alice", "bob"), "e2")).isEmpty();
    }

    @Test
    @DisplayName("The mock gives one position more than moves played")
    void mockShouldGiveOnePositionPerMovePlusStart() {
        String id = gateway.create("game-1", "alice", "bob");

        gateway.play(id, "alice", "e2e4");

        assertThat(gateway.positions(id)).hasSize(2);
    }

    @Test
    @DisplayName("A game state keeps its own copy of the moves")
    void gameStateShouldCopyMoves() {
        List<String> moves = new ArrayList<>(List.of("e2e4"));
        GameState state = new GameState("game-1", BoardLayout.INITIAL, "Black", "InProgress", moves);

        moves.add("e7e5");

        assertThat(state.moves()).containsExactly("e2e4");
    }
}