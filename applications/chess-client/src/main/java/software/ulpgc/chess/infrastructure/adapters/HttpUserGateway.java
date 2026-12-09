package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.UserGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public record HttpUserGateway(String url) implements UserGateway {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final int USER_EXISTS = 409;

    @Override
    public void connect(String name) {
        HttpResponse<String> registered = exchange(post("/users?name=" + encode(name)));
        Optional.of(registered)
                .filter(answer -> answer.statusCode() < 400 || answer.statusCode() == USER_EXISTS)
                .orElseThrow(() -> new IllegalArgumentException(registered.body()));
        send(post("/users/" + encode(name) + "/connect"));
    }

    @Override
    public void disconnect(String name) {
        send(post("/users/" + encode(name) + "/disconnect"));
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