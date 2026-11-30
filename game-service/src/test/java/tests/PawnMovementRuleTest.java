package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.PawnMovementRule;
import software.ulpgc.chess.architecture.domain.Rule;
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
    @DisplayName("El peón blanco puede avanzar una casilla")
    void whitePawnShouldMoveOneSquareForward() {
        assertThat(rule.check(Move.of("e2", "e3"))).isTrue();
    }

    @Test
    @DisplayName("El peón blanco puede avanzar dos casillas desde su fila inicial")
    void whitePawnShouldMoveTwoSquaresFromStartingRank() {
        assertThat(rule.check(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("El peón negro avanza hacia abajo del tablero")
    void blackPawnShouldMoveDownTheBoard() {
        assertThat(rule.check(Move.of("e7", "e5"))).isTrue();
    }

    @Test
    @DisplayName("El peón no puede avanzar tres casillas")
    void pawnShouldNotMoveThreeSquares() {
        assertThat(rule.check(Move.of("e2", "e5"))).isFalse();
    }

    @Test
    @DisplayName("El peón no puede moverse en diagonal a una casilla vacía")
    void pawnShouldNotMoveDiagonallyToEmptySquare() {
        assertThat(rule.check(Move.of("e2", "d3"))).isFalse();
    }

    @Test
    @DisplayName("El peón no puede retroceder")
    void pawnShouldNotMoveBackwards() {
        Board board = Board.startingPosition().next(Square.of("e2"), Square.of("e4"));
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e4", "e3"))).isFalse();
    }

    @Test
    @DisplayName("El peón no puede avanzar dos casillas fuera de su fila inicial")
    void pawnShouldNotMoveTwoSquaresOutsideStartingRank() {
        Board board = Board.startingPosition().next(Square.of("e2"), Square.of("e3"));
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e3", "e5"))).isFalse();
    }

    @Test
    @DisplayName("La regla no afecta a las piezas que no son peones")
    void ruleShouldIgnoreOtherPieces() {
        assertThat(rule.check(Move.of("g1", "f3"))).isTrue();
    }

    @Test
    @DisplayName("El peón no puede avanzar dos casillas si hay una pieza delante")
    void pawnShouldNotJumpOverPieceInDoubleStep() {
        Board board = Board.startingPosition().with(Square.of("e3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e2", "e4"))).isFalse();
    }

    @Test
    @DisplayName("El peón no puede capturar hacia delante")
    void pawnShouldNotCaptureForward() {
        Board board = Board.startingPosition().with(Square.of("e3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e2", "e3"))).isFalse();
    }

    @Test
    @DisplayName("El peón blanco puede capturar en diagonal hacia delante")
    void whitePawnShouldCaptureDiagonally() {
        Board board = Board.startingPosition().with(Square.of("d3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e2", "d3"))).isTrue();
    }

    @Test
    @DisplayName("El peón negro puede capturar en diagonal hacia abajo del tablero")
    void blackPawnShouldCaptureDiagonallyDownTheBoard() {
        Board board = Board.startingPosition().with(Square.of("f6"), Piece.WhiteKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e7", "f6"))).isTrue();
    }

    @Test
    @DisplayName("El peón no puede capturar en diagonal hacia atrás")
    void pawnShouldNotCaptureDiagonallyBackwards() {
        Board board = Board.startingPosition()
                .next(Square.of("e2"), Square.of("e4"))
                .with(Square.of("d3"), Piece.BlackKnight);
        Rule rule = new PawnMovementRule(new Position(board, State.initial()));
        assertThat(rule.check(Move.of("e4", "d3"))).isFalse();
    }
}