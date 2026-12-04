package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MoveOperationTest {

    private final GameStore store = new MemoryGameStore();
    private final MoveOperation operation = new MoveOperation(store);

    @Test
    @DisplayName("Playing a move answers 200 and saves it")
    void playingMoveShouldAnswerOkAndSaveIt() {
        store.save("game-1", "");

        Response response = operation.execute(Map.of("id", "game-1", "move", "e2e4")::get);

        assertThat(response.status()).isEqualTo(200);
        assertThat(store.load("game-1")).contains("e2e4");
    }

    @Test
    @DisplayName("Moves are saved in the order they are played")
    void movesShouldBeSavedInOrder() {
        store.save("game-1", "e2e4");

        operation.execute(Map.of("id", "game-1", "move", "e7e5")::get);

        assertThat(store.load("game-1")).contains("e2e4 e7e5");
    }

    @Test
    @DisplayName("Playing in an unknown game fails with GameNotFound")
    void playingInUnknownGameShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "missing", "move", "e2e4")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.GameNotFound);
    }

    @Test
    @DisplayName("Playing without a move fails with MissingData")
    void playingWithoutMoveShouldFail() {
        store.save("game-1", "");

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    @Test
    @DisplayName("An illegal move fails with InvalidMove and is not saved")
    void illegalMoveShouldFailAndNotBeSaved() {
        store.save("game-1", "");

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "e2e5")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.InvalidMove);
        assertThat(store.load("game-1")).contains("");
    }

    @Test
    @DisplayName("Moving an opponent piece fails with InvalidMove")
    void movingOpponentPieceShouldFail() {
        store.save("game-1", "");

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "e7e5")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.InvalidMove);
    }
}