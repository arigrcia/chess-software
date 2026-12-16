package software.ulpgc.chess.architecture.domain.errors;

public enum ErrorCode {
    MissingData(400),
    InvalidMove(400),
    NotYourTurn(403),
    GameNotFound(404),
    RoomNotFound(404),
    RoomFull(409),
    GameExists(409);

    private final int status;

    ErrorCode(int status) {
        this.status = status;
    }

    public int status() {
        return status;
    }
}