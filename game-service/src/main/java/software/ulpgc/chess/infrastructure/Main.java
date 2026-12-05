package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

public class Main {

    static void main() {
        new GameServer(new MemoryGameStore()).start(Configuration.load("/configuration.json").port());
    }
}