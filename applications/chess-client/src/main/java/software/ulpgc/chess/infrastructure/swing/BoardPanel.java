package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.model.MoveSelection;
import software.ulpgc.chess.architecture.ports.GameGateway;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.IntStream;

public class BoardPanel extends JPanel {
    public static final int SQUARE = 64;
    private static final Color LIGHT = new Color(240, 217, 181);
    private static final Color DARK = new Color(181, 136, 99);
    private static final Color SELECTED = new Color(246, 246, 105);
    private static final Color DESTINATION = new Color(130, 200, 110);
    private static final Font PIECES = new Font("Segoe UI Symbol", Font.PLAIN, 48);
    private static final String LETTERS = "KQRBNPkqrbnp";
    private static final String SYMBOLS = "\u2654\u2655\u2656\u2657\u2658\u2659\u265A\u265B\u265C\u265D\u265E\u265F";
    private final GameGateway gateway;
    private final String game;
    private final GameMonitor monitor;
    private BoardLayout layout = BoardLayout.INITIAL;
    private MoveSelection selection = MoveSelection.EMPTY;
    private List<String> destinations = List.of();

    public BoardPanel(GameGateway gateway, String game, GameMonitor monitor) {
        this.gateway = gateway;
        this.game = game;
        this.monitor = monitor;
        monitor.subscribe(this::show);
        setPreferredSize(new Dimension(8 * SQUARE, 8 * SQUARE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                select(event.getX() / SQUARE, event.getY() / SQUARE);
            }
        });
    }

    private void show(GameState state) {
        layout = state.board();
        repaint();
    }

    private void select(int column, int row) {
        selection = selection.click(column, row, layout);
        selection.move().ifPresent(this::play);
        destinations = selection.origin().map(from -> gateway.destinations(game, from)).orElse(List.of());
        repaint();
    }

    private void play(String move) {
        try {
            gateway.play(game, move);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Move rejected", JOptionPane.WARNING_MESSAGE);
        }
        selection = MoveSelection.EMPTY;
        monitor.refresh();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        ((Graphics2D) graphics).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setFont(PIECES);
        IntStream.range(0, 64).forEach(index -> paintSquare(graphics, index % 8, index / 8));
    }

    private void paintSquare(Graphics graphics, int column, int row) {
        graphics.setColor(colorOf(column, row));
        graphics.fillRect(column * SQUARE, row * SQUARE, SQUARE, SQUARE);
        layout.pieceAt(column, row).ifPresent(piece -> paintPiece(graphics, piece, column, row));
    }

    private Color colorOf(int column, int row) {
        String square = MoveSelection.nameOf(column, row);
        return selection.origin()
                .filter(square::equals)
                .map(origin -> SELECTED)
                .or(() -> destinations.stream().filter(square::equals).findFirst().map(destination -> DESTINATION))
                .orElse((column + row) % 2 == 0 ? LIGHT : DARK);
    }

    private void paintPiece(Graphics graphics, char piece, int column, int row) {
        String symbol = String.valueOf(SYMBOLS.charAt(LETTERS.indexOf(piece)));
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.setColor(Color.BLACK);
        graphics.drawString(symbol,
                column * SQUARE + (SQUARE - metrics.stringWidth(symbol)) / 2,
                row * SQUARE + (SQUARE + metrics.getAscent() - metrics.getDescent()) / 2);
    }
}