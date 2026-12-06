package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.HttpUserDirectory;
import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

public class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        new RoomServer(new MemoryRoomStore(), new HttpUserDirectory(configuration.users())).start(configuration.port());
    }
}