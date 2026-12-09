package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class GameTest {

    @Test
    @DisplayName("New game starts with only the starting position")
    void newGameShouldHaveOnlyStartingPosition() {
        assertThat(Game.start()).containsExactly(Position.startingPosition());
    }

    @Test
    @DisplayName("Iterating a game goes through its positions in order")
    void iteratingShouldGoThroughPositionsInOrder() {
        Game game = Game.start().play(Move.of("e2", "e4")).play(Move.of("e7", "e5"));

        List<Color> turns = new ArrayList<>();
        game.forEach(position -> turns.add(position.sideToMove()));

        assertThat(turns).containsExactly(Color.White, Color.Black, Color.White);
        assertThat(game.current().pieceAt(Square.of("e5"))).contains(Piece.BlackPawn);
    }

    @Test
    @DisplayName("Playing a move does not change the original game")
    void playingShouldNotChangeOriginalGame() {
        Game game = Game.start();

        game.play(Move.of("e2", "e4"));

        assertThat(game).hasSize(1);
    }

    @Test
    @DisplayName("Iterator fails when there are no more positions")
    void iteratorShouldFailWhenExhausted() {
        Iterator<Position> iterator = Game.start().iterator();
        iterator.next();

        assertThat(iterator.hasNext()).isFalse();
        assertThatThrownBy(iterator::next).isInstanceOf(NoSuchElementException.class);
    }
}