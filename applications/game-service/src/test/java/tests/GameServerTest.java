package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.GameServer;
import software.ulpgc.chess.infrastructure.adapters.MemoryGameStore;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

public class GameServerTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = new GameServer(new MemoryGameStore()).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("POST /games creates a game and answers 201")
    void postingGameShouldAnswerCreated() throws Exception {
        assertThat(post("/games?white=alice&black=bob").statusCode()).isEqualTo(201);
    }

    @Test
    @DisplayName("GET /games/{id} answers the game in JSON")
    void gettingGameShouldAnswerJson() throws Exception {
        String id = post("/games?white=alice&black=bob").body();

        HttpResponse<String> response = get("/games/" + id);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"board\":\"rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR\"");
    }

    @Test
    @DisplayName("POST /games/{id}/moves plays a legal move")
    void postingLegalMoveShouldAnswerOk() throws Exception {
        String id = post("/games?white=alice&black=bob").body();

        HttpResponse<String> response = post("/games/" + id + "/moves?move=e2e4&player=alice");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("e2e4");
    }

    @Test
    @DisplayName("An illegal move answers 400")
    void postingIllegalMoveShouldAnswerBadRequest() throws Exception {
        String id = post("/games?white=alice&black=bob").body();

        assertThat(post("/games/" + id + "/moves?move=e2e5&player=alice").statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("A move sent by the player whose turn it is not answers 403")
    void postingMoveOutOfTurnShouldAnswerForbidden() throws Exception {
        String id = post("/games?white=alice&black=bob").body();

        assertThat(post("/games/" + id + "/moves?move=e7e5&player=bob").statusCode()).isEqualTo(403);
    }

    @Test
    @DisplayName("A badly written move answers 400")
    void postingMalformedMoveShouldAnswerBadRequest() throws Exception {
        String id = post("/games?white=alice&black=bob").body();

        assertThat(post("/games/" + id + "/moves?move=e2&player=alice").statusCode()).isEqualTo(400);
        assertThat(post("/games/" + id + "/moves?move=e9e4&player=alice").statusCode()).isEqualTo(400);
        assertThat(post("/games/" + id + "/moves?move=e2e2&player=alice").statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("Asking the destinations of an unknown square answers 400")
    void gettingDestinationsOfUnknownSquareShouldAnswerBadRequest() throws Exception {
        String id = post("/games?white=alice&black=bob").body();

        assertThat(get("/games/" + id + "/moves?from=z9").statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("An unknown game answers 404")
    void gettingUnknownGameShouldAnswerNotFound() throws Exception {
        assertThat(get("/games/missing").statusCode()).isEqualTo(404);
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