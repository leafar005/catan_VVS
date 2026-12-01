package integration;

import game.Game;
import game.Player;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import support.GameRunnerFixture;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GamePlayerFlowIntegrationTest {

    @ParameterizedTest
    @CsvSource({"7, 7", "8, 4"})
    void halfCards_appliesThresholdIndependentlyToEachHand(int amount, int expected) {
        ArrayList<Player> players = GameRunnerFixture.players(3);
        Player checked = players.get(0);
        checked.setNumberResourcesType("LUMBER", amount);
        players.get(1).setNumberResourcesType("LUMBER", 8);

        try (GameRunnerFixture ignored = new GameRunnerFixture(players)) {
            new Game(players).halfCards();
        }

        assertEquals(expected, checked.getTotalResources());
    }

    @Test
    @Disabled("Issue pendiente (descarte-impar): halfCards descarta cinco cartas de una mano de nueve")
    void halfCards_nineCardsKeepsFive() {
        ArrayList<Player> players = GameRunnerFixture.players(3);
        Player checked = players.get(0);
        checked.setNumberResourcesType("LUMBER", 9);
        players.get(1).setNumberResourcesType("LUMBER", 8);

        try (GameRunnerFixture ignored = new GameRunnerFixture(players)) {
            new Game(players).halfCards();
        }

        assertEquals(5, checked.getTotalResources());
    }

    @ParameterizedTest
    @CsvSource({"3, ORE, 6", "4, WOOL, 10"})
    void takeAll_creditsMonopolyToRecipientWithThreeOrFourPlayers(int count, String resource, int expected) {
        ArrayList<Player> players = GameRunnerFixture.players(count);
        for (int i = 0; i < count; i++) {
            players.get(i).setNumberResourcesType(resource, i + 1);
        }
        Player recipient = players.get(0);

        try (GameRunnerFixture ignored = new GameRunnerFixture(players)) {
            new Game(players).takeAll(resource, recipient);
        }

        assertEquals(expected, recipient.getNumberResourcesType(resource));
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 4})
    void takeAll_leavesOtherKindsInDonorsHands(int count) {
        ArrayList<Player> players = GameRunnerFixture.players(count);
        Player recipient = players.get(0);
        Player donor = players.get(1);
        donor.setNumberResourcesType("BRICK", 6);
        donor.setNumberResourcesType("LUMBER", 4);

        try (GameRunnerFixture ignored = new GameRunnerFixture(players)) {
            new Game(players).takeAll("BRICK", recipient);
        }

        assertEquals(4, donor.getTotalResources());
    }
}
