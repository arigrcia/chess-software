package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.HttpGameGateway;
import software.ulpgc.chess.infrastructure.adapters.HttpRoomGateway;
import software.ulpgc.chess.infrastructure.adapters.HttpUserGateway;
import software.ulpgc.chess.infrastructure.swing.Lobby;

import javax.swing.SwingUtilities;

public class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        SwingUtilities.invokeLater(() -> new Lobby(
                new HttpUserGateway(configuration.users()),
                new HttpRoomGateway(configuration.rooms()),
                new HttpGameGateway(configuration.games())).start());
    }
}