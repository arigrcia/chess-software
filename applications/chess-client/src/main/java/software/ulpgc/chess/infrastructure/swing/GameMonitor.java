package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.GameState;
import software.ulpgc.chess.architecture.ports.GameGateway;

import javax.swing.Timer;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class GameMonitor {
    private static final int PERIOD_MILLISECONDS = 1000;
    private final GameGateway gateway;
    private final String game;
    private final List<Consumer<GameState>> observers = new CopyOnWriteArrayList<>();
    private final Timer timer = new Timer(PERIOD_MILLISECONDS, event -> refresh());

    public GameMonitor(GameGateway gateway, String game) {
        this.gateway = gateway;
        this.game = game;
    }

    public void subscribe(Consumer<GameState> observer) {
        observers.add(observer);
    }

    public void start() {
        refresh();
        timer.start();
    }

    public void refresh() {
        GameState state = gateway.load(game);
        observers.forEach(observer -> observer.accept(state));
    }
}