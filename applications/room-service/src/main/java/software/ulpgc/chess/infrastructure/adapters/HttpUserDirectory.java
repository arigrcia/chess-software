package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.UserDirectory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public record HttpUserDirectory(String url) implements UserDirectory {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @Override
    public boolean isConnected(String name) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/users/" + name)).GET().build();
        try {
            return Boolean.parseBoolean(CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}