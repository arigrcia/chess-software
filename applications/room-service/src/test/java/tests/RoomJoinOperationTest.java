package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.operations.RoomJoinOperation;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RoomJoinOperationTest {

    private final RoomStore store = new MemoryRoomStore();
    private final RoomJoinOperation operation = new RoomJoinOperation(store, name -> true);

    @Test
    @DisplayName("Joining a room answers 200 and saves the new player")
    void joiningRoomShouldAnswerOkAndSavePlayer() {
        store.save(Room.open("room-1", "alice"));

        Response response = operation.execute(Map.of("id", "room-1", "player", "bob")::get);

        assertThat(response.status()).isEqualTo(200);
        assertThat(store.load("room-1")).map(Room::players).contains(List.of("alice", "bob"));
    }

    @Test
    @DisplayName("Joining an unknown room fails with RoomNotFound")
    void joiningUnknownRoomShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "missing", "player", "bob")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.RoomNotFound);
    }

    @Test
    @DisplayName("Joining without a player fails with MissingData")
    void joiningWithoutPlayerShouldFail() {
        store.save(Room.open("room-1", "alice"));

        assertThatThrownBy(() -> operation.execute(Map.of("id", "room-1")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    @Test
    @DisplayName("A third player cannot join a full room")
    void thirdPlayerShouldNotJoinFullRoom() {
        store.save(Room.open("room-1", "alice").join("bob"));

        assertThatThrownBy(() -> operation.execute(Map.of("id", "room-1", "player", "carol")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.RoomFull);
        assertThat(store.load("room-1")).map(Room::players).contains(List.of("alice", "bob"));
    }

    @Test
    @DisplayName("A player cannot join the room they already are in")
    void playerShouldNotJoinOwnRoom() {
        store.save(Room.open("room-1", "alice"));

        assertThatThrownBy(() -> operation.execute(Map.of("id", "room-1", "player", "alice")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.AlreadyInRoom);
        assertThat(store.load("room-1")).map(Room::players).contains(List.of("alice"));
    }
}