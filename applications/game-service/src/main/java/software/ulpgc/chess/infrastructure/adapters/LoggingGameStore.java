package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Optional;
import java.util.function.Consumer;

public record LoggingGameStore(GameStore store, Consumer<String> log) implements GameStore {

    @Override
    public Optional<GameRecord> load(String id) {
        log.accept("load " + id);
        return store.load(id);
    }

    @Override
    public void save(GameRecord game) {
        log.accept("save " + game.id() + " " + game.status());
        store.save(game);
    }
}