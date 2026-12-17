package software.ulpgc.chess.infrastructure.swing;

import software.ulpgc.chess.architecture.model.Orientation;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.RoomGateway;
import software.ulpgc.chess.architecture.ports.UserGateway;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class Lobby {
    private static final String TITLE = "Chess";
    private static final String[] OPTIONS = {"Create room", "Join room", "Replay game"};
    private static final int WAIT_MILLISECONDS = 1000;
    private final UserGateway users;
    private final RoomGateway rooms;
    private final GameGateway games;
    private final List<Consumer<String>> actions = List.of(this::open, this::join, this::replay);

    public Lobby(UserGateway users, RoomGateway rooms, GameGateway games) {
        this.users = users;
        this.rooms = rooms;
        this.games = games;
    }

    public void start() {
        ask("Your name").ifPresent(name -> attempt(() -> enter(name)));
    }

    private void enter(String name) {
        users.connect(name);
        int choice = JOptionPane.showOptionDialog(null, "Hello " + name + ", what do you want to do?", TITLE,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, OPTIONS, OPTIONS[0]);
        Optional.of(choice)
                .filter(chosen -> chosen >= 0)
                .map(actions::get)
                .ifPresent(action -> action.accept(name));
    }

    private void open(String name) {
        String room = rooms.open(name);
        JFrame waiting = waitingFrame(room);
        Timer timer = new Timer(WAIT_MILLISECONDS, null);
        timer.addActionListener(event -> Optional.of(room)
                .filter(games::exists)
                .ifPresent(game -> {
                    timer.stop();
                    waiting.dispose();
                    play(game, name, Orientation.White);
                }));
        timer.start();
        waiting.setVisible(true);
    }

    private void join(String name) {
        ask("Room id").ifPresent(room -> {
            List<String> players = rooms.join(room, name);
            games.create(room, players.getFirst(), players.getLast());
            play(room, name, Orientation.Black);
        });
    }

    private void replay(String name) {
        ask("Game id").ifPresent(game -> attempt(() -> show(new ReplayFrame(games, game), name)));
    }

    private void play(String game, String name, Orientation orientation) {
        show(new ChessFrame(games, game, name, orientation), name);
    }

    private void show(JFrame frame, String name) {
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                users.disconnect(name);
            }
        });
        frame.setVisible(true);
    }

    private JFrame waitingFrame(String room) {
        JTextField id = new JTextField(room);
        id.setEditable(false);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JLabel("Share this room id and wait for your rival:"), BorderLayout.NORTH);
        panel.add(id, BorderLayout.CENTER);
        JFrame frame = new JFrame(TITLE + " - waiting");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private Optional<String> ask(String question) {
        return Optional.ofNullable(JOptionPane.showInputDialog(null, question, TITLE, JOptionPane.QUESTION_MESSAGE))
                .map(String::strip)
                .filter(answer -> !answer.isEmpty());
    }

    private void attempt(Runnable step) {
        try {
            step.run();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}