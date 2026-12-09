package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.GameStatus;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.ports.BoardSerializer;

import java.util.List;

public record GameView(String id, String white, String black, List<String> moves,
                       String board, Color turn, GameStatus status, String created) {

    public GameView {
        moves = List.copyOf(moves);
    }

    public static GameView of(GameRecord game, BoardSerializer boards) {
        Position current = game.game().current();
        return new GameView(game.id(), game.white(), game.black(), game.moves(),
                boards.serialize(current.board()), current.sideToMove(), game.status(), game.created());
    }
}