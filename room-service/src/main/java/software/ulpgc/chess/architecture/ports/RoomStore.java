package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Room;

import java.util.Optional;

public interface RoomStore {

    Optional<Room> load(String id);

    void save(Room room);
}