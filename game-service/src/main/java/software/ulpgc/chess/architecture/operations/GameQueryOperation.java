package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Optional;

public record GameQueryOperation(GameStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = Optional.ofNullable(input.get("id"))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "A game id is required"));
        return store.load(id)
                .map(game -> Response.of(200, String.join(" ", game.moves())))
                .orElseThrow(() -> new DomainException(ErrorCode.GameNotFound, "No game with id " + id));
    }
}