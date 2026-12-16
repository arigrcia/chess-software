package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.ports.UserDirectory;

import java.util.Optional;

public record RoomJoinOperation(RoomStore store, UserDirectory users) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = required(input, "id");
        String player = Optional.of(required(input, "player"))
                .filter(users::isConnected)
                .orElseThrow(() -> new DomainException(ErrorCode.UserDisconnected, "Player is not connected"));
        Room room = store.load(id)
                .orElseThrow(() -> new DomainException(ErrorCode.RoomNotFound, "No room with id " + id));
        Optional.of(room)
                .filter(found -> !found.has(player))
                .orElseThrow(() -> new DomainException(ErrorCode.AlreadyInRoom, player + " is already in room " + id));
        Room joined = Optional.of(room)
                .filter(found -> !found.isFull())
                .map(found -> found.join(player))
                .orElseThrow(() -> new DomainException(ErrorCode.RoomFull, "Room " + id + " is full"));
        store.save(joined);
        return Response.of(200, String.join(" ", joined.players()));
    }

    private String required(Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing " + key));
    }
}