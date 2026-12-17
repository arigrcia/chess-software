package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.MoveSelection;
import software.ulpgc.chess.architecture.model.Orientation;
import software.ulpgc.chess.architecture.ports.GameGateway;

import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class BoardPanel extends BoardView {
    private static final Color SELECTED = new Color(246, 246, 105);
    private static final Color DESTINATION = new Color(130, 200, 110);
    private final GameGateway gateway;
    private final String game;
    private final String player;
    private final GameMonitor monitor;
    private MoveSelection selection = MoveSelection.EMPTY;
    private List<String> destinations = List.of();

    public BoardPanel(GameGateway gateway, String game, String player, Orientation orientation, GameMonitor monitor) {
        super(orientation);
        this.gateway = gateway;
        this.game = game;
        this.player = player;
        this.monitor = monitor;
        monitor.subscribe(state -> display(state.board()));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                select(orientation().orient(event.getX() / SQUARE), orientation().orient(event.getY() / SQUARE));
            }
        });
    }

    private void select(int column, int row) {
        selection = selection.click(column, row, board());
        selection.move().ifPresent(this::play);
        destinations = selection.origin().map(from -> gateway.destinations(game, from)).orElse(List.of());
        repaint();
    }

    private void play(String move) {
        try {
            gateway.play(game, player, move);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Move rejected", JOptionPane.WARNING_MESSAGE);
        }
        selection = MoveSelection.EMPTY;
        monitor.refresh();
    }

    @Override
    protected Color colorOf(int column, int row) {
        String square = MoveSelection.nameOf(column, row);
        return selection.origin()
                .filter(square::equals)
                .map(origin -> SELECTED)
                .or(() -> destinations.stream().filter(square::equals).findFirst().map(destination -> DESTINATION))
                .orElse(super.colorOf(column, row));
    }
}