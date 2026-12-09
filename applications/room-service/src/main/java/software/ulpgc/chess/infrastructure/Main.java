package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.FileRoomStore;
import software.ulpgc.chess.infrastructure.adapters.HttpUserDirectory;

import java.nio.file.Path;

public class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        new RoomServer(new FileRoomStore(Path.of(configuration.folder())), new HttpUserDirectory(configuration.users()))
                .start(configuration.port());
    }
}