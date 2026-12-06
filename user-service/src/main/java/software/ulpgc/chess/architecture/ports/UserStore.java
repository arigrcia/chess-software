package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.User;

import java.util.Optional;

public interface UserStore {

    Optional<User> load(String name);

    void save(User user);
}