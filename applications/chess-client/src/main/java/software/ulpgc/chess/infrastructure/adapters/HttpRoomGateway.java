package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.RoomGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

public record HttpRoomGateway(String url) implements RoomGateway {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @Override
    public String open(String player) {
        return send(post("/rooms?player=" + encode(player)));
    }

    @Override
    public List<String> join(String room, String player) {
        return List.of(send(post("/rooms/" + encode(room) + "/players?player=" + encode(player))).split(" "));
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
}