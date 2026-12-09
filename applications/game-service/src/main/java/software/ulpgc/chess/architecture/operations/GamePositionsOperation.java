package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.ports.BoardSerializer;
import software.ulpgc.chess.architecture.ports.GameStore;
import software.ulpgc.chess.architecture.ports.ViewSerializer;

import java.util.Optional;
import java.util.stream.StreamSupport;

public record GamePositionsOperation(GameStore store, BoardSerializer boards, ViewSerializer views) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = Optional.ofNullable(input.get("id"))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "A game id is required"));
        return store.load(id)
                .map(game -> StreamSupport.stream(game.game().spliterator(), false)
                        .map(Position::board)
                        .map(boards::serialize)
                        .toList())
                .map(positions -> Response.of(200, views.serialize(positions)))
                .orElseThrow(() -> new DomainException(ErrorCode.GameNotFound, "No game with id " + id));
    }
}