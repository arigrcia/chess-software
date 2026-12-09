package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.LoggingGameStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class LoggingGameStoreTest {

    private final List<String> lines = new ArrayList<>();
    private final GameStore inner = new MemoryGameStore();
    private final GameStore store = new LoggingGameStore(inner, lines::add);
    private final GameRecord game = GameRecord.start("game-1", "alice", "bob", "2026-12-06T15:00:00Z");

    @Test
    @DisplayName("Saving is written to the log and reaches the decorated store")
    void savingShouldBeLoggedAndDelegated() {
        store.save(game);

        assertThat(lines).containsExactly("save game-1 InProgress");
        assertThat(inner.load("game-1")).contains(game);
    }

    @Test
    @DisplayName("Loading is written to the log and answers what the decorated store has")
    void loadingShouldBeLoggedAndDelegated() {
        inner.save(game);

        assertThat(store.load("game-1")).contains(game);
        assertThat(lines).containsExactly("load game-1");
    }
}