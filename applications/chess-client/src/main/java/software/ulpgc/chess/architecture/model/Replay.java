package software.ulpgc.chess.architecture.model;

import java.util.List;
import java.util.Optional;

public record Replay(List<BoardLayout> positions, List<String> moves, int step) {

    public Replay {
        positions = List.copyOf(positions);
        moves = List.copyOf(moves);
    }

    public static Replay of(List<BoardLayout> positions, List<String> moves) {
        return new Replay(positions, moves, 0);
    }

    public Replay next() {
        return new Replay(positions, moves, Math.min(step + 1, positions.size() - 1));
    }

    public Replay previous() {
        return new Replay(positions, moves, Math.max(step - 1, 0));
    }

    public BoardLayout board() {
        return positions.get(step);
    }

    public String description() {
        return Optional.of(step)
                .filter(current -> current > 0)
                .map(current -> "Move " + current + "/" + moves.size() + ": " + moves.get(current - 1))
                .orElse("Start position");
    }
}