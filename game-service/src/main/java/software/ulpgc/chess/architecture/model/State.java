package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;

import java.util.EnumSet;
import java.util.Set;

public record State(Color side, Set<CastlingRight> castlingRights) {

    public State {
        if (side == null || castlingRights == null) {
            throw new IllegalArgumentException("A state needs a side to move and its castling rights");
        }
        castlingRights = Set.copyOf(castlingRights);
    }

    public static State initial() {
        return new State(Color.White, EnumSet.allOf(CastlingRight.class));
    }

    public State nextTurn() {
        return new State(side.opposite(), castlingRights);
    }
}