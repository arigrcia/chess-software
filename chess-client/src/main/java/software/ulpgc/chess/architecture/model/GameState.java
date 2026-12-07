package software.ulpgc.chess.architecture.model;

import java.util.List;

public record GameState(String id, BoardLayout board, String turn, String status, List<String> moves) {

    public GameState {
        moves = List.copyOf(moves);
    }
}