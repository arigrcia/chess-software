package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.UserStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public record FileUserStore(Path folder) implements UserStore {
    private static final Gson GSON = new Gson();

    @Override
    public Optional<User> load(String name) {
        return Optional.of(fileOf(name))
                .filter(Files::exists)
                .map(this::read);
    }

    @Override
    public void save(User user) {
        try {
            Files.createDirectories(folder);
            Files.writeString(fileOf(user.name()), GSON.toJson(user));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path fileOf(String name) {
        return folder.resolve(name + ".json");
    }

    private User read(Path file) {
        try {
            return GSON.fromJson(Files.readString(file), User.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}