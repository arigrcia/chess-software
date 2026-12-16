package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.domain.errors.DomainException;
import software.ulpgc.chess.architecture.domain.errors.ErrorCode;
import software.ulpgc.chess.architecture.operations.NewUserOperation;
import software.ulpgc.chess.architecture.operations.Response;
import software.ulpgc.chess.architecture.operations.UserConnectOperation;
import software.ulpgc.chess.architecture.operations.UserDisconnectOperation;
import software.ulpgc.chess.architecture.operations.UserQueryOperation;
import software.ulpgc.chess.architecture.ports.UserStore;
import software.ulpgc.chess.infrastructure.adapters.MemoryUserStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UserOperationTest {

    private final UserStore store = new MemoryUserStore();
    private final Operation.Input alice = Map.of("name", "alice")::get;

    @Test
    @DisplayName("Registering a user answers 201 with the name")
    void registeringShouldAnswerCreated() {
        Response response = new NewUserOperation(store).execute(alice);

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.body()).isEqualTo("alice");
    }

    @Test
    @DisplayName("Registering the same name twice is rejected")
    void registeringTwiceShouldBeRejected() {
        new NewUserOperation(store).execute(alice);

        assertThatThrownBy(() -> new NewUserOperation(store).execute(alice))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.UserExists);
    }

    @Test
    @DisplayName("Registering without a name is rejected")
    void registeringWithoutNameShouldBeRejected() {
        assertThatThrownBy(() -> new NewUserOperation(store).execute(Map.<String, String>of()::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.MissingData);
    }

    @Test
    @DisplayName("Registering a name with symbols or spaces is rejected")
    void registeringNameWithSymbolsShouldBeRejected() {
        assertThatThrownBy(() -> new NewUserOperation(store).execute(Map.of("name", "a/b")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.InvalidName);
        assertThatThrownBy(() -> new NewUserOperation(store).execute(Map.of("name", "ana maria")::get))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.InvalidName);
    }

    @Test
    @DisplayName("A connected user is reported as connected")
    void connectedUserShouldBeReportedConnected() {
        new NewUserOperation(store).execute(alice);
        new UserConnectOperation(store).execute(alice);

        assertThat(new UserQueryOperation(store).execute(alice).body()).isEqualTo("true");
    }

    @Test
    @DisplayName("Connecting an unknown user is rejected")
    void connectingUnknownUserShouldBeRejected() {
        assertThatThrownBy(() -> new UserConnectOperation(store).execute(alice))
                .isInstanceOf(DomainException.class)
                .extracting(error -> ((DomainException) error).code())
                .isEqualTo(ErrorCode.UserNotFound);
    }

    @Test
    @DisplayName("A disconnected user is reported as disconnected")
    void disconnectedUserShouldBeReportedDisconnected() {
        new NewUserOperation(store).execute(alice);
        new UserConnectOperation(store).execute(alice);
        new UserDisconnectOperation(store).execute(alice);

        assertThat(new UserQueryOperation(store).execute(alice).body()).isEqualTo("false");
    }
}