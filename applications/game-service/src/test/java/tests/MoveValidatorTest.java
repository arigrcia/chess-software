package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import static org.assertj.core.api.Assertions.assertThat;

public class MoveValidatorTest {

    private final MoveValidator validator = new MoveValidator(Position.startingPosition());

    @Test
    @DisplayName("Move that passes all rules is valid")
    void moveThatPassesAllRulesShouldBeValid() {
        assertThat(validator.isValid(Move.of("e2", "e4"))).isTrue();
    }

    @Test
    @DisplayName("Move from an empty square is not valid")
    void moveFromEmptySquareShouldNotBeValid() {
        assertThat(validator.isValid(Move.of("e4", "e5"))).isFalse();
    }

    @Test
    @DisplayName("Black piece cannot be moved on White's turn")
    void opponentPieceShouldNotBeMovable() {
        assertThat(validator.isValid(Move.of("e7", "e5"))).isFalse();
    }

    @Test
    @DisplayName("Own piece cannot be captured")
    void ownPieceShouldNotBeCaptured() {
        assertThat(validator.isValid(Move.of("a1", "a2"))).isFalse();
    }

    @Test
    @DisplayName("Rook cannot jump over other pieces")
    void rookShouldNotJumpOverPieces() {
        assertThat(validator.isValid(Move.of("a1", "a3"))).isFalse();
    }

    @Test
    @DisplayName("Bishop cannot jump over other pieces")
    void bishopShouldNotJumpOverPieces() {
        assertThat(validator.isValid(Move.of("c1", "e3"))).isFalse();
    }

    @Test
    @DisplayName("Queen cannot jump over other pieces")
    void queenShouldNotJumpOverPieces() {
        assertThat(validator.isValid(Move.of("d1", "d3"))).isFalse();
    }
}