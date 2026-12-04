package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryGameStore implements GameStore {
    private final Map<String, String> games = new ConcurrentHashMap<>();

    @Override
    public Optional<String> load(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public void save(String id, String game) {
        games.put(id, game);
    }
}