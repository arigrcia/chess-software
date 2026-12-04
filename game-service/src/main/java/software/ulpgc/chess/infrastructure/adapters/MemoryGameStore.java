package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryGameStore implements GameStore {
    private final Map<String, GameRecord> games = new ConcurrentHashMap<>();

    @Override
    public Optional<GameRecord> load(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public void save(GameRecord game) {
        games.put(game.id(), game);
    }
}