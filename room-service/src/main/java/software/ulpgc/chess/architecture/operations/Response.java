package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;

import java.nio.charset.StandardCharsets;

public record Response(int status, byte[] result) implements Operation.Output {

    public Response {
        result = result.clone();
    }

    public static Response of(int status, String body) {
        return new Response(status, body.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public byte[] result() {
        return result.clone();
    }

    public String body() {
        return new String(result, StandardCharsets.UTF_8);
    }
}