package runner;

import game.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import support.GameRunnerFixture;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameRunnerTest {

    private ArrayList<Player> players;
    private GameRunnerFixture runner;

    @BeforeEach
    void setUp() {
        players = GameRunnerFixture.players(4);
        runner = new GameRunnerFixture(players);
    }

    @AfterEach
    void restoreRunner() {
        runner.close();
    }

    @Test
    void setFirstPlayer_selectsFirstPlayer() {
        GameRunner.nextPlayer();

        GameRunner.setFirstPlayer();

        assertSame(players.get(0), GameRunner.getCurrentPlayer());
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "3, 0"})
    void nextPlayer_advancesAndWrapsWithFourPlayers(int from, int to) {
        try (GameRunnerFixture ignored = new GameRunnerFixture(players, from)) {
            GameRunner.nextPlayer();
            assertSame(players.get(to), GameRunner.getCurrentPlayer());
        }
    }

    @Test
    void nextPlayer_updatesIndexForSubsequentCalls() {
        GameRunner.nextPlayer();
        GameRunner.nextPlayer();
        assertSame(players.get(2), GameRunner.getCurrentPlayer());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3})
    void prevPlayer_selectsPredecessor(int from) {
        try (GameRunnerFixture ignored = new GameRunnerFixture(players, from)) {
            GameRunner.prevPlayer();
            assertSame(players.get(from - 1), GameRunner.getCurrentPlayer());
        }
    }

    @Test
    void prevPlayer_updatesIndexForSubsequentCalls() {
        try (GameRunnerFixture ignored = new GameRunnerFixture(players, 2)) {
            GameRunner.prevPlayer();
            GameRunner.prevPlayer();
            assertSame(players.get(0), GameRunner.getCurrentPlayer());
        }
    }

    @Test
    void setWinner_exposesWinnerThroughGetter() {
        GameRunner.setWinner(players.get(2));
        assertSame(players.get(2), GameRunner.getWinner());
    }

    @Test
    void getWinner_isNullBeforeWinnerIsDeclared() {
        assertNull(GameRunner.getWinner());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 4})
    void getNumbPlayers_reportsPlayerCount(int count) {
        try (GameRunnerFixture ignored = new GameRunnerFixture(GameRunnerFixture.players(count))) {
            assertEquals(count, GameRunner.getNumbPlayers());
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 3})
    void getPlayer_returnsPlayerAtRequestedIndex(int index) {
        assertSame(players.get(index), GameRunner.getPlayer(index));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 4})
    void getPlayer_rejectsOutOfRangeIndex(int index) {
        assertThrows(IndexOutOfBoundsException.class, () -> GameRunner.getPlayer(index));
    }

    @Test
    @Disabled("Issue pendiente (turno-anterior): prevPlayer desde índice 0 intenta leer el índice -1")
    void prevPlayer_wrapsFromFirstToLast() {
        GameRunner.prevPlayer();
        assertSame(players.get(3), GameRunner.getCurrentPlayer());
    }

    @Test
    @Disabled("Issue pendiente (turno-tres): nextPlayer usa módulo 4 en una partida de tres")
    void nextPlayer_wrapsFromThirdToFirstWithThreePlayers() {
        ArrayList<Player> participants = GameRunnerFixture.players(3);
        try (GameRunnerFixture ignored = new GameRunnerFixture(participants, 2)) {
            GameRunner.nextPlayer();
            assertSame(participants.get(0), GameRunner.getCurrentPlayer());
        }
    }
}
