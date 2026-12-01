package performance;

import board.EdgeLocation;
import board.VertexLocation;
import game.Game;
import game.Player;
import org.junit.jupiter.api.Test;
import support.GameRunnerFixture;
import support.JetmMeasurements;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GameIntegrationPerformanceTest {

    @Test
    void turnWithPurchaseAndPlacement_meetsRnf05() {
        ArrayList<Player> players = GameRunnerFixture.players(3);
        VertexLocation settlement = new VertexLocation(3, 3, 0);
        EdgeLocation road = new EdgeLocation(3, 3, 1);

        try (GameRunnerFixture ignored = new GameRunnerFixture(players);
                JetmMeasurements measurements = new JetmMeasurements()) {
            double average = measurements.averageMillis("RNF-05", () -> {
                players.clear();
                players.addAll(GameRunnerFixture.players(3));
                Player active = players.get(0);
                Game game = new Game(players);
                active.setNumberResourcesType("BRICK", 2);
                active.setNumberResourcesType("LUMBER", 2);
                game.getBoard().placeStructureNoRoad(settlement, active);

                return () -> {
                    game.roll(active);
                    game.buyRoad(active);
                    game.placeRoad(active, road);
                    game.over();
                };
            });
            assertTrue(average < 10.0, () -> "Media del turno integrado: " + average + " ms");
        }
    }

    @Test
    void specializedPortTrade_meetsRnf06() {
        ArrayList<Player> players = GameRunnerFixture.players(3);
        Player trader = players.get(0);
        VertexLocation port = new VertexLocation(4, 1, 0);

        try (GameRunnerFixture ignored = new GameRunnerFixture(players);
                JetmMeasurements measurements = new JetmMeasurements()) {
            Game game = new Game(players);
            game.getBoard().placeStructureNoRoad(port, trader);

            double average = measurements.averageMillis("RNF-06", () -> {
                trader.setNumberResourcesType("BRICK", 2);
                trader.setNumberResourcesType("ORE", 0);
                ArrayList<String> offer = new ArrayList<>(List.of("BRICK", "BRICK"));
                return () -> game.npcTrade(trader, "ORE", offer);
            });
            assertTrue(average < 5.0, () -> "Media de comercio marítimo: " + average + " ms");
        }
    }
}
