package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RoomTest {

    @Test
    @DisplayName("A new room has only its owner and is not full")
    void newRoomShouldHaveOnlyItsOwner() {
        Room room = Room.open("room-1", "alice");

        assertThat(room.players()).containsExactly("alice");
        assertThat(room.isFull()).isFalse();
    }

    @Test
    @DisplayName("Joining returns a new full room and leaves the old one unchanged")
    void joiningShouldReturnNewRoom() {
        Room room = Room.open("room-1", "alice");

        Room joined = room.join("bob");

        assertThat(joined.players()).containsExactly("alice", "bob");
        assertThat(joined.isFull()).isTrue();
        assertThat(room.players()).containsExactly("alice");
    }

    @Test
    @DisplayName("A room knows which players are in it")
    void roomShouldKnowItsPlayers() {
        Room room = Room.open("room-1", "alice");

        assertThat(room.has("alice")).isTrue();
        assertThat(room.has("bob")).isFalse();
    }

    @Test
    @DisplayName("A room without players is rejected")
    void roomWithoutOwnerShouldBeRejected() {
        assertThatThrownBy(() -> new Room("room-1", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("The memory store gives back the saved room")
    void memoryStoreShouldGiveBackSavedRoom() {
        RoomStore store = new MemoryRoomStore();
        Room room = Room.open("room-1", "alice");

        store.save(room);

        assertThat(store.load("room-1")).contains(room);
        assertThat(store.load("missing")).isEmpty();
    }
}