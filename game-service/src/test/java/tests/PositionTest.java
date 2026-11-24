package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Color;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class PositionTest {

    @Test
    @DisplayName("La posición inicial debe tener el tablero completo, turno de blancas y todos los enroques")
    void startingPositionShouldBeWhiteToMoveWithAllCastlingRights() {
        Position position = Position.startingPosition();

        assertThat(position.board().pieces()).hasSize(32);
        assertThat(position.state().side()).isEqualTo(Color.White);
        assertThat(position.state().castlingRights()).containsExactlyInAnyOrder(CastlingRight.values());
    }

    @Test
    @DisplayName("Los derechos de enroque no se deben poder modificar desde fuera")
    void castlingRightsShouldBeUnmodifiable() {
        Set<CastlingRight> source = EnumSet.of(CastlingRight.WHITE_KING_SIDE);
        State state = new State(Color.White, source);

        source.add(CastlingRight.BLACK_KING_SIDE);

        assertThat(state.castlingRights()).containsExactly(CastlingRight.WHITE_KING_SIDE);
        assertThatThrownBy(() -> state.castlingRights().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Debe crear un movimiento a partir de dos casillas en notación")
    void shouldCreateMoveFromNotation() {
        Move move = Move.of("e2", "e4");

        assertThat(move.from().value()).isEqualTo("e2");
        assertThat(move.to().value()).isEqualTo("e4");
        assertThat(move).hasToString("e2e4");
    }

    @Test
    @DisplayName("Un movimiento debe cambiar de casilla")
    void moveShouldChangeSquare() {
        assertThatThrownBy(() -> Move.of("e2", "e2")).isInstanceOf(IllegalArgumentException.class);
    }
}