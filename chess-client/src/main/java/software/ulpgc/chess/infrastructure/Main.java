package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.HttpGameGateway;
import software.ulpgc.chess.infrastructure.swing.ChessFrame;

import javax.swing.SwingUtilities;

public class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        SwingUtilities.invokeLater(() -> new ChessFrame(new HttpGameGateway(configuration.games())).setVisible(true));
    }
}