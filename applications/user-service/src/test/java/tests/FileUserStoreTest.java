package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.UserStore;
import software.ulpgc.chess.infrastructure.adapters.FileUserStore;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileUserStoreTest {

    @TempDir
    Path folder;

    @Test
    @DisplayName("A connected user survives a restart of the store")
    void connectedUserShouldSurviveRestart() {
        User alice = User.register("alice").connect();
        new FileUserStore(folder.resolve("users")).save(alice);

        UserStore restarted = new FileUserStore(folder.resolve("users"));

        assertThat(restarted.load("alice")).contains(alice);
    }

    @Test
    @DisplayName("Saving again replaces the stored user")
    void savingAgainShouldReplaceUser() {
        UserStore store = new FileUserStore(folder);
        store.save(User.register("alice").connect());

        store.save(User.register("alice"));

        assertThat(store.load("alice")).contains(User.register("alice"));
    }

    @Test
    @DisplayName("Loading an unknown user gives nothing")
    void unknownUserShouldBeEmpty() {
        assertThat(new FileUserStore(folder).load("bob")).isEmpty();
    }
}