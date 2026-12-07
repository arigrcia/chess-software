package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.BoardLayout;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class ChessFrame extends JFrame {

    public ChessFrame() {
        super("Chess");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        add(new BoardPanel(BoardLayout.INITIAL));
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }
}