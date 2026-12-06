package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.FileGameStore;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileGameStoreTest {

    @TempDir
    Path folder;

    private final GameRecord game = GameRecord.start("game-1", "alice", "bob", "2026-12-06T14:00:00Z");

    @Test
    @DisplayName("A saved game is loaded back with the same data")
    void savedGameShouldBeLoadedBack() {
        GameStore store = new FileGameStore(folder);

        store.save(game);

        assertThat(store.load("game-1")).contains(game);
    }

    @Test
    @DisplayName("The moves of a game survive a restart of the store")
    void movesShouldSurviveRestart() {
        GameRecord played = game.play(Move.of("e2e4")).play(Move.of("e7e5"));
        new FileGameStore(folder).save(played);

        GameStore restarted = new FileGameStore(folder);

        assertThat(restarted.load("game-1")).contains(played);
    }

    @Test
    @DisplayName("Loading an unknown game gives nothing")
    void unknownGameShouldBeEmpty() {
        assertThat(new FileGameStore(folder).load("missing")).isEmpty();
    }

    @Test
    @DisplayName("Saving creates the folder when it does not exist yet")
    void savingShouldCreateMissingFolder() {
        GameStore store = new FileGameStore(folder.resolve("data").resolve("games"));

        store.save(game);

        assertThat(store.load("game-1")).contains(game);
    }
}