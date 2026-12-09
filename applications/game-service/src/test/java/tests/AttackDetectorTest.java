package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class AttackDetectorTest {

    private final AttackDetector startingPosition = new AttackDetector(Position.startingPosition());

    @Test
    @DisplayName("Square in front of the pawns is attacked diagonally by them")
    void squareShouldBeAttackedByPawnsDiagonally() {
        assertThat(startingPosition.isAttacked(Square.of("d3"), Color.White)).isTrue();
    }

    @Test
    @DisplayName("Square is attacked by a knight jump")
    void squareShouldBeAttackedByKnight() {
        assertThat(startingPosition.isAttacked(Square.of("f6"), Color.Black)).isTrue();
    }

    @Test
    @DisplayName("Square in the middle of the board is not attacked at the start")
    void middleSquareShouldNotBeAttackedAtStart() {
        assertThat(startingPosition.isAttacked(Square.of("e5"), Color.White)).isFalse();
    }

    @Test
    @DisplayName("Pawn does not attack the square straight ahead")
    void pawnShouldNotAttackStraightAhead() {
        AttackDetector detector = detectorFor(Map.of(
                Square.of("e4"), Piece.WhitePawn,
                Square.of("a1"), Piece.WhiteKing,
                Square.of("h8"), Piece.BlackKing));
        assertThat(detector.isAttacked(Square.of("e5"), Color.White)).isFalse();
    }

    @Test
    @DisplayName("Rook attacks along a clear line but not through a piece")
    void rookShouldAttackOnlyAlongClearLine() {
        AttackDetector detector = detectorFor(Map.of(
                Square.of("a4"), Piece.BlackRook,
                Square.of("d4"), Piece.WhiteKnight,
                Square.of("a8"), Piece.BlackKing,
                Square.of("h1"), Piece.WhiteKing));
        assertThat(detector.isAttacked(Square.of("c4"), Color.Black)).isTrue();
        assertThat(detector.isAttacked(Square.of("e4"), Color.Black)).isFalse();
    }

    @Test
    @DisplayName("Piece defended by its own side counts as attacked by that side")
    void defendedPieceShouldCountAsAttacked() {
        assertThat(startingPosition.isAttacked(Square.of("e2"), Color.White)).isTrue();
    }

    private AttackDetector detectorFor(Map<Square, Piece> pieces) {
        return new AttackDetector(new Position(new Board(pieces), State.initial()));
    }
}