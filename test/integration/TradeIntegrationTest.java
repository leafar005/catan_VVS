package integration;

import board.VertexLocation;
import game.Game;
import game.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import support.GameRunnerFixture;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TradeIntegrationTest {

    private GameRunnerFixture runner;
    private Game game;
    private Player buyer;
    private Player seller;

    @BeforeEach
    void setUp() {
        ArrayList<Player> players = GameRunnerFixture.players(3);
        buyer = players.get(0);
        seller = players.get(1);
        runner = new GameRunnerFixture(players);
        game = new Game(players);
    }

    @AfterEach
    void restoreRunner() {
        runner.close();
    }

    private int tradeAt(int x, int y, int amount) {
        VertexLocation settlement = new VertexLocation(x, y, 0);
        if (!game.getBoard().placeStructureNoRoad(settlement, buyer)) {
            throw new IllegalStateException("El vértice de preparación debe estar libre");
        }
        buyer.setNumberResourcesType("BRICK", 8);
        ArrayList<String> offer = new ArrayList<>(Collections.nCopies(amount, "BRICK"));
        return game.npcTrade(buyer, "ORE", offer);
    }

    @ParameterizedTest
    @CsvSource({"4, 1, 2", "5, 4, 3", "3, 3, 4"})
    void npcTrade_creditsOneOreUsingPortGrantedByBoard(int x, int y, int amount) {
        tradeAt(x, y, amount);

        assertEquals(1, buyer.getNumberResourcesType("ORE"));
    }

    @ParameterizedTest
    @CsvSource({"4, 1, 2", "5, 4, 3", "3, 3, 4"})
    void npcTrade_debitsExactCostUsingPortGrantedByBoard(int x, int y, int amount) {
        tradeAt(x, y, amount);

        assertEquals(8 - amount, buyer.getNumberResourcesType("BRICK"));
    }

    @Test
    @Disabled("Issue #47: npcTrade rechaza el ratio 4:1 si hay puerto genérico")
    void npcTrade_acceptsBankRatioWithGenericPort() {
        assertEquals(0, tradeAt(5, 4, 4));
    }

    @ParameterizedTest
    @CsvSource({"4, 1, 1", "5, 4, 2", "3, 3, 3"})
    void npcTrade_rejectsOffersOneUnitBelowApplicableRatio(int x, int y, int amount) {
        assertEquals(2, tradeAt(x, y, amount));
    }

    @ParameterizedTest
    @CsvSource({"true, BRICK, 1", "false, BRICK, 2", "true, ORE, 2", "false, ORE, 0"})
    void playerTrade_transfersEachOfferedResourceInBothDirections(boolean buyerSide, String resource, int expected) {
        buyer.setNumberResourcesType("BRICK", 3);
        seller.setNumberResourcesType("ORE", 2);

        game.playerTrade(buyer, seller, new ArrayList<>(List.of("BRICK", "BRICK")),
                new ArrayList<>(List.of("ORE", "ORE")));

        assertEquals(expected, (buyerSide ? buyer : seller).getNumberResourcesType(resource));
    }

    @ParameterizedTest
    @CsvSource({"1, 2", "2, 1"})
    void playerTrade_preservesBuyerStockWhenOneOfferIsUnfunded(int brick, int ore) {
        buyer.setNumberResourcesType("BRICK", brick);
        seller.setNumberResourcesType("ORE", ore);

        game.playerTrade(buyer, seller, new ArrayList<>(List.of("BRICK", "BRICK")),
                new ArrayList<>(List.of("ORE", "ORE")));

        assertEquals(brick, buyer.getNumberResourcesType("BRICK"));
    }
}
