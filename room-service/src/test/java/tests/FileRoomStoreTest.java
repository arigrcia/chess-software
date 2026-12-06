package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.infrastructure.adapters.FileRoomStore;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileRoomStoreTest {

    @TempDir
    Path folder;

    @Test
    @DisplayName("A full room survives a restart of the store")
    void fullRoomShouldSurviveRestart() {
        Room room = Room.open("room-1", "alice").join("bob");
        new FileRoomStore(folder.resolve("rooms")).save(room);

        RoomStore restarted = new FileRoomStore(folder.resolve("rooms"));

        assertThat(restarted.load("room-1")).contains(room);
    }

    @Test
    @DisplayName("Saving again replaces the stored room")
    void savingAgainShouldReplaceRoom() {
        RoomStore store = new FileRoomStore(folder);
        Room room = Room.open("room-1", "alice");
        store.save(room);

        store.save(room.join("bob"));

        assertThat(store.load("room-1").orElseThrow().players()).containsExactly("alice", "bob");
    }

    @Test
    @DisplayName("Loading an unknown room gives nothing")
    void unknownRoomShouldBeEmpty() {
        assertThat(new FileRoomStore(folder).load("missing")).isEmpty();
    }
}