package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameStatus;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class GameStatusTest {

    @Test
    @DisplayName("Game is in progress at the start")
    void gameShouldBeInProgressAtStart() {
        assertThat(GameStatus.of(Position.startingPosition())).isEqualTo(GameStatus.InProgress);
    }

    @Test
    @DisplayName("Fool's mate is checkmate")
    void foolsMateShouldBeCheckmate() {
        Position position = Position.startingPosition()
                .play(Move.of("f2", "f3"))
                .play(Move.of("e7", "e5"))
                .play(Move.of("g2", "g4"))
                .play(Move.of("d8", "h4"));

        assertThat(GameStatus.of(position)).isEqualTo(GameStatus.Checkmate);
    }

    @Test
    @DisplayName("Game is still in progress when the king can escape the check")
    void gameShouldBeInProgressWhenKingCanEscape() {
        Position position = Position.startingPosition()
                .play(Move.of("e2", "e4"))
                .play(Move.of("f7", "f6"))
                .play(Move.of("d1", "h5"));

        assertThat(GameStatus.of(position)).isEqualTo(GameStatus.InProgress);
    }

    @Test
    @DisplayName("King with no legal moves and not in check is stalemate")
    void kingWithNoMovesAndNotInCheckShouldBeStalemate() {
        Position position = new Position(new Board(Map.of(
                Square.of("a8"), Piece.BlackKing,
                Square.of("c7"), Piece.WhiteQueen,
                Square.of("c6"), Piece.WhiteKing)), new State(Color.Black, Set.of()));

        assertThat(GameStatus.of(position)).isEqualTo(GameStatus.Stalemate);
    }
}