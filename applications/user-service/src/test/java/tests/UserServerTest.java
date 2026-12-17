package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.UserServer;
import software.ulpgc.chess.infrastructure.adapters.MemoryUserStore;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

public class UserServerTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = new UserServer(new MemoryUserStore()).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("POST /users registers a user and answers 201")
    void postingUserShouldAnswerCreated() throws Exception {
        assertThat(post("/users?name=alice").statusCode()).isEqualTo(201);
    }

    @Test
    @DisplayName("Registering the same name twice answers 409")
    void postingSameUserTwiceShouldAnswerConflict() throws Exception {
        post("/users?name=alice");

        assertThat(post("/users?name=alice").statusCode()).isEqualTo(409);
    }

    @Test
    @DisplayName("Registering a name with symbols answers 400")
    void postingNameWithSymbolsShouldAnswerBadRequest() throws Exception {
        assertThat(post("/users?name=a:b").statusCode()).isEqualTo(400);
        assertThat(post("/users?name=ana%20maria").statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("GET /users/{name} answers true after connecting")
    void connectedUserShouldAnswerTrue() throws Exception {
        post("/users?name=alice");
        post("/users/alice/connect");

        assertThat(get("/users/alice").body()).isEqualTo("true");
    }

    @Test
    @DisplayName("GET /users/{name} answers false after disconnecting")
    void disconnectedUserShouldAnswerFalse() throws Exception {
        post("/users?name=alice");
        post("/users/alice/connect");
        post("/users/alice/disconnect");

        assertThat(get("/users/alice").body()).isEqualTo("false");
    }

    @Test
    @DisplayName("An unknown user answers 404")
    void unknownUserShouldAnswerNotFound() throws Exception {
        assertThat(get("/users/bob").statusCode()).isEqualTo(404);
    }

    private HttpResponse<String> post(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(uri(path)).POST(HttpRequest.BodyPublishers.noBody()).build());
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(uri(path)).GET().build());
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + server.port() + path);
    }
}