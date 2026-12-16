package tests;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.infrastructure.adapters.HttpGameGateway;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpGameGatewayTest {

    private static final String GAME = """
            {"id":"game-1","white":"alice","black":"bob","moves":["e2e4"],\
            "board":"rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR","turn":"Black","status":"InProgress","created":"2026-12-07"}""";
    private static final Map<String, String> ANSWERS = Map.of(
            "POST /games?id=game-1&white=alice&black=bob", "201 game-1",
            "GET /games/game-1", "200 " + GAME,
            "POST /games/game-1/moves?move=e7e5&player=bob", "200 e2e4 e7e5",
            "GET /games/game-1/moves?from=e7", "200 e6 e5",
            "GET /games/game-1/moves?from=e2", "200 ",
            "GET /games/game-1/positions", "200 [\"rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR\",\"rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR\"]");

    private HttpServer server;
    private GameGateway gateway;

    @BeforeEach
    void startFakeGameService() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", this::answer);
        server.start();
        gateway = new HttpGameGateway("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopFakeGameService() {
        server.stop(0);
    }

    @Test
    @DisplayName("Creating a game sends its id and answers it")
    void creatingShouldAnswerId() {
        assertThat(gateway.create("game-1", "alice", "bob")).isEqualTo("game-1");
    }

    @Test
    @DisplayName("A game exists only if game-service finds it")
    void existsShouldAskGameService() {
        assertThat(gateway.exists("game-1")).isTrue();
        assertThat(gateway.exists("game-2")).isFalse();
    }

    @Test
    @DisplayName("Loading a game turns the JSON into a game state")
    void loadingShouldReadJson() {
        GameState state = gateway.load("game-1");

        assertThat(state.board().pieceAt(4, 4)).contains('P');
        assertThat(state.turn()).isEqualTo("Black");
        assertThat(state.moves()).containsExactly("e2e4");
    }

    @Test
    @DisplayName("A move rejected by game-service raises an error with its message")
    void rejectedMoveShouldRaiseError() {
        gateway.play("game-1", "bob", "e7e5");

        assertThatThrownBy(() -> gateway.play("game-1", "bob", "e7e4"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid move");
    }

    @Test
    @DisplayName("The legal destinations of a piece come from game-service")
    void destinationsShouldComeFromGameService() {
        assertThat(gateway.destinations("game-1", "e7")).containsExactly("e6", "e5");
    }

    @Test
    @DisplayName("A piece without legal destinations gets an empty list")
    void pieceWithoutDestinationsShouldGetEmptyList() {
        assertThat(gateway.destinations("game-1", "e2")).isEmpty();
    }

    @Test
    @DisplayName("The positions of a game come from game-service as boards")
    void positionsShouldBecomeBoards() {
        assertThat(gateway.positions("game-1"))
                .hasSize(2)
                .first().isEqualTo(BoardLayout.INITIAL);
        assertThat(gateway.positions("game-1").getLast().pieceAt(4, 4)).contains('P');
    }

    private void answer(HttpExchange exchange) throws IOException {
        String answer = ANSWERS.getOrDefault(exchange.getRequestMethod() + " " + exchange.getRequestURI(), "400 Invalid move");
        byte[] body = answer.substring(4).getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(Integer.parseInt(answer.substring(0, 3)), body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}