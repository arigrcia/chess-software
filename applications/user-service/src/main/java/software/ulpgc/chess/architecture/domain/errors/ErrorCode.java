package software.ulpgc.chess.architecture.domain.errors;

public enum ErrorCode {
    MissingData(400),
    InvalidName(400),
    UserNotFound(404),
    UserExists(409);

    private final int status;

    ErrorCode(int status) {
        this.status = status;
    }

    public int status() {
        return status;
    }
}