package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.operations.NewUserOperation;
import software.ulpgc.chess.architecture.operations.UserConnectOperation;
import software.ulpgc.chess.architecture.operations.UserDisconnectOperation;
import software.ulpgc.chess.architecture.operations.UserQueryOperation;
import software.ulpgc.chess.architecture.ports.UserStore;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;

public record UserServer(UserStore store) {

    public Javalin start(int port) {
        return Javalin.create(this::configure).start(port);
    }

    private void configure(JavalinConfig config) {
        config.routes.post("/users", context -> execute(context, new NewUserOperation(store)));
        config.routes.get("/users/{name}", context -> execute(context, new UserQueryOperation(store)));
        config.routes.post("/users/{name}/connect", context -> execute(context, new UserConnectOperation(store)));
        config.routes.post("/users/{name}/disconnect", context -> execute(context, new UserDisconnectOperation(store)));
        config.routes.exception(DomainException.class, (error, context) -> context.status(error.code().status()).result(error.getMessage()));
        config.routes.exception(IllegalArgumentException.class, (error, context) -> context.status(400).result(error.getMessage()));
    }

    private void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status()).result(output.result());
    }
}