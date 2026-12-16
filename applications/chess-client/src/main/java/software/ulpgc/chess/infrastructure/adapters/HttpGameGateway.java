package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;

import java.util.Arrays;
import java.util.List;

import static software.ulpgc.chess.infrastructure.adapters.HttpConnection.encode;

public record HttpGameGateway(String url) implements GameGateway {
    private static final Gson GSON = new Gson();

    @Override
    public String create(String id, String white, String black) {
        return connection().post("/games?id=" + encode(id) + "&white=" + encode(white) + "&black=" + encode(black));
    }

    @Override
    public boolean exists(String id) {
        return connection().exchange("GET", "/games/" + encode(id)).statusCode() < 400;
    }

    @Override
    public GameState load(String id) {
        View view = GSON.fromJson(connection().get("/games/" + encode(id)), View.class);
        return new GameState(view.id(), BoardLayout.of(view.board()), view.turn(), view.status(), view.moves());
    }

    @Override
    public void play(String id, String player, String move) {
        connection().post("/games/" + encode(id) + "/moves?move=" + encode(move) + "&player=" + encode(player));
    }

    @Override
    public List<String> destinations(String id, String from) {
        return Arrays.stream(connection().get("/games/" + encode(id) + "/moves?from=" + encode(from)).split(" "))
                .filter(square -> !square.isEmpty())
                .toList();
    }

    @Override
    public List<BoardLayout> positions(String id) {
        return Arrays.stream(GSON.fromJson(connection().get("/games/" + encode(id) + "/positions"), String[].class))
                .map(BoardLayout::of)
                .toList();
    }

    private HttpConnection connection() {
        return new HttpConnection(url);
    }

    private record View(String id, List<String> moves, String board, String turn, String status) {
    }
}