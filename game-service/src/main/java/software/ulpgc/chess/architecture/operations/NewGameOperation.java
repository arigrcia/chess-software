package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.UUID;

public record NewGameOperation(GameStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = UUID.randomUUID().toString();
        store.save(id, "");
        return Response.of(201, id);
    }
}