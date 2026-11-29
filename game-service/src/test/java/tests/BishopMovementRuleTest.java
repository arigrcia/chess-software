package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.BishopMovementRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class BishopMovementRuleTest {

    private final Board lonelyBishop = new Board(Map.of(
            Square.of("d4"), Piece.WhiteBishop,
            Square.of("e1"), Piece.WhiteKing,
            Square.of("e8"), Piece.BlackKing
    ));
    private final Rule rule = new BishopMovementRule(new Position(lonelyBishop, State.initial()));

    @Test
    @DisplayName("El alfil puede moverse en diagonal hacia delante")
    void bishopShouldMoveDiagonallyForward() {
        assertThat(rule.check(Move.of("d4", "g7"))).isTrue();
    }

    @Test
    @DisplayName("El alfil puede moverse en diagonal hacia atrás")
    void bishopShouldMoveDiagonallyBackward() {
        assertThat(rule.check(Move.of("d4", "a1"))).isTrue();
    }

    @Test
    @DisplayName("El alfil no puede moverse en línea recta")
    void bishopShouldNotMoveStraight() {
        assertThat(rule.check(Move.of("d4", "d6"))).isFalse();
    }
}