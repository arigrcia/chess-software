package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.GameState;

public interface GameGateway {

    String create(String id, String white, String black);

    boolean exists(String id);

    GameState load(String id);

    void play(String id, String move);
}