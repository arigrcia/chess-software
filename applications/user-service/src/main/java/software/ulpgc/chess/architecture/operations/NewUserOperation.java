package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.UserStore;

import java.util.Optional;
import java.util.regex.Pattern;

public record NewUserOperation(UserStore store) implements Operation {
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]+");

    @Override
    public Response execute(Input input) {
        String name = Optional.ofNullable(input.get("name"))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing name"));
        Optional.of(name)
                .filter(candidate -> VALID_NAME.matcher(candidate).matches())
                .orElseThrow(() -> new DomainException(ErrorCode.InvalidName, "A name can only have letters, digits, - and _"));
        User user = Optional.of(name)
                .filter(candidate -> store.load(candidate).isEmpty())
                .map(User::register)
                .orElseThrow(() -> new DomainException(ErrorCode.UserExists, "User " + name + " already exists"));
        store.save(user);
        return Response.of(201, user.name());
    }
}