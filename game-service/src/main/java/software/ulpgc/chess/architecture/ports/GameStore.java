package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.domain.GameRecord;

import java.util.Optional;

public interface GameStore {

    Optional<GameRecord> load(String id);

    void save(GameRecord game);
}