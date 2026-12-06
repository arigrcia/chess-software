package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.User;
import software.ulpgc.chess.architecture.ports.UserStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryUserStore implements UserStore {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public Optional<User> load(String name) {
        return Optional.ofNullable(users.get(name));
    }

    @Override
    public void save(User user) {
        users.put(user.name(), user);
    }
}