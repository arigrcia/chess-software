package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Arrays;
import java.util.Optional;

public record MoveOperation(GameStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = required(input, "id");
        Move move = Move.of(required(input, "move"));
        String moves = store.load(id)
                .orElseThrow(() -> new DomainException(ErrorCode.GameNotFound, "No game with id " + id));
        Optional.of(move)
                .filter(new MoveValidator(gameOf(moves).current())::isValid)
                .orElseThrow(() -> new DomainException(ErrorCode.InvalidMove, "Illegal move " + move));
        String updated = (moves + " " + move).strip();
        store.save(id, updated);
        return Response.of(200, updated);
    }

    private String required(Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing " + key));
    }

    private Game gameOf(String moves) {
        return Arrays.stream(moves.split(" "))
                .filter(move -> !move.isBlank())
                .map(Move::of)
                .reduce(Game.start(), Game::play, (previous, next) -> next);
    }
}