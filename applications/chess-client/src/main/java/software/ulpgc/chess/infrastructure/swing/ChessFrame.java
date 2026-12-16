package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.ports.GameGateway;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class ChessFrame extends JFrame {

    public ChessFrame(GameGateway gateway, String game, String player) {
        super("Chess - " + player);
        GameMonitor monitor = new GameMonitor(gateway, game);
        monitor.subscribe(state -> setTitle("Chess - " + player + " - " + state.summary()));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        add(new BoardPanel(gateway, game, player, monitor));
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        monitor.start();
    }
}