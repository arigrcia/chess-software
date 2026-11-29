package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.QueenMovementRule;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class QueenMovementRuleTest {

    private final Board lonelyQueen = new Board(Map.of(
            Square.of("d4"), Piece.WhiteQueen,
            Square.of("e1"), Piece.WhiteKing,
            Square.of("e8"), Piece.BlackKing
    ));
    private final Rule rule = new QueenMovementRule(new Position(lonelyQueen, State.initial()));

    @Test
    @DisplayName("La dama puede moverse en línea recta")
    void queenShouldMoveStraight() {
        assertThat(rule.check(Move.of("d4", "d8"))).isTrue();
    }

    @Test
    @DisplayName("La dama puede moverse en diagonal")
    void queenShouldMoveDiagonally() {
        assertThat(rule.check(Move.of("d4", "g7"))).isTrue();
    }

    @Test
    @DisplayName("La dama no puede saltar como un caballo")
    void queenShouldNotJumpLikeAKnight() {
        assertThat(rule.check(Move.of("d4", "e6"))).isFalse();
    }
}