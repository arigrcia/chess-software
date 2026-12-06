package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public record FileGameStore(Path folder) implements GameStore {
    private static final Gson GSON = new Gson();

    @Override
    public Optional<GameRecord> load(String id) {
        return Optional.of(fileOf(id))
                .filter(Files::exists)
                .map(this::read);
    }

    @Override
    public void save(GameRecord game) {
        try {
            Files.createDirectories(folder);
            Files.writeString(fileOf(game.id()), GSON.toJson(game));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path fileOf(String id) {
        return folder.resolve(id + ".json");
    }

    private GameRecord read(Path file) {
        try {
            return GSON.fromJson(Files.readString(file), GameRecord.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}