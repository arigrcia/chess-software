package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.operations.NewRoomOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class NewRoomOperationTest {

    private final RoomStore store = new MemoryRoomStore();
    private final NewRoomOperation operation = new NewRoomOperation(store, name -> true);

    @Test
    @DisplayName("Opening a room answers 201 with its id")
    void openingRoomShouldAnswerCreatedWithId() {
        Response response = operation.execute(Map.of("player", "alice")::get);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body()).isNotBlank();
    }

    @Test
    @DisplayName("Opening a room saves it with its owner inside")
    void openingRoomShouldSaveItWithOwner() {
        Response response = operation.execute(Map.of("player", "alice")::get);

        assertThat(store.load(response.body())).map(Room::players).contains(List.of("alice"));
    }

    @Test
    @DisplayName("Opening a room without a player fails with MissingData")
    void openingRoomWithoutPlayerShouldFail() {
        assertThatThrownBy(() -> operation.execute(key -> null))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }
}