package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.FileUserStore;

import java.nio.file.Path;

public class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        new UserServer(new FileUserStore(Path.of(configuration.folder()))).start(configuration.port());
    }
}