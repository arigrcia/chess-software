package tests;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.ports.UserGateway;
import software.ulpgc.chess.infrastructure.adapters.HttpUserGateway;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpUserGatewayTest {

    private static final Map<String, String> ANSWERS = Map.of(
            "POST /users?name=alice", "201 alice",
            "POST /users/alice/connect", "200 alice connected",
            "POST /users?name=bob", "409 User bob already exists",
            "POST /users/bob/connect", "200 bob connected",
            "POST /users/alice/disconnect", "200 alice disconnected");

    private final List<String> requests = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private UserGateway gateway;

    @BeforeEach
    void startFakeUserService() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", this::answer);
        server.start();
        gateway = new HttpUserGateway("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopFakeUserService() {
        server.stop(0);
    }

    @Test
    @DisplayName("Connecting a new user registers it and then connects it")
    void newUserShouldBeRegisteredAndConnected() {
        gateway.connect("alice");

        assertThat(requests).containsExactly("POST /users?name=alice", "POST /users/alice/connect");
    }

    @Test
    @DisplayName("Connecting an existing user still connects it")
    void existingUserShouldBeConnected() {
        gateway.connect("bob");

        assertThat(requests).containsExactly("POST /users?name=bob", "POST /users/bob/connect");
    }

    @Test
    @DisplayName("Disconnecting a user calls user-service")
    void disconnectingShouldCallUserService() {
        gateway.disconnect("alice");

        assertThat(requests).containsExactly("POST /users/alice/disconnect");
    }

    @Test
    @DisplayName("An error from user-service raises an error with its message")
    void errorShouldRaiseError() {
        assertThatThrownBy(() -> gateway.disconnect("carol"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");
    }

    private void answer(HttpExchange exchange) throws IOException {
        String request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        requests.add(request);
        String answer = ANSWERS.getOrDefault(request, "404 User not found");
        byte[] body = answer.substring(4).getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(Integer.parseInt(answer.substring(0, 3)), body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}