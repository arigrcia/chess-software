package software.ulpgc.chess.infrastructure.adapters;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public record HttpConnection(String url) {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public String get(String path) {
        return send("GET", path);
    }

    public String post(String path) {
        return send("POST", path);
    }

    public String send(String method, String path) {
        HttpResponse<String> response = exchange(method, path);
        return Optional.of(response)
                .filter(answer -> answer.statusCode() < 400)
                .map(HttpResponse::body)
                .orElseThrow(() -> new IllegalArgumentException(response.body()));
    }

    public HttpResponse<String> exchange(String method, String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + path))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}