package software.ulpgc.chess.architecture.model.board;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum Piece {
    WhitePawn('P'),
    WhiteKnight('N'),
    WhiteBishop('B'),
    WhiteRook('R'),
    WhiteQueen('Q'),
    WhiteKing('K'),
    BlackPawn('p'),
    BlackKnight('n'),
    BlackBishop('b'),
    BlackRook('r'),
    BlackQueen('q'),
    BlackKing('k');

    private static final Map<Character, Piece> BY_SYMBOL;

    static {
        BY_SYMBOL = Arrays.stream(values())
                .collect(Collectors.toUnmodifiableMap(Piece::symbol, Function.identity()));
    }

    private final char symbol;

    Piece(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public static Piece of(char symbol) {
        return Optional.ofNullable(BY_SYMBOL.get(symbol))
                .orElseThrow(() -> new IllegalArgumentException("Invalid piece: " + symbol));
    }

    public static Piece of(Color color, char symbol) {
        return of(color == Color.White ? Character.toUpperCase(symbol) : Character.toLowerCase(symbol));
    }

    public Color color() {
        return isWhite() ? Color.White : Color.Black;
    }

    public boolean isWhite() {
        return Character.isUpperCase(symbol);
    }

    public boolean isBlack() {
        return !isWhite();
    }

    public boolean isPawn() {
        return this == WhitePawn || this == BlackPawn;
    }

    public boolean isKnight() {
        return this == WhiteKnight || this == BlackKnight;
    }

    public boolean isBishop() {
        return this == WhiteBishop || this == BlackBishop;
    }

    public boolean isRook() {
        return this == WhiteRook || this == BlackRook;
    }

    public boolean isQueen() {
        return this == WhiteQueen || this == BlackQueen;
    }

    public boolean isKing() {
        return this == WhiteKing || this == BlackKing;
    }
}