package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public record HttpGameGateway(String url) implements GameGateway {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final Gson GSON = new Gson();

    @Override
    public String create(String id, String white, String black) {
        return send(post("/games?id=" + encode(id) + "&white=" + encode(white) + "&black=" + encode(black)));
    }

    @Override
    public boolean exists(String id) {
        return exchange(get(id)).statusCode() < 400;
    }

    @Override
    public GameState load(String id) {
        View view = GSON.fromJson(send(get(id)), View.class);
        return new GameState(view.id(), BoardLayout.of(view.board()), view.turn(), view.status(), view.moves());
    }

    @Override
    public void play(String id, String move) {
        send(post("/games/" + id + "/moves?move=" + encode(move)));
    }

    @Override
    public List<String> destinations(String id, String from) {
        String path = "/games/" + encode(id) + "/moves?from=" + encode(from);
        return Arrays.stream(send(HttpRequest.newBuilder(URI.create(url + path)).GET().build()).split(" "))
                .filter(square -> !square.isEmpty())
                .toList();
    }

    @Override
    public List<BoardLayout> positions(String id) {
        String path = "/games/" + encode(id) + "/positions";
        return Arrays.stream(GSON.fromJson(send(HttpRequest.newBuilder(URI.create(url + path)).GET().build()), String[].class))
                .map(BoardLayout::of)
                .toList();
    }

    private HttpRequest get(String id) {
        return HttpRequest.newBuilder(URI.create(url + "/games/" + encode(id))).GET().build();
    }

    private HttpRequest post(String path) {
        return HttpRequest.newBuilder(URI.create(url + path)).POST(HttpRequest.BodyPublishers.noBody()).build();
    }

    private String send(HttpRequest request) {
        HttpResponse<String> response = exchange(request);
        return Optional.of(response)
                .filter(answer -> answer.statusCode() < 400)
                .map(HttpResponse::body)
                .orElseThrow(() -> new IllegalArgumentException(response.body()));
    }

    private HttpResponse<String> exchange(HttpRequest request) {
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private record View(String id, List<String> moves, String board, String turn, String status) {
    }
}