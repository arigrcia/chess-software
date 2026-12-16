package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.infrastructure.adapters.MockGameGateway;
import software.ulpgc.chess.infrastructure.swing.GameMonitor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

public class GameMonitorTest {

    private final GameGateway gateway = new MockGameGateway();
    private final GameMonitor monitor = new GameMonitor(gateway, gateway.create("game-1", "alice", "bob"));

    @Test
    @DisplayName("Refreshing tells every observer the current state of the game")
    void refreshingShouldNotifyEveryObserver() {
        List<GameState> board = new CopyOnWriteArrayList<>();
        List<GameState> title = new CopyOnWriteArrayList<>();
        monitor.subscribe(board::add);
        monitor.subscribe(title::add);

        monitor.refresh();

        assertThat(board).hasSize(1);
        assertThat(title).hasSize(1);
    }

    @Test
    @DisplayName("Observers see the moves played by the rival")
    void observersShouldSeeRivalMoves() {
        List<GameState> states = new CopyOnWriteArrayList<>();
        monitor.subscribe(states::add);

        gateway.play("game-1", "alice", "e2e4");
        monitor.refresh();

        assertThat(states.getLast().moves()).containsExactly("e2e4");
        assertThat(states.getLast().turn()).isEqualTo("Black");
    }
}