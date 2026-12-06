package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public record FileRoomStore(Path folder) implements RoomStore {
    private static final Gson GSON = new Gson();

    @Override
    public Optional<Room> load(String id) {
        return Optional.of(fileOf(id))
                .filter(Files::exists)
                .map(this::read);
    }

    @Override
    public void save(Room room) {
        try {
            Files.createDirectories(folder);
            Files.writeString(fileOf(room.id()), GSON.toJson(room));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path fileOf(String id) {
        return folder.resolve(id + ".json");
    }

    private Room read(Path file) {
        try {
            return GSON.fromJson(Files.readString(file), Room.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}