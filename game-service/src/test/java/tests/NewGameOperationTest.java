package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.operations.NewGameOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import static org.assertj.core.api.Assertions.assertThat;

public class NewGameOperationTest {

    private final GameStore store = new MemoryGameStore();
    private final NewGameOperation operation = new NewGameOperation(store);

    @Test
    @DisplayName("Creating a game answers 201 with its id")
    void creatingGameShouldAnswerCreatedWithId() {
        Response response = operation.execute(key -> null);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body()).isNotBlank();
    }

    @Test
    @DisplayName("Creating a game saves it in the store without moves")
    void creatingGameShouldSaveItWithoutMoves() {
        Response response = operation.execute(key -> null);

        assertThat(store.load(response.body())).contains("");
    }

    @Test
    @DisplayName("Each new game gets a different id")
    void eachNewGameShouldGetDifferentId() {
        Response first = operation.execute(key -> null);
        Response second = operation.execute(key -> null);

        assertThat(first.body()).isNotEqualTo(second.body());
    }
}