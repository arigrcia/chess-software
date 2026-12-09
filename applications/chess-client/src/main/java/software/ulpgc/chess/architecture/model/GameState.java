package software.ulpgc.chess.architecture.model;

import java.util.List;
import java.util.Optional;

public record GameState(String id, BoardLayout board, String turn, String status, List<String> moves) {

    public GameState {
        moves = List.copyOf(moves);
    }

    public String summary() {
        return Optional.of(status)
                .filter("InProgress"::equals)
                .map(playing -> turn + " to move")
                .orElse(status);
    }
}