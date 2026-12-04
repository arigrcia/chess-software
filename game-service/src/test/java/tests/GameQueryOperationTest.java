package tests;

import com.google.gson.Gson;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.operations.GameQueryOperation;
import software.ulpgc.chess.architecture.operations.GameView;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.GsonViewSerializer;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class GameQueryOperationTest {

    private final GameStore store = new MemoryGameStore();
    private final GameQueryOperation operation = new GameQueryOperation(store, new FenBoardSerializer(), new GsonViewSerializer());

    @Test
    @DisplayName("Querying an existing game answers 200 with its moves")
    void queryingExistingGameShouldAnswerOkWithMoves() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-04T19:00:00Z").play(Move.of("e2e4")));

        Response response = operation.execute(Map.of("id", "game-1")::get);

        assertThat(response.status()).isEqualTo(200);
        assertThat(viewOf(response).moves()).containsExactly("e2e4");
    }

    @Test
    @DisplayName("Querying an unknown game fails with GameNotFound")
    void queryingUnknownGameShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "missing")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.GameNotFound);
    }

    @Test
    @DisplayName("Querying without an id fails with MissingData")
    void queryingWithoutIdShouldFail() {
        assertThatThrownBy(() -> operation.execute(key -> null))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    private GameView viewOf(Response response) {
        return new Gson().fromJson(response.body(), GameView.class);
    }
}