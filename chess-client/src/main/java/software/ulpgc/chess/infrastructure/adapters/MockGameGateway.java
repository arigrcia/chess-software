package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class MockGameGateway implements GameGateway {
    private final Map<String, List<String>> games = new ConcurrentHashMap<>();

    @Override
    public String create(String white, String black) {
        String id = UUID.randomUUID().toString();
        games.put(id, List.of());
        return id;
    }

    @Override
    public GameState load(String id) {
        List<String> moves = games.getOrDefault(id, List.of());
        return new GameState(id, BoardLayout.INITIAL, moves.size() % 2 == 0 ? "White" : "Black", "InProgress", moves);
    }

    @Override
    public void play(String id, String move) {
        games.merge(id, List.of(move), (played, next) -> Stream.concat(played.stream(), next.stream()).toList());
    }
}