package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.operations.NewRoomOperation;
import software.ulpgc.chess.architecture.operations.RoomJoinOperation;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.ports.UserDirectory;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;

public record RoomServer(RoomStore store, UserDirectory users) {

    public Javalin start(int port) {
        return Javalin.create(this::configure).start(port);
    }

    private void configure(JavalinConfig config) {
        config.routes.post("/rooms", context -> execute(context, new NewRoomOperation(store, users)));
        config.routes.post("/rooms/{id}/players", context -> execute(context, new RoomJoinOperation(store, users)));
        config.routes.exception(DomainException.class, (error, context) -> context.status(error.code().status()).result(error.getMessage()));
    }

    private void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status()).result(output.result());
    }
}