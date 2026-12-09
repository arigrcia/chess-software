package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.PawnMovementRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.assertj.core.api.Assertions.assertThat;

public class PawnMovementRuleTest {

    private final Rule rule = new PawnMovementRule(Position.startingPosition());

    @Test
    @DisplayName("White pawn can move one square forward")
    void whitePawnShouldMoveOneSquareForward() {
        assertThat(rule.check(Move.of("e2", "e3"))).isTrue();
    }

    @Test
    @DisplayName("White pawn can move two squares from its starting rank")
    void whitePawnShouldMoveTwoSquaresFromStartingRank() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("Black pawn moves down the board")
    void blackPawnShouldMoveDownTheBoard() {
        assertThat(rule.check(Move.of("e7", "e5"))).isTrue();
    }

    @Test
    @DisplayName("Pawn cannot move three squares")
    void pawnShouldNotMoveThreeSquares() {
        assertThat(rule.check(Move.of("e2", "e5"))).isFalse();
    }

    @Test
    @DisplayName("Pawn cannot move diagonally to an empty square")
    void pawnShouldNotMoveDiagonallyToEmptySquare() {
        assertThat(rule.check(Move.of("e2", "d3"))).isFalse();
    }

    @Test
    @DisplayName("Pawn cannot move backwards")
    void pawnShouldNotMoveBackwards() {
        Board board = Board.startingPosition().next(Square.of("e2"), Square.of("e4"));
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e4", "e3"))).isFalse();
    }

    @Test
    @DisplayName("Pawn cannot move two squares outside its starting rank")
    void pawnShouldNotMoveTwoSquaresOutsideStartingRank() {
        Board board = Board.startingPosition().next(Square.of("e2"), Square.of("e3"));
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e3", "e5"))).isFalse();
    }

    @Test
    @DisplayName("Rule ignores pieces that are not pawns")
    void ruleShouldIgnoreOtherPieces() {
        assertThat(rule.check(Move.of("g1", "f3"))).isTrue();
    }

    @Test
    @DisplayName("Pawn cannot move two squares when a piece is in front")
    void pawnShouldNotJumpOverPieceInDoubleStep() {
        Board board = Board.startingPosition().with(Square.of("e3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e2", "e4"))).isFalse();
    }

    @Test
    @DisplayName("Pawn cannot capture straight ahead")
    void pawnShouldNotCaptureForward() {
        Board board = Board.startingPosition().with(Square.of("e3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e2", "e3"))).isFalse();
    }

    @Test
    @DisplayName("White pawn can capture diagonally forward")
    void whitePawnShouldCaptureDiagonally() {
        Board board = Board.startingPosition().with(Square.of("d3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e2", "d3"))).isTrue();
    }

    @Test
    @DisplayName("Black pawn can capture diagonally down the board")
    void blackPawnShouldCaptureDiagonallyDownTheBoard() {
        Board board = Board.startingPosition().with(Square.of("f6"), Piece.WhiteKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e7", "f6"))).isTrue();
    }

    @Test
    @DisplayName("Pawn cannot capture diagonally backwards")
    void pawnShouldNotCaptureDiagonallyBackwards() {
        Board board = Board.startingPosition()
                .next(Square.of("e2"), Square.of("e4"))
                .with(Square.of("d3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e4", "d3"))).isFalse();
    }
}