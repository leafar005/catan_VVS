package integration;

import board.DevCard;
import game.Game;
import game.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import support.GameRunnerFixture;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameDeckIntegrationTest {

    private GameRunnerFixture runner;
    private Game game;
    private Player buyer;

    @BeforeEach
    void setUp() {
        ArrayList<Player> players = GameRunnerFixture.players(3);
        buyer = players.get(0);
        runner = new GameRunnerFixture(players);
        game = new Game(players);
        buyer.setNumberResourcesType("ORE", 1);
        buyer.setNumberResourcesType("WOOL", 1);
        buyer.setNumberResourcesType("GRAIN", 1);
    }

    @AfterEach
    void restoreRunner() {
        runner.close();
    }

    @Test
    void buyDevCard_withFundsAndAvailableCardsSucceeds() {
        assertEquals(0, game.buyDevCard(buyer));
    }

    @Test
    void purchaseAndDeliverySequenceAddsTheDrawnCardToHand() {
        game.buyDevCard(buyer);
        // Secuencia actual de SideBar: Game cobra y la interfaz entrega la carta.
        DevCard drawn = game.getDeck().draw();
        buyer.addDevCard(drawn);

        assertEquals(1, buyer.getDevCardsType(drawn.getType()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Road building", "Year of plenty"})
    void drawnProgressCardsCanBeFoundAndCountedUsingTheirDeckNames(String subtype) {
        while (!game.getDeck().isEmpty()) {
            buyer.addDevCard(game.getDeck().draw());
        }

        assertEquals(2, buyer.getDevCardsType(subtype));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Road building", "Year of plenty"})
    void drawnProgressCardsCanBeRemovedUsingTheirDeckNames(String subtype) {
        while (!game.getDeck().isEmpty()) {
            buyer.addDevCard(game.getDeck().draw());
        }
        buyer.removeCard(subtype);

        assertEquals(1, buyer.getDevCardsType(subtype));
    }

    @Test
    @Disabled("Issue #16: la compra debe entregar la carta desde Game, sin depender de SideBar")
    void buyDevCard_deliversOneCardWithoutAnyGuiCall() {
        game.buyDevCard(buyer);

        int handSize = buyer.getDevCardsType("Knight") + buyer.getDevCardsType("Victory Point")
                + buyer.getDevCardsType("Progress");
        assertEquals(1, handSize);
    }

    @Test
    @Disabled("Issue pendiente (baraja-vacia): buyDevCard cobra aunque la baraja esté vacía")
    void buyDevCard_emptyDeckPreservesTotalResources() {
        for (int i = 0; i < 25; i++) {
            game.getDeck().draw();
        }
        for (String resource : new String[] {"BRICK", "WOOL", "ORE", "GRAIN", "LUMBER"}) {
            buyer.setNumberResourcesType(resource, 5);
        }
        int before = buyer.getTotalResources();

        game.buyDevCard(buyer);

        assertEquals(before, buyer.getTotalResources());
    }
}
