package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.BoardLayout;
import software.ulpgc.chess.architecture.model.Orientation;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.stream.IntStream;

public class BoardView extends JPanel {
    public static final int SQUARE = 64;
    private static final Color LIGHT = new Color(240, 217, 181);
    private static final Color DARK = new Color(181, 136, 99);
    private static final Font PIECES = new Font("Segoe UI Symbol", Font.PLAIN, 48);
    private static final String LETTERS = "KQRBNPkqrbnp";
    private static final String SYMBOLS = "\u2654\u2655\u2656\u2657\u2658\u2659\u265A\u265B\u265C\u265D\u265E\u265F";
    private final Orientation orientation;
    private BoardLayout layout = BoardLayout.INITIAL;

    public BoardView() {
        this(Orientation.White);
    }

    public BoardView(Orientation orientation) {
        this.orientation = orientation;
        setPreferredSize(new Dimension(8 * SQUARE, 8 * SQUARE));
    }

    public void display(BoardLayout layout) {
        this.layout = layout;
        repaint();
    }

    protected BoardLayout board() {
        return layout;
    }

    protected Orientation orientation() {
        return orientation;
    }

    protected Color colorOf(int column, int row) {
        return (column + row) % 2 == 0 ? LIGHT : DARK;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        ((Graphics2D) graphics).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setFont(PIECES);
        IntStream.range(0, 64).forEach(index -> paintSquare(graphics, index % 8, index / 8));
    }

    private void paintSquare(Graphics graphics, int x, int y) {
        int column = orientation.orient(x);
        int row = orientation.orient(y);
        graphics.setColor(colorOf(column, row));
        graphics.fillRect(x * SQUARE, y * SQUARE, SQUARE, SQUARE);
        layout.pieceAt(column, row).ifPresent(piece -> paintPiece(graphics, piece, x, y));
    }

    private void paintPiece(Graphics graphics, char piece, int x, int y) {
        String symbol = String.valueOf(SYMBOLS.charAt(LETTERS.indexOf(piece)));
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.setColor(Color.BLACK);
        graphics.drawString(symbol,
                x * SQUARE + (SQUARE - metrics.stringWidth(symbol)) / 2,
                y * SQUARE + (SQUARE + metrics.getAscent() - metrics.getDescent()) / 2);
    }
}