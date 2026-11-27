package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.KingMovementRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class KingMovementRuleTest {

    private final Board onlyKings = new Board(Map.of(
            Square.of("e4"), Piece.WhiteKing,
            Square.of("e8"), Piece.BlackKing
    ));
    private final Rule rule = new KingMovementRule(new Position(onlyKings, State.initial()));

    @Test
    @DisplayName("El rey puede moverse una casilla en vertical")
    void kingShouldMoveOneSquareVertically() {
        assertThat(rule.check(Move.of("e4", "e5"))).isTrue();
    }

    @Test
    @DisplayName("El rey puede moverse una casilla en horizontal")
    void kingShouldMoveOneSquareHorizontally() {
        assertThat(rule.check(Move.of("e4", "d4"))).isTrue();
    }

    @Test
    @DisplayName("El rey puede moverse una casilla en diagonal")
    void kingShouldMoveOneSquareDiagonally() {
        assertThat(rule.check(Move.of("e4", "f3"))).isTrue();
    }

    @Test
    @DisplayName("El rey no puede moverse dos casillas")
    void kingShouldNotMoveTwoSquares() {
        assertThat(rule.check(Move.of("e4", "e6"))).isFalse();
    }

    @Test
    @DisplayName("El rey no puede saltar como un caballo")
    void kingShouldNotJumpLikeAKnight() {
        assertThat(rule.check(Move.of("e4", "f6"))).isFalse();
    }
}