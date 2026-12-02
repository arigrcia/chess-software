package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class PositionTest {

    @Test
    @DisplayName("Starting position has the full board, White to move and all castling rights")
    void startingPositionShouldBeWhiteToMoveWithAllCastlingRights() {
        Position position = Position.startingPosition();

        assertThat(position.board().pieces()).hasSize(32);
        assertThat(position.state().side()).isEqualTo(Color.White);
        assertThat(position.state().castlingRights()).containsExactlyInAnyOrder(CastlingRight.values());
    }

    @Test
    @DisplayName("Castling rights cannot be modified from outside")
    void castlingRightsShouldBeUnmodifiable() {
        Set<CastlingRight> source = EnumSet.of(CastlingRight.WHITE_KING_SIDE);
        State state = new State(Color.White, source);

        source.add(CastlingRight.BLACK_KING_SIDE);

        assertThat(state.castlingRights()).containsExactly(CastlingRight.WHITE_KING_SIDE);
        assertThatThrownBy(() -> state.castlingRights().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Creates a move from two squares in notation")
    void shouldCreateMoveFromNotation() {
        Move move = Move.of("e2", "e4");

        assertThat(move.from().value()).isEqualTo("e2");
        assertThat(move.to().value()).isEqualTo("e4");
        assertThat(move).hasToString("e2e4");
    }

    @Test
    @DisplayName("Move must change square")
    void moveShouldChangeSquare() {
        assertThatThrownBy(() -> Move.of("e2", "e2")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Playing a move takes the piece to the destination")
    void playingMoveShouldMovePieceToDestination() {
        Position next = Position.startingPosition().play(Move.of("e2", "e4"));

        assertThat(next.board().pieceAt(Square.of("e4"))).contains(Piece.WhitePawn);
        assertThat(next.board().pieceAt(Square.of("e2"))).isEmpty();
    }

    @Test
    @DisplayName("Playing a move does not change the original position")
    void playingMoveShouldNotChangeOriginalPosition() {
        Position original = Position.startingPosition();

        original.play(Move.of("e2", "e4"));

        assertThat(original.board().pieceAt(Square.of("e2"))).contains(Piece.WhitePawn);
        assertThat(original.board().pieceAt(Square.of("e4"))).isEmpty();
    }

    @Test
    @DisplayName("Capturing replaces the piece at the destination")
    void capturingShouldReplacePieceAtDestination() {
        Position next = Position.startingPosition().play(Move.of("d1", "d7"));

        assertThat(next.board().pieceAt(Square.of("d7"))).contains(Piece.WhiteQueen);
        assertThat(next.board().pieces()).hasSize(31);
    }

    @Test
    @DisplayName("Playing a move gives the turn to the other side")
    void playingMoveShouldSwitchTurn() {
        Position next = Position.startingPosition().play(Move.of("e2", "e4"));

        assertThat(next.state().side()).isEqualTo(Color.Black);
    }
}