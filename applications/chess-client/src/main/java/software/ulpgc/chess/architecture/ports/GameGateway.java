package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;

import java.util.List;

public interface GameGateway {

    String create(String id, String white, String black);

    boolean exists(String id);

    GameState load(String id);

    void play(String id, String player, String move);

    List<String> destinations(String id, String from);

    List<BoardLayout> positions(String id);
}