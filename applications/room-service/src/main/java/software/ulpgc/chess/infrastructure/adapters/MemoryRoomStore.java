package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryRoomStore implements RoomStore {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    @Override
    public Optional<Room> load(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public void save(Room room) {
        rooms.put(room.id(), room);
    }
}