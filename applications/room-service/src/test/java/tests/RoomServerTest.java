package tests;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.RoomServer;
import software.ulpgc.chess.infrastructure.adapters.MemoryRoomStore;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

public class RoomServerTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = new RoomServer(new MemoryRoomStore(), name -> true).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    @DisplayName("POST /rooms opens a room and answers 201")
    void postingRoomShouldAnswerCreated() throws Exception {
        assertThat(post("/rooms?player=alice").statusCode()).isEqualTo(201);
    }

    @Test
    @DisplayName("POST /rooms without a player answers 400")
    void postingRoomWithoutPlayerShouldAnswerBadRequest() throws Exception {
        assertThat(post("/rooms").statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("POST /rooms/{id}/players lets a second player join")
    void joiningRoomShouldAnswerPlayers() throws Exception {
        String id = post("/rooms?player=alice").body();

        HttpResponse<String> response = post("/rooms/" + id + "/players?player=bob");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("alice bob");
    }

    @Test
    @DisplayName("Joining a full room answers 409")
    void joiningFullRoomShouldAnswerConflict() throws Exception {
        String id = post("/rooms?player=alice").body();
        post("/rooms/" + id + "/players?player=bob");

        assertThat(post("/rooms/" + id + "/players?player=carol").statusCode()).isEqualTo(409);
    }

    @Test
    @DisplayName("Joining your own room answers 409")
    void joiningOwnRoomShouldAnswerConflict() throws Exception {
        String id = post("/rooms?player=alice").body();

        assertThat(post("/rooms/" + id + "/players?player=alice").statusCode()).isEqualTo(409);
    }

    @Test
    @DisplayName("Joining an unknown room answers 404")
    void joiningUnknownRoomShouldAnswerNotFound() throws Exception {
        assertThat(post("/rooms/missing/players?player=bob").statusCode()).isEqualTo(404);
    }

    private HttpResponse<String> post(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri(path)).POST(HttpRequest.BodyPublishers.noBody()).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + server.port() + path);
    }
}