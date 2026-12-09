package tests;

import com.google.gson.Gson;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.operations.GamePositionsOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.GsonViewSerializer;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class GamePositionsOperationTest {

    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";
    private final GameStore store = new MemoryGameStore();
    private final GamePositionsOperation operation = new GamePositionsOperation(store, new FenBoardSerializer(), new GsonViewSerializer());

    @Test
    @DisplayName("A new game has only its starting position")
    void newGameShouldHaveStartingPosition() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-09T13:30:00Z"));

        Response response = operation.execute(Map.of("id", "game-1")::get);

        assertThat(response.status()).isEqualTo(200);
        assertThat(positionsOf(response)).containsExactly(START);
    }

    @Test
    @DisplayName("Each move adds the position after it, in order")
    void eachMoveShouldAddPosition() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-09T13:30:00Z").play(Move.of("e2e4")).play(Move.of("e7e5")));

        String[] positions = positionsOf(operation.execute(Map.of("id", "game-1")::get));

        assertThat(positions).containsExactly(
                START,
                "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR",
                "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR");
    }

    @Test
    @DisplayName("Asking for an unknown game fails with GameNotFound")
    void unknownGameShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "missing")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.GameNotFound);
    }

    @Test
    @DisplayName("Asking without an id fails with MissingData")
    void missingIdShouldFail() {
        assertThatThrownBy(() -> operation.execute(key -> null))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    private String[] positionsOf(Response response) {
        return new Gson().fromJson(response.body(), String[].class);
    }
}