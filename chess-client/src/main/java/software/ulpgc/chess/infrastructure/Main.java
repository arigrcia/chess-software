package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.infrastructure.adapters.MockGameGateway;
import software.ulpgc.chess.infrastructure.swing.ChessFrame;

import javax.swing.SwingUtilities;

public class Main {

    static void main() {
        SwingUtilities.invokeLater(() -> new ChessFrame(new MockGameGateway()).setVisible(true));
    }
}