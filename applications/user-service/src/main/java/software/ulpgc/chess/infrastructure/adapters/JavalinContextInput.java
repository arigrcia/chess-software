package software.ulpgc.chess.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.Operation;

import java.util.Optional;

public record JavalinContextInput(Context context) implements Operation.Input {

    @Override
    public String get(String key) {
        return Optional.ofNullable(context.pathParamMap().get(key))
                .orElseGet(() -> context.queryParam(key));
    }
}