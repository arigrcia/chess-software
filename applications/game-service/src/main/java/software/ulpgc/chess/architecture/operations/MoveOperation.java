package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.GameRecord;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Optional;

public record MoveOperation(GameStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = required(input, "id");
        Move move = Move.of(required(input, "move"));
        String player = required(input, "player");
        GameRecord game = store.load(id)
                .orElseThrow(() -> new DomainException(ErrorCode.GameNotFound, "No game with id " + id));
        Optional.of(game.playerToMove())
                .filter(player::equals)
                .orElseThrow(() -> new DomainException(ErrorCode.NotYourTurn, "It is not the turn of " + player));
        GameRecord updated = Optional.of(move)
                .filter(new MoveValidator(game.game().current())::isValid)
                .map(game::play)
                .orElseThrow(() -> new DomainException(ErrorCode.InvalidMove, "Illegal move " + move.from().value() + " -> " + move.to().value()));
        store.save(updated);
        return Response.of(200, String.join(" ", updated.moves()));
    }

    private String required(Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing " + key));
    }
}