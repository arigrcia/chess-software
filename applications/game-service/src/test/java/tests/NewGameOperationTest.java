package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.operations.NewGameOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class NewGameOperationTest {

    private final GameStore store = new MemoryGameStore();
    private final NewGameOperation operation = new NewGameOperation(store);
    private final Operation.Input players = Map.of("white", "alice", "black", "bob")::get;

    @Test
    @DisplayName("Creating a game answers 201 with its id")
    void creatingGameShouldAnswerCreatedWithId() {
        Response response = operation.execute(players);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body()).isNotBlank();
    }

    @Test
    @DisplayName("Creating a game saves it in the store without moves")
    void creatingGameShouldSaveItWithoutMoves() {
        Response response = operation.execute(players);

        assertThat(store.load(response.body())).map(GameRecord::moves).contains(List.of());
    }

    @Test
    @DisplayName("Each new game gets a different id")
    void eachNewGameShouldGetDifferentId() {
        Response first = operation.execute(players);
        Response second = operation.execute(players);

        assertThat(first.body()).isNotEqualTo(second.body());
    }

    @Test
    @DisplayName("A game can be created with the id of its room")
    void gameShouldUseGivenId() {
        Response response = operation.execute(Map.of("id", "room-1", "white", "alice", "black", "bob")::get);

        assertThat(response.body()).isEqualTo("room-1");
        assertThat(store.load("room-1")).isPresent();
    }

    @Test
    @DisplayName("Creating a game saves both players")
    void creatingGameShouldSavePlayers() {
        Response response = operation.execute(players);

        assertThat(store.load(response.body()))
                .hasValueSatisfying(game -> {
                    assertThat(game.white()).isEqualTo("alice");
                    assertThat(game.black()).isEqualTo("bob");
                });
    }

    @Test
    @DisplayName("Creating a game without a player fails with MissingData")
    void creatingGameWithoutPlayerShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("white", "alice")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    @Test
    @DisplayName("Creating a game with an existing id fails and keeps the existing game")
    void creatingGameWithExistingIdShouldFail() {
        Operation.Input room = Map.of("id", "room-1", "white", "alice", "black", "bob")::get;
        operation.execute(room);
        store.save(store.load("room-1").orElseThrow().play(Move.of("e2e4")));

        assertThatThrownBy(() -> operation.execute(room)).isInstanceOf(DomainException.class);
        assertThat(store.load("room-1")).map(GameRecord::moves).contains(List.of("e2e4"));
    }
}