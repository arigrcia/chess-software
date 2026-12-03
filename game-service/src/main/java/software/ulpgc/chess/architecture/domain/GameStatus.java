package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;

public enum GameStatus {
    InProgress,
    Checkmate,
    Stalemate;

    public static GameStatus of(Position position) {
        return new LegalMoves(position).all().isEmpty() ? endingOf(position) : InProgress;
    }

    private static GameStatus endingOf(Position position) {
        return isInCheck(position) ? Checkmate : Stalemate;
    }

    private static boolean isInCheck(Position position) {
        Color side = position.sideToMove();
        return position.find(Piece.of(side, 'k'))
                .map(king -> new AttackDetector(position).isAttacked(king, side.opposite()))
                .orElse(false);
    }
}