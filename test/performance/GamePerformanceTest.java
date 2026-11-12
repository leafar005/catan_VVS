package performance;

import board.Board;
import etm.core.configuration.BasicEtmConfigurator;
import etm.core.configuration.EtmManager;
import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GamePerformanceTest - Pruebas no funcionales de rendimiento y profiling con JETM")
public class GamePerformanceTest {

    private static EtmMonitor monitor;

    @BeforeAll
    static void initMonitor() {
        BasicEtmConfigurator.configure();
        monitor = EtmManager.getEtmMonitor();
        monitor.start();
    }

    @AfterAll
    static void tearDownMonitor() {
        if (monitor != null) {
            StringWriter writer = new StringWriter();
            monitor.render(new SimpleTextRenderer(writer));
            System.out.println("\n========== INFORME DE RENDIMIENTO JETM ==========\n" + writer);
            monitor.stop();
        }
    }

    @Test
    @DisplayName("Rendimiento en la instanciación repetida del tablero (Board)")
    void profileBoardCreationPerformance() {
        long startTime = System.currentTimeMillis();
        int iterations = 100;

        for (int i = 0; i < iterations; i++) {
            EtmPoint point = monitor.createPoint("Board::Instantiation");
            try {
                Board board = new Board();
                assertNotNull(board.getTiles());
            } finally {
                point.collect();
            }
        }

        long totalTime = System.currentTimeMillis() - startTime;
        double avgTime = (double) totalTime / iterations;

        assertTrue(avgTime < 50.0, "La creación media del tablero debe ser inferior a 50 ms (obtenido: " + avgTime + " ms)");
    }

    @Test
    @DisplayName("Rendimiento en el reparto de recursos (Board.distributeResources)")
    void profileResourceDistributionPerformance() {
        Board board = new Board();
        long startTime = System.currentTimeMillis();
        int iterations = 500;

        for (int i = 0; i < iterations; i++) {
            int roll = (i % 11) + 2; // Tiradas de 2 a 12
            EtmPoint point = monitor.createPoint("Board::distributeResources");
            try {
                board.distributeResources(roll);
            } finally {
                point.collect();
            }
        }

        long totalTime = System.currentTimeMillis() - startTime;
        double avgTime = (double) totalTime / iterations;

        assertTrue(avgTime < 5.0, "El reparto medio de recursos debe ser inferior a 5 ms (obtenido: " + avgTime + " ms)");
    }

    @Test
    @DisplayName("Rendimiento de integración en un turno completo de juego (Game::FullTurnIntegration)")
    void profileFullTurnIntegrationPerformance() throws Exception {
        game.Player p1 = new game.Player("Alice", java.awt.Color.RED);
        game.Player p2 = new game.Player("Bob", java.awt.Color.BLUE);
        game.Player p3 = new game.Player("Charlie", java.awt.Color.GREEN);

        java.lang.reflect.Field grPlayersField = runner.GameRunner.class.getDeclaredField("players");
        grPlayersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.ArrayList<game.Player> grPlayers = (java.util.ArrayList<game.Player>) grPlayersField.get(null);
        grPlayers.clear();
        grPlayers.add(p1);
        grPlayers.add(p2);
        grPlayers.add(p3);

        java.util.ArrayList<game.Player> players = new java.util.ArrayList<>();
        players.add(p1);
        players.add(p2);
        players.add(p3);
        game.Game game = new game.Game(players);

        int iterations = 200;
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < iterations; i++) {
            EtmPoint point = monitor.createPoint("Game::FullTurnIntegration");
            try {
                p1.setNumberResourcesType("BRICK", 2);
                p1.setNumberResourcesType("LUMBER", 2);
                int roll = (i % 11) + 2;
                game.getBoard().distributeResources(roll);
                game.over();
            } finally {
                point.collect();
            }
        }

        long totalTime = System.currentTimeMillis() - startTime;
        double avgTime = (double) totalTime / iterations;

        assertTrue(avgTime < 10.0, "El tiempo medio por turno integrado debe ser inferior a 10 ms (obtenido: " + avgTime + " ms)");
    }
}
