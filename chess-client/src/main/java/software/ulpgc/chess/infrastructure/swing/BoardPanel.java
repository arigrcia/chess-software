package software.ulpgc.chess.infrastructure.swing;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.stream.IntStream;

public class BoardPanel extends JPanel {
    public static final int SQUARE = 64;
    private static final Color LIGHT = new Color(240, 217, 181);
    private static final Color DARK = new Color(181, 136, 99);

    public BoardPanel() {
        setPreferredSize(new Dimension(8 * SQUARE, 8 * SQUARE));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        IntStream.range(0, 64).forEach(index -> paintSquare(graphics, index % 8, index / 8));
    }

    private void paintSquare(Graphics graphics, int column, int row) {
        graphics.setColor((column + row) % 2 == 0 ? LIGHT : DARK);
        graphics.fillRect(column * SQUARE, row * SQUARE, SQUARE, SQUARE);
    }
}