package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.RookMovementRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class RookMovementRuleTest {

    private final Board lonelyRook = new Board(Map.of(
            Square.of("d4"), Piece.WhiteRook,
            Square.of("e1"), Piece.WhiteKing,
            Square.of("e8"), Piece.BlackKing
    ));
    private final Rule rule = new RookMovementRule(new Position(lonelyRook, State.initial()));

    @Test
    @DisplayName("La torre puede moverse en vertical")
    void rookShouldMoveVertically() {
        assertThat(rule.check(Move.of("d4", "d8"))).isTrue();
    }

    @Test
    @DisplayName("La torre puede moverse en horizontal")
    void rookShouldMoveHorizontally() {
        assertThat(rule.check(Move.of("d4", "a4"))).isTrue();
    }

    @Test
    @DisplayName("La torre no puede moverse en diagonal")
    void rookShouldNotMoveDiagonally() {
        assertThat(rule.check(Move.of("d4", "f6"))).isFalse();
    }
}