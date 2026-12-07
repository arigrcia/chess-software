package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.GameState;

public interface GameGateway {

    String create(String white, String black);

    GameState load(String id);

    void play(String id, String move);
}