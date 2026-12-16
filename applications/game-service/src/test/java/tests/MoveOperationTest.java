package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MoveOperationTest {

    private final GameStore store = new MemoryGameStore();
    private final MoveOperation operation = new MoveOperation(store);
    private final GameRecord newGame = GameRecord.start("game-1", "alice", "bob", "2026-12-04T19:00:00Z");

    @Test
    @DisplayName("Playing a move answers 200 and saves it")
    void playingMoveShouldAnswerOkAndSaveIt() {
        store.save(newGame);

        Response response = operation.execute(Map.of("id", "game-1", "move", "e2e4", "player", "alice")::get);

        assertThat(response.status()).isEqualTo(200);
        assertThat(store.load("game-1")).map(GameRecord::moves).contains(List.of("e2e4"));
    }

    @Test
    @DisplayName("Moves are saved in the order they are played")
    void movesShouldBeSavedInOrder() {
        store.save(newGame.play(Move.of("e2e4")));

        operation.execute(Map.of("id", "game-1", "move", "e7e5", "player", "bob")::get);

        assertThat(store.load("game-1")).map(GameRecord::moves).contains(List.of("e2e4", "e7e5"));
    }

    @Test
    @DisplayName("Playing in an unknown game fails with GameNotFound")
    void playingInUnknownGameShouldFail() {
        assertThatThrownBy(() -> operation.execute(Map.of("id", "missing", "move", "e2e4", "player", "alice")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.GameNotFound);
    }

    @Test
    @DisplayName("Playing without a move fails with MissingData")
    void playingWithoutMoveShouldFail() {
        store.save(newGame);

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    @Test
    @DisplayName("An illegal move fails with InvalidMove and is not saved")
    void illegalMoveShouldFailAndNotBeSaved() {
        store.save(newGame);

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "e2e5", "player", "alice")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.InvalidMove);
        assertThat(store.load("game-1")).map(GameRecord::moves).contains(List.of());
    }

    @Test
    @DisplayName("Moving an opponent piece fails with InvalidMove")
    void movingOpponentPieceShouldFail() {
        store.save(newGame);

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "e7e5", "player", "alice")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.InvalidMove);
    }

    @Test
    @DisplayName("An illegal move is reported as origin -> destination")
    void illegalMoveShouldBeReportedWithArrow() {
        store.save(newGame);

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "c2d3", "player", "alice")::get))
                .hasMessage("Illegal move c2 -> d3");
    }

    @Test
    @DisplayName("A player cannot move when it is the rival's turn")
    void playerShouldNotMoveInRivalTurn() {
        store.save(newGame);

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "e2e4", "player", "bob")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.NotYourTurn);
        assertThat(store.load("game-1")).map(GameRecord::moves).contains(List.of());
    }

    @Test
    @DisplayName("Playing without saying who plays fails with MissingData")
    void playingWithoutPlayerShouldFail() {
        store.save(newGame);

        assertThatThrownBy(() -> operation.execute(Map.of("id", "game-1", "move", "e2e4")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }
}