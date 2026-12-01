package performance;

import board.Board;
import board.EdgeLocation;
import board.Tile;
import board.VertexLocation;
import game.Player;
import org.junit.jupiter.api.Test;
import support.JetmMeasurements;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardPerformanceTest {

    @Test
    void boardCreation_meetsRnf01() {
        try (JetmMeasurements measurements = new JetmMeasurements()) {
            double average = measurements.averageMillis("RNF-01", () -> Board::new);
            assertTrue(average < 50.0, () -> "Media de creación de tablero: " + average + " ms");
        }
    }

    @Test
    void populatedResourceDistribution_meetsRnf02() {
        Board board = new Board();
        Player owner = new Player("Productor", null);
        VertexLocation settlement = new VertexLocation(2, 2, 0);
        board.placeStructureNoRoad(settlement, owner);
        board.placeStructureNoRoad(new VertexLocation(4, 4, 0), owner);
        int productiveRoll = board.getAdjacentTilesStructure(settlement).stream()
                .mapToInt(Tile::getNumber).filter(number -> number > 0).findFirst().orElseThrow();

        try (JetmMeasurements measurements = new JetmMeasurements()) {
            double average = measurements.averageMillis("RNF-02", () -> () -> board.distributeResources(productiveRoll));
            assertTrue(average < 5.0, () -> "Media de reparto de recursos: " + average + " ms");
        }
    }

    @Test
    void connectedSettlementPlacement_meetsRnf03() {
        try (JetmMeasurements measurements = new JetmMeasurements()) {
            double average = measurements.averageMillis("RNF-03", () -> {
                Board board = new Board();
                Player owner = new Player("Colono", null);
                VertexLocation target = new VertexLocation(3, 3, 0);
                board.getRoad(new EdgeLocation(3, 3, 0)).setOwner(owner);
                return () -> board.placeStructure(target, owner);
            });
            assertTrue(average < 5.0, () -> "Media de colocación de poblado: " + average + " ms");
        }
    }

    @Test
    void connectedRoadPlacement_meetsRnf04() {
        try (JetmMeasurements measurements = new JetmMeasurements()) {
            double average = measurements.averageMillis("RNF-04", () -> {
                Board board = new Board();
                Player owner = new Player("Constructor", null);
                board.placeStructureNoRoad(new VertexLocation(3, 3, 0), owner);
                EdgeLocation target = new EdgeLocation(3, 3, 1);
                return () -> board.placeRoad(target, owner);
            });
            assertTrue(average < 5.0, () -> "Media de colocación de carretera: " + average + " ms");
        }
    }
}
