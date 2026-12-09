package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.RoomGateway;

import java.util.List;

import static software.ulpgc.chess.infrastructure.adapters.HttpConnection.encode;

public record HttpRoomGateway(String url) implements RoomGateway {

    @Override
    public String open(String player) {
        return connection().post("/rooms?player=" + encode(player));
    }

    @Override
    public List<String> join(String room, String player) {
        return List.of(connection().post("/rooms/" + encode(room) + "/players?player=" + encode(player)).split(" "));
    }

    private HttpConnection connection() {
        return new HttpConnection(url);
    }
}