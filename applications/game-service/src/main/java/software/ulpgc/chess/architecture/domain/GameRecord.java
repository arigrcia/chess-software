package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Color;

import java.util.ArrayList;
import java.util.List;

public record GameRecord(String id, String white, String black, List<String> moves, String created, GameStatus status) {

    public GameRecord {
        if (id == null || white == null || black == null) {
            throw new IllegalArgumentException("A game record needs an id and two players");
        }
        moves = List.copyOf(moves);
    }

    public static GameRecord start(String id, String white, String black, String created) {
        return new GameRecord(id, white, black, List.of(), created, GameStatus.InProgress);
    }

    public Game game() {
        return moves.stream()
                .map(Move::of)
                .reduce(Game.start(), Game::play, (previous, next) -> next);
    }

    public String playerToMove() {
        return game().current().sideToMove() == Color.White ? white : black;
    }

    public GameRecord play(Move move) {
        List<String> moves = new ArrayList<>(this.moves);
        moves.add(move.toString());
        return new GameRecord(id, white, black, moves, created, GameStatus.of(game().play(move).current()));
    }
}