package software.ulpgc.chess.architecture.domain.errors;

public enum ErrorCode {
    MissingData(400),
    UserDisconnected(403),
    RoomNotFound(404),
    RoomFull(409),
    AlreadyInRoom(409);

    private final int status;

    ErrorCode(int status) {
        this.status = status;
    }

    public int status() {
        return status;
    }
}