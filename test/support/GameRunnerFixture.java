package support;

import game.Player;
import runner.GameRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** Aísla el estado estático que necesita el constructor de Game (issue #12). */
public final class GameRunnerFixture implements AutoCloseable {

    private static final Field PLAYERS = field("players");
    private static final Field INDEX = field("index");
    private static final Field CURRENT_PLAYER = field("currentPlayer");
    private static final Field NUMBER_PLAYERS = field("numberPlayers");
    private static final Field WINNER = field("winner");

    private final Object[] previousValues;

    public GameRunnerFixture(ArrayList<Player> players) {
        this(players, 0);
    }

    public GameRunnerFixture(ArrayList<Player> players, int index) {
        previousValues = new Object[] {
            read(PLAYERS), read(INDEX), read(CURRENT_PLAYER), read(NUMBER_PLAYERS), read(WINNER)
        };
        write(PLAYERS, players);
        write(INDEX, index);
        write(CURRENT_PLAYER, players.isEmpty() ? null : players.get(index));
        write(NUMBER_PLAYERS, players.size());
        write(WINNER, null);
    }

    public static ArrayList<Player> players(int count) {
        ArrayList<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player("Jugador " + i, null));
        }
        return players;
    }

    @Override
    public void close() {
        List<Field> fields = List.of(PLAYERS, INDEX, CURRENT_PLAYER, NUMBER_PLAYERS, WINNER);
        for (int i = 0; i < fields.size(); i++) {
            write(fields.get(i), previousValues[i]);
        }
    }

    private static Field field(String name) {
        try {
            Field field = GameRunner.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Campo de GameRunner: " + name, e);
        }
    }

    private static Object read(Field field) {
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void write(Field field, Object value) {
        try {
            field.set(null, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
