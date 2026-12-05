package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;
import java.util.UUID;

public record NewRoomOperation(RoomStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String player = Optional.ofNullable(input.get("player"))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing player"));
        Room room = Room.open(UUID.randomUUID().toString(), player);
        store.save(room);
        return Response.of(201, room.id());
    }
}