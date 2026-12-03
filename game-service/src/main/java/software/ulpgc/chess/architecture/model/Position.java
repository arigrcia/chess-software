package software.ulpgc.chess.architecture.model;

public record Position(Board board, State state) {

    public Position {
        if (board == null || state == null) {
            throw new IllegalArgumentException("A position needs a board and a state");
        }
    }

    public static Position startingPosition() {
        return new Position(Board.startingPosition(), State.initial());
    }

    public Position play(Move move) {
        return new Position(board.next(move.from(), move.to()), state.nextTurn());
    }
}