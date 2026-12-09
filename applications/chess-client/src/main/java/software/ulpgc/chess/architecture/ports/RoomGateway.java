package software.ulpgc.chess.architecture.ports;

import java.util.List;

public interface RoomGateway {
    String open(String player);

    List<String> join(String room, String player);
}