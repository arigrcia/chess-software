package software.ulpgc.chess.architecture.model;

import java.util.function.IntUnaryOperator;

public enum Orientation {
    White(index -> index),
    Black(index -> 7 - index);

    private final IntUnaryOperator mapping;

    Orientation(IntUnaryOperator mapping) {
        this.mapping = mapping;
    }

    public int orient(int index) {
        return mapping.applyAsInt(index);
    }
}