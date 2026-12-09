package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.operations.LegalMovesOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class LegalMovesOperationTest {

    private final GameStore store = new MemoryGameStore();
    private final LegalMovesOperation operation = new LegalMovesOperation(store);

    @Test
    @DisplayName("A pawn on its starting square can advance one or two squares")
    void pawnShouldAdvanceOneOrTwoSquares() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-08T16:30:00Z"));

        Response response = operation.execute(Map.of("id", "game-1", "from", "e2")::get);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("e3 e4");
    }

    @Test
    @DisplayName("A knight can jump over the pieces in front of it")
    void knightShouldJump() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-08T16:30:00Z"));

        Response response = operation.execute(Map.of("id", "game-1", "from", "g1")::get);

        assertThat(response.body()).isEqualTo("f3 h3");
    }

    @Test
    @DisplayName("A piece whose side is not on turn has no legal destinations")
    void pieceOutOfTurnShouldHaveNoDestinations() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-08T16:30:00Z"));

        Response response = operation.execute(Map.of("id", "game-1", "from", "e7")::get);

        assertThat(response.body()).isEmpty();
    }

    @Test
    @DisplayName("The destinations depend on the moves already played")
    void destinationsShouldDependOnPlayedMoves() {
        store.save(GameRecord.start("game-1", "alice", "bob", "2026-12-08T16:30:00Z").play(Move.of("e2e4")).play(Move.of("e7e5")));

        Response response = operation.execute(Map.of("id", "game-1", "from", "f1")::get);

        assertThat(response.body()).isEqualTo("e2 d3 c4 b5 a6");
    }

    @Test
    @DisplayName("Asking for an unknown game fails with GameNotFound")
    void unknownGameShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-2", "from", "e2")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.GameNotFound);
    }

    @Test
    @DisplayName("Asking without an origin square fails with MissingData")
    void missingOriginShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }
}