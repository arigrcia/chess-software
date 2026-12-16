package software.ulpgc.chess.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.operations.GamePositionsOperation;
import software.ulpgc.chess.architecture.operations.GameQueryOperation;
import software.ulpgc.chess.architecture.operations.LegalMovesOperation;
import software.ulpgc.chess.architecture.operations.MoveOperation;
import software.ulpgc.chess.architecture.operations.NewGameOperation;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.infrastructure.adapters.FenBoardSerializer;
import software.ulpgc.chess.infrastructure.adapters.GsonViewSerializer;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;

public record GameServer(GameStore store) {

    public Javalin start(int port) {
        return Javalin.create(this::configure).start(port);
    }

    private void configure(JavalinConfig config) {
        config.routes.post("/games", context -> execute(context, new NewGameOperation(store)));
        config.routes.get("/games/{id}", context -> execute(context, new GameQueryOperation(store, new FenBoardSerializer(), new GsonViewSerializer())));
        config.routes.post("/games/{id}/moves", context -> execute(context, new MoveOperation(store)));
        config.routes.get("/games/{id}/moves", context -> execute(context, new LegalMovesOperation(store)));
        config.routes.get("/games/{id}/positions", context -> execute(context, new GamePositionsOperation(store, new FenBoardSerializer(), new GsonViewSerializer())));
        config.routes.exception(DomainException.class, (error, context) -> context.status(error.code().status()).result(error.getMessage()));
        config.routes.exception(IllegalArgumentException.class, (error, context) -> context.status(400).result(error.getMessage()));
    }

    private void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.status(output.status()).result(output.result());
    }
}