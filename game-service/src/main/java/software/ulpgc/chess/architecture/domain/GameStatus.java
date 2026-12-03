package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Position;

public enum GameStatus {
    InProgress,
    Checkmate,
    Stalemate;

    public static GameStatus of(Position position) {
        return new LegalMoves(position).all().isEmpty() ? Checkmate : InProgress;
    }
}