package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.ports.UserDirectory;

import java.util.Optional;
import java.util.UUID;

public record NewRoomOperation(RoomStore store, UserDirectory users) implements Operation {

    @Override
    public Response execute(Input input) {
        String player = Optional.ofNullable(input.get("player"))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing player"));
        Room room = Optional.of(player)
                .filter(users::isConnected)
                .map(owner -> Room.open(UUID.randomUUID().toString(), owner))
                .orElseThrow(() -> new DomainException(ErrorCode.UserDisconnected, player + " is not connected"));
        store.save(room);
        return Response.of(201, room.id());
    }
}