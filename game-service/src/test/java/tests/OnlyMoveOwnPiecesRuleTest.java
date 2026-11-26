package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.OnlyMoveOwnPiecesRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class OnlyMoveOwnPiecesRuleTest {

    private final Rule blackToMove = new OnlyMoveOwnPiecesRule(
            new Position(Board.startingPosition(), new State(Color.Black, Set.of())));

    @Test
    @DisplayName("En el turno de las negras se puede mover una pieza negra")
    void blackPieceShouldBeMovableOnBlackTurn() {
        assertThat(blackToMove.check(Move.of("e7", "e5"))).isTrue();
    }

    @Test
    @DisplayName("En el turno de las negras no se puede mover una pieza blanca")
    void whitePieceShouldNotBeMovableOnBlackTurn() {
        assertThat(blackToMove.check(Move.of("e2", "e4"))).isFalse();
    }

    @Test
    @DisplayName("Desde una casilla vacía no hay pieza propia que mover")
    void emptySquareShouldHaveNoOwnPieceToMove() {
        assertThat(blackToMove.check(Move.of("e4", "e5"))).isFalse();
    }
}