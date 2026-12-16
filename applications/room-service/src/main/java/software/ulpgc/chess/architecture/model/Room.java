package software.ulpgc.chess.architecture.model;

import java.util.ArrayList;
import java.util.List;

public record Room(String id, List<String> players) {

    public Room {
        if (id == null || players == null || players.isEmpty()) {
            throw new IllegalArgumentException("A room needs an id and at least one player");
        }
        players = List.copyOf(players);
    }

    public static Room open(String id, String owner) {
        return new Room(id, List.of(owner));
    }

    public Room join(String player) {
        List<String> players = new ArrayList<>(this.players);
        players.add(player);
        return new Room(id, players);
    }

    public boolean has(String player) {
        return players.contains(player);
    }

    public boolean isFull() {
        return players.size() == 2;
    }
}