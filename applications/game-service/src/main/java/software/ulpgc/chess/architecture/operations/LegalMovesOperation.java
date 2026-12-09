package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.LegalMoves;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.GameStore;

import java.util.Optional;
import java.util.stream.Collectors;

public record LegalMovesOperation(GameStore store) implements Operation {

    @Override
    public Response execute(Input input) {
        String id = required(input, "id");
        Square from = Square.of(required(input, "from"));
        return store.load(id)
                .map(game -> new LegalMoves(game.game().current()).all().stream()
                        .filter(move -> move.from().equals(from))
                        .map(move -> move.to().value())
                        .collect(Collectors.joining(" ")))
                .map(destinations -> Response.of(200, destinations))
                .orElseThrow(() -> new DomainException(ErrorCode.GameNotFound, "No game with id " + id));
    }

    private String required(Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .orElseThrow(() -> new DomainException(ErrorCode.MissingData, "Missing " + key));
    }
}