package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.BoardDeserializer;
import software.ulpgc.chess.architecture.ports.BoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.infrastructure.adapters.FenBoardSerializer;

import static org.assertj.core.api.Assertions.assertThat;

public class FenBoardTest {

    private final BoardSerializer serializer = new FenBoardSerializer();
    private final BoardDeserializer deserializer = new FenBoardDeserializer();

    @Test
    @DisplayName("Deserializes the starting position")
    void shouldDeserializeStartingPosition() {
        Board board = deserializer.deserialize("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        assertThat(board).isEqualTo(Board.startingPosition());
    }

    @Test
    @DisplayName("Deserializes an empty board")
    void shouldDeserializeEmptyBoard() {
        assertThat(deserializer.deserialize("8/8/8/8/8/8/8/8").pieces()).isEmpty();
    }

    @Test
    @DisplayName("Deserializes a position with only the kings and ignores the metadata")
    void shouldDeserializeKingsAndIgnoreMetadata() {
        Board board = deserializer.deserialize("4k3/8/8/8/8/8/8/4K3 b KQkq e3 5 12");

        assertThat(board.pieces())
                .hasSize(2)
                .containsEntry(Square.of("e1"), Piece.WhiteKing)
                .containsEntry(Square.of("e8"), Piece.BlackKing);
    }

    @Test
    @DisplayName("Serializing and deserializing gives back the same board")
    void serializingAndDeserializingShouldGiveBackSameBoard() {
        Board board = Board.startingPosition().next(Square.of("e2"), Square.of("e4"));

        assertThat(deserializer.deserialize(serializer.serialize(board))).isEqualTo(board);
    }

    @Test
    @DisplayName("Serializes the starting position grouping empty squares into digits")
    void shouldSerializeStartingPositionWithDigits() {
        assertThat(serializer.serialize(Board.startingPosition()))
                .isEqualTo("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR");
    }

    @Test
    @DisplayName("Serializes a rank with pieces and empty squares mixed")
    void shouldSerializeMixedRank() {
        Board board = Board.startingPosition().next(Square.of("e2"), Square.of("e4"));

        assertThat(serializer.serialize(board))
                .isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR");
    }
}