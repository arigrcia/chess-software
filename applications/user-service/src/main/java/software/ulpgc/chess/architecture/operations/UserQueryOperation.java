package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.ports.UserStore;

import java.util.Optional;

public record UserQueryOperation(UserStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String name = Optional.ofNullable(input.get("name"))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing name"));
        return store.load(name)
                .map(user -> Response.of(200, String.valueOf(user.connected())))
                .orElseThrow(() -> new DomainException(ErrorCode.UserNotFound, "No user called " + name));
    }
}