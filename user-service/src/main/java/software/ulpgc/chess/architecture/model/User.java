package software.ulpgc.chess.architecture.model;

public record User(String name, boolean connected) {

    public User {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A user needs a name");
        }
    }

    public static User register(String name) {
        return new User(name, false);
    }

    public User connect() {
        return new User(name, true);
    }

    public User disconnect() {
        return new User(name, false);
    }
}