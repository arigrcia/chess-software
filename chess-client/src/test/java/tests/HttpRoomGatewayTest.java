package tests;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.RoomGateway;
import software.ulpgc.chess.infrastructure.adapters.HttpRoomGateway;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpRoomGatewayTest {

    private static final Map<String, String> ANSWERS = Map.of(
            "POST /rooms?player=alice", "201 room-1",
            "POST /rooms/room-1/players?player=bob", "200 alice bob",
            "POST /rooms/room-1/players?player=carol", "409 Room room-1 is full");

    private HttpServer server;
    private RoomGateway gateway;

    @BeforeEach
    void startFakeRoomService() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", this::answer);
        server.start();
        gateway = new HttpRoomGateway("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopFakeRoomService() {
        server.stop(0);
    }

    @Test
    @DisplayName("Opening a room answers the id given by room-service")
    void openingShouldAnswerId() {
        assertThat(gateway.open("alice")).isEqualTo("room-1");
    }

    @Test
    @DisplayName("Joining a room answers its players")
    void joiningShouldAnswerPlayers() {
        assertThat(gateway.join("room-1", "bob")).containsExactly("alice", "bob");
    }

    @Test
    @DisplayName("Joining a full room raises an error with its message")
    void fullRoomShouldRaiseError() {
        assertThatThrownBy(() -> gateway.join("room-1", "carol"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Room room-1 is full");
    }

    private void answer(HttpExchange exchange) throws IOException {
        String answer = ANSWERS.getOrDefault(exchange.getRequestMethod() + " " + exchange.getRequestURI(), "404 Room not found");
        byte[] body = answer.substring(4).getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(Integer.parseInt(answer.substring(0, 3)), body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}