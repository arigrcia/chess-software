package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.LegalMoves;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class LegalMovesTest {

    @Test
    @DisplayName("Starting position has 20 legal moves")
    void startingPositionShouldHaveTwentyLegalMoves() {
        assertThat(new LegalMoves(Position.startingPosition()).all()).hasSize(20);
    }

    @Test
    @DisplayName("After the first move Black also has 20 legal moves")
    void blackShouldHaveTwentyLegalMovesAfterFirstMove() {
        Position position = Position.startingPosition().play(Move.of("e2", "e4"));

        assertThat(new LegalMoves(position).all())
                .hasSize(20)
                .contains(Move.of("e7", "e5"))
                .doesNotContain(Move.of("d2", "d4"));
    }

    @Test
    @DisplayName("Pinned piece has no legal moves but the king does")
    void pinnedPieceShouldHaveNoLegalMoves() {
        Position position = new Position(new Board(Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteBishop,
                Square.of("e8"), Piece.BlackRook,
                Square.of("a8"), Piece.BlackKing)), State.initial());

        assertThat(new LegalMoves(position).all())
                .noneMatch(move -> move.from().equals(Square.of("e2")))
                .contains(Move.of("e1", "d1"));
    }
}