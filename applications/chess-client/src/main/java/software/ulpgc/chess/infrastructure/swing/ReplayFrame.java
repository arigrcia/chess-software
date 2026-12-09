package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.Replay;
import software.ulpgc.chess.architecture.ports.GameGateway;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.util.function.UnaryOperator;

public class ReplayFrame extends JFrame {
    private final BoardView board = new BoardView();
    private final JLabel description = new JLabel("", SwingConstants.CENTER);
    private Replay replay;

    public ReplayFrame(GameGateway gateway, String game) {
        super("Chess - replay of " + game);
        replay = Replay.of(gateway.positions(game), gateway.load(game).moves());
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        add(description, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(controls(), BorderLayout.SOUTH);
        display(replay);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel controls() {
        JPanel panel = new JPanel();
        panel.add(button("\u25C0", Replay::previous));
        panel.add(button("\u25B6", Replay::next));
        return panel;
    }

    private JButton button(String text, UnaryOperator<Replay> step) {
        JButton button = new JButton(text);
        button.addActionListener(event -> display(step.apply(replay)));
        return button;
    }

    private void display(Replay replay) {
        this.replay = replay;
        board.display(replay.board());
        description.setText(replay.description());
    }
}