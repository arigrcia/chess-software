package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

public class Main {

    static void main() {
        new RoomServer(new MemoryRoomStore()).start(Configuration.load("/configuration.json").port());
    }
}