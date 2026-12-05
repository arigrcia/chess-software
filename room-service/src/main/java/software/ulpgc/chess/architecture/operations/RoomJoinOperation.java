package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;

public record RoomJoinOperation(RoomStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = required(input, "id");
        String player = required(input, "player");
        Room room = store.load(id)
                .orElseThrow(() -> new DomainException(ErrorCode.RoomNotFound, "No room with id " + id))
                .join(player);
        store.save(room);
        return Response.of(200, String.join(" ", room.players()));
    }

    private String required(Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing " + key));
    }
}