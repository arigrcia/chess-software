package software.ulpgc.chess.architecture.ports;

import java.util.Optional;

public interface GameStore {

    Optional<String> load(String id);

    void save(String id, String game);
}