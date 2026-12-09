package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.UserGateway;

import java.net.http.HttpResponse;
import java.util.Optional;

import static software.ulpgc.chess.infrastructure.adapters.HttpConnection.encode;

public record HttpUserGateway(String url) implements UserGateway {
    private static final int USER_EXISTS = 409;

    @Override
    public void connect(String name) {
        HttpResponse<String> registered = connection().exchange("POST", "/users?name=" + encode(name));
        Optional.of(registered)
                .filter(answer -> answer.statusCode() < 400 || answer.statusCode() == USER_EXISTS)
                .orElseThrow(() -> new IllegalArgumentException(registered.body()));
        connection().post("/users/" + encode(name) + "/connect");
    }

    @Override
    public void disconnect(String name) {
        connection().post("/users/" + encode(name) + "/disconnect");
    }

    private HttpConnection connection() {
        return new HttpConnection(url);
    }
}