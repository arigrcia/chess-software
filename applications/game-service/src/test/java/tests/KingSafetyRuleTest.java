package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class KingSafetyRuleTest {

    private final Rule rule = ruleFor(Map.of(
            Square.of("e1"), Piece.WhiteKing,
            Square.of("a2"), Piece.BlackRook,
            Square.of("h8"), Piece.BlackKing,
            Square.of("g1"), Piece.WhiteKnight));

    @Test
    @DisplayName("King can move to a square that is not attacked")
    void kingShouldMoveToSafeSquare() {
        assertThat(rule.check(Move.of("e1", "f1"))).isTrue();
    }

    @Test
    @DisplayName("King cannot move to an attacked square")
    void kingShouldNotMoveToAttackedSquare() {
        assertThat(rule.check(Move.of("e1", "d2"))).isFalse();
    }

    @Test
    @DisplayName("King cannot step back along the line of the attacking piece")
    void kingShouldNotStepBackAlongAttackLine() {
        Rule rule = ruleFor(Map.of(
                Square.of("e4"), Piece.WhiteKing,
                Square.of("e8"), Piece.BlackRook,
                Square.of("a8"), Piece.BlackKing));
        assertThat(rule.check(Move.of("e4", "e3"))).isFalse();
    }

    @Test
    @DisplayName("Other pieces can move when the king stays safe")
    void safeMoveOfOtherPieceShouldBeAllowed() {
        assertThat(rule.check(Move.of("g1", "f3"))).isTrue();
    }

    @Test
    @DisplayName("Pinned piece cannot move away and expose its king")
    void pinnedPieceShouldNotExposeKing() {
        Rule rule = ruleFor(Map.of(
                Square.of("e1"), Piece.WhiteKing,
                Square.of("e2"), Piece.WhiteBishop,
                Square.of("e8"), Piece.BlackRook,
                Square.of("a8"), Piece.BlackKing));
        assertThat(rule.check(Move.of("e2", "d3"))).isFalse();
    }

    private Rule ruleFor(Map<Square, Piece> pieces) {
        return new KingSafetyRule(new Position(new Board(pieces), State.initial()));
    }
}