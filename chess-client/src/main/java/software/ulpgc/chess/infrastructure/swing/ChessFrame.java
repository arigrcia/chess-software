package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.ports.GameGateway;

import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.util.UUID;

public class ChessFrame extends JFrame {

    public ChessFrame(GameGateway gateway) {
        super("Chess");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        add(new BoardPanel(gateway, gateway.create(UUID.randomUUID().toString(), "white", "black"), state -> setTitle("Chess - " + state.summary())));
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }
}