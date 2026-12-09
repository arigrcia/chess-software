package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.operations.NewRoomOperation;
import software.ulpgc.chess.architecture.operations.RoomJoinOperation;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.ports.UserDirectory;
import software.ulpgc.chess.infrastructure.adapters.HttpUserDirectory;
import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UserDirectoryTest {

    private final RoomStore store = new MemoryRoomStore();
    private final UserDirectory onlyAlice = "alice"::equals;

    @Test
    @DisplayName("A disconnected user cannot open a room")
    void disconnectedUserShouldNotOpenRoom() {
        assertThatThrownBy(() -> new NewRoomOperation(store, onlyAlice).execute(Map.of("player", "bob")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.UserDisconnected);
    }

    @Test
    @DisplayName("A disconnected user cannot join a room")
    void disconnectedUserShouldNotJoinRoom() {
        store.save(Room.open("room-1", "alice"));

        assertThatThrownBy(() -> new RoomJoinOperation(store, onlyAlice).execute(Map.of("id", "room-1", "player", "bob")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.UserDisconnected);
        assertThat(store.load("room-1")).map(Room::players).contains(List.of("alice"));
    }

    @Test
    @DisplayName("The HTTP directory asks the user service whether a user is connected")
    void httpDirectoryShouldAskUserService() {
        Javalin users = Javalin.create(config -> config.routes.get("/users/{name}",
                context -> context.result(String.valueOf(context.pathParam("name").equals("alice"))))).start(0);
        UserDirectory directory = new HttpUserDirectory("http://localhost:" + users.port());

        assertThat(directory.isConnected("alice")).isTrue();
        assertThat(directory.isConnected("bob")).isFalse();
        users.stop();
    }
}