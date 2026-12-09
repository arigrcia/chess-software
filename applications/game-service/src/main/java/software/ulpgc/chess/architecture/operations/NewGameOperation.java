package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public record NewGameOperation(GameStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = Optional.ofNullable(input.get("id")).orElseGet(() -> UUID.randomUUID().toString());
        store.load(id).ifPresent(existing -> {
            throw new DomainException(ErrorCode.GameExists, "Game " + id + " already exists");
        });
        GameRecord game = GameRecord.start(
                id,
                required(input, "white"),
                required(input, "black"),
                Instant.now().toString());
        store.save(game);
        return Response.of(201, game.id());
    }

    private String required(Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing " + key));
    }
}