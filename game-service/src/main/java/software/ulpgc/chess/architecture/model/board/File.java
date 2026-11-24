package software.ulpgc.chess.architecture.model.board;

import java.util.Arrays;

public enum File {
    A('a'), B('b'), C('c'), D('d'), E('e'), F('f'), G('g'), H('h');

    private final char symbol;

    File(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public static File of(char value) {
        return Arrays.stream(File.values())
                .filter(file -> file.symbol == value)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid file: " + value));
    }
}