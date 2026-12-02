package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BoardTest {

    @Test
    @DisplayName("Starting board has 32 pieces on their starting squares")
    void startingPositionShouldHave32PiecesInPlace() {
        Board board = Board.startingPosition();

        assertThat(board.pieces()).hasSize(32)
                .containsEntry(Square.of("a1"), Piece.WhiteRook)
                .containsEntry(Square.of("d1"), Piece.WhiteQueen)
                .containsEntry(Square.of("e1"), Piece.WhiteKing)
                .containsEntry(Square.of("e2"), Piece.WhitePawn)
                .containsEntry(Square.of("e7"), Piece.BlackPawn)
                .containsEntry(Square.of("d8"), Piece.BlackQueen)
                .containsEntry(Square.of("e8"), Piece.BlackKing);
    }

    @Test
    @DisplayName("Empty square has no piece")
    void emptySquareShouldHaveNoPiece() {
        assertThat(Board.startingPosition().pieceAt(Square.of("e4"))).isEmpty();
    }

    @Test
    @DisplayName("Finds the square where a piece is")
    void shouldFindSquareOfPiece() {
        assertThat(Board.startingPosition().find(Piece.BlackKing)).contains(Square.of("e8"));
    }

    @Test
    @DisplayName("Moving leaves the piece at the destination and empties the origin")
    void nextShouldMovePiece() {
        Board after = Board.startingPosition().next(Square.of("e2"), Square.of("e4"));

        assertThat(after.pieceAt(Square.of("e4"))).contains(Piece.WhitePawn);
        assertThat(after.pieceAt(Square.of("e2"))).isEmpty();
        assertThat(after.pieces()).hasSize(32);
    }

    @Test
    @DisplayName("Moving onto an occupied square captures the piece there")
    void nextOntoOccupiedSquareShouldCapture() {
        Board after = Board.startingPosition().next(Square.of("d1"), Square.of("d8"));

        assertThat(after.pieceAt(Square.of("d8"))).contains(Piece.WhiteQueen);
        assertThat(after.pieces()).hasSize(31);
    }

    @Test
    @DisplayName("Moving from an empty square fails with a clear error")
    void nextFromEmptySquareShouldFail() {
        assertThatThrownBy(() -> Board.startingPosition().next(Square.of("e4"), Square.of("e5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("e4");
    }

    @Test
    @DisplayName("Moving does not modify the original board (immutability)")
    void nextShouldNotModifyOriginalBoard() {
        Board board = Board.startingPosition();

        board.next(Square.of("e2"), Square.of("e4"));

        assertThat(board.pieceAt(Square.of("e2"))).contains(Piece.WhitePawn);
        assertThat(board.pieceAt(Square.of("e4"))).isEmpty();
    }

    @Test
    @DisplayName("Board pieces cannot be modified from outside")
    void piecesShouldBeUnmodifiable() {
        Map<Square, Piece> source = new HashMap<>(Map.of(Square.of("e1"), Piece.WhiteKing));
        Board board = new Board(source);

        source.put(Square.of("e8"), Piece.BlackKing);

        assertThat(board.pieces()).hasSize(1);
        assertThatThrownBy(() -> board.pieces().put(Square.of("e8"), Piece.BlackKing))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Adding and removing pieces returns new boards")
    void withAndWithoutShouldReturnNewBoards() {
        Board empty = new Board(Map.of());

        Board withKing = empty.with(Square.of("e1"), Piece.WhiteKing);
        Board withoutKing = withKing.without(Square.of("e1"));

        assertThat(withKing.pieceAt(Square.of("e1"))).contains(Piece.WhiteKing);
        assertThat(withoutKing.pieces()).isEmpty();
        assertThat(empty.pieces()).isEmpty();
    }

    @Test
    @DisplayName("Path is blocked by a piece in between")
    void pathShouldBeBlockedByPieceInBetween() {
        Board board = Board.startingPosition();

        assertThat(board.isPathClear(Square.of("a1"), Square.of("a8"))).isFalse();
        assertThat(board.isPathClear(Square.of("c1"), Square.of("h6"))).isFalse();
    }

    @Test
    @DisplayName("Path is clear when nothing is in between, even if the destination is occupied")
    void pathShouldBeClearWhenNothingInBetween() {
        Board board = Board.startingPosition().without(Square.of("d2"));

        assertThat(board.isPathClear(Square.of("c1"), Square.of("h6"))).isTrue();
        assertThat(board.isPathClear(Square.of("a2"), Square.of("a7"))).isTrue();
        assertThat(board.isPathClear(Square.of("e1"), Square.of("e2"))).isTrue();
    }
}