package software.ulpgc.chess.infrastructure.swing;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class ChessFrame extends JFrame {

    public ChessFrame() {
        super("Chess");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        add(new BoardPanel());
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }
}