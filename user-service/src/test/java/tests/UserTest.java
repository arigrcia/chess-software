package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.UserStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryUserStore;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UserTest {

    @Test
    @DisplayName("A registered user starts disconnected")
    void registeredUserShouldStartDisconnected() {
        assertThat(User.register("alice").connected()).isFalse();
    }

    @Test
    @DisplayName("Connecting returns a new connected user and leaves the old one unchanged")
    void connectingShouldReturnNewUser() {
        User user = User.register("alice");

        User connected = user.connect();

        assertThat(connected.connected()).isTrue();
        assertThat(user.connected()).isFalse();
    }

    @Test
    @DisplayName("Disconnecting returns a disconnected user")
    void disconnectingShouldReturnDisconnectedUser() {
        assertThat(User.register("alice").connect().disconnect().connected()).isFalse();
    }

    @Test
    @DisplayName("A user without a name is rejected")
    void userWithoutNameShouldBeRejected() {
        assertThatThrownBy(() -> User.register(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("The memory store gives back the saved user")
    void memoryStoreShouldGiveBackSavedUser() {
        UserStore store = new MemoryUserStore();
        User user = User.register("alice");

        store.save(user);

        assertThat(store.load("alice")).contains(user);
        assertThat(store.load("bob")).isEmpty();
    }
}