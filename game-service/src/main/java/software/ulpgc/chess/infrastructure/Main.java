package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.FileGameStore;
import software.ulpgc.chess.infrastructure.adapters.LoggingGameStore;

import java.nio.file.Path;

public class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        new GameServer(new LoggingGameStore(new FileGameStore(Path.of(configuration.folder())), System.out::println))
                .start(configuration.port());
    }
}