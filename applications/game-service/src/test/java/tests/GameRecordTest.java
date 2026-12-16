package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.GameStatus;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Color;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class GameRecordTest {

    private final GameRecord newGame = GameRecord.start("game-1", "alice", "bob", "2026-12-04T19:00:00Z");

    @Test
    @DisplayName("A new game record has its players, no moves and is in progress")
    void newRecordShouldHavePlayersAndNoMoves() {
        assertThat(newGame.white()).isEqualTo("alice");
        assertThat(newGame.black()).isEqualTo("bob");
        assertThat(newGame.moves()).isEmpty();
        assertThat(newGame.status()).isEqualTo(GameStatus.InProgress);
    }

    @Test
    @DisplayName("Playing returns a new record and leaves the old one unchanged")
    void playingShouldReturnNewRecord() {
        GameRecord next = newGame.play(Move.of("e2e4"));

        assertThat(next.moves()).containsExactly("e2e4");
        assertThat(newGame.moves()).isEmpty();
    }

    @Test
    @DisplayName("The game is rebuilt from the saved moves")
    void gameShouldBeRebuiltFromMoves() {
        GameRecord record = newGame.play(Move.of("e2e4")).play(Move.of("e7e5"));

        assertThat(record.game().current().sideToMove()).isEqualTo(Color.White);
        assertThat(record.game().positions()).hasSize(3);
    }

    @Test
    @DisplayName("The status is updated after a checkmate")
    void statusShouldBeCheckmateAfterFoolsMate() {
        GameRecord record = List.of("f2f3", "e7e5", "g2g4", "d8h4").stream()
                .map(Move::of)
                .reduce(newGame, GameRecord::play, (previous, next) -> next);

        assertThat(record.status()).isEqualTo(GameStatus.Checkmate);
    }

    @Test
    @DisplayName("A record without players is rejected")
    void recordWithoutPlayersShouldBeRejected() {
        assertThatThrownBy(() -> GameRecord.start("game-1", null, "bob", "2026-12-04T19:00:00Z"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("The player to move changes after every move")
    void playerToMoveShouldAlternate() {
        assertThat(newGame.playerToMove()).isEqualTo("alice");
        assertThat(newGame.play(Move.of("e2e4")).playerToMove()).isEqualTo("bob");
    }
}