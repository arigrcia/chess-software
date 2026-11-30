package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

public record PawnMovementRule(Position position) implements PieceMovementRule {

    @Override
    public boolean appliesTo(Piece piece) {
        return piece.isPawn();
    }

    @Override
    public boolean followsPattern(Move move) {
        return isAdvance(move) || isDiagonalCapture(move);
    }

    private boolean isAdvance(Move move) {
        return move.fileDistance() == 0 && (isSingleStep(move) || isDoubleStep(move)) && isFreeAhead(move);
    }

    private boolean isDiagonalCapture(Move move) {
        return move.fileDistance() == 1 && isSingleStep(move) && position.board().pieceAt(move.to()).isPresent();
    }

    private boolean isSingleStep(Move move) {
        return forwardSteps(move) == 1;
    }

    private boolean isDoubleStep(Move move) {
        return forwardSteps(move) == 2 && isOnStartingRank(move.from());
    }

    private boolean isFreeAhead(Move move) {
        return position.board().isPathClear(move.from(), move.to())
                && position.board().pieceAt(move.to()).isEmpty();
    }

    private int forwardSteps(Move move) {
        int steps = move.to().rankIndex() - move.from().rankIndex();
        return colorAt(move.from()) == Color.White ? steps : -steps;
    }

    private boolean isOnStartingRank(Square square) {
        return square.rank() == (colorAt(square) == Color.White ? Rank.Two : Rank.Seven);
    }

    private Color colorAt(Square square) {
        return position.board().pieceAt(square)
                .map(Piece::color)
                .orElseThrow();
    }
}