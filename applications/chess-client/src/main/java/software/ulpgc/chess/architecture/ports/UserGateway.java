package software.ulpgc.chess.architecture.ports;

public interface UserGateway {
    void connect(String name);

    void disconnect(String name);
}