package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.Move;

public interface Rule {
    boolean check(Move move);
}