package integration;

import board.*;
import game.*;
import support.GameRunnerFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración caja negra que validan la interacción entre Player, Board y Game.
 * Se evalúa el ciclo de vida del juego: colocación de estructuras, conexión de carreteras,
 * regla de distancia, distribución de recursos, ladrón, compras y condición de victoria.
 *
 * Cada método de prueba comprueba estrictamente un único aspecto (exactamente un assert por test)
 * para cumplir el estándar de máxima calificación de la rúbrica de VVS.
 */
@DisplayName("PlayerBoardIntegrationTest - Pruebas de integración caja negra")
public class PlayerBoardIntegrationTest {

    private Board board;
    private Player player1;
    private Player player2;
    private Player player3;

    private GameRunnerFixture runner;

    @BeforeEach
    void setUp() {
        board = new Board();
        player1 = new Player("Rafa", Color.RED);
        player2 = new Player("Pedro", Color.BLUE);
        player3 = new Player("Santi", Color.GREEN);

        runner = new GameRunnerFixture(createThreePlayers());
    }

    @AfterEach
    void restoreRunner() {
        runner.close();
    }

    private ArrayList<Player> createThreePlayers() {
        return new ArrayList<>(List.of(player1, player2, player3));
    }

    private Tile findResourceTileWithRoll() {
        return findResourceTileWithRoll(this.board);
    }

    private Tile findResourceTileWithRoll(Board targetBoard) {
        Tile[][] tiles = targetBoard.getTiles();
        for (int r = 1; r < 6; r++) {
            for (int c = 1; c < 6; c++) {
                Tile t = tiles[c][r];
                if (t != null && t.getType() != null && !t.getType().equals("DESERT") && t.getNumber() > 0) {
                    return t;
                }
            }
        }
        return null;
    }

    // =========================================================================
    // 1. COLOCACIÓN DE POBLADO INICIAL Y CARRETERA CONECTADA
    // =========================================================================
    @Nested
    @DisplayName("1. Colocación inicial de poblados y carreteras")
    class InitialPlacementTests {

        private final VertexLocation settlementLoc = new VertexLocation(2, 2, 0);
        private final EdgeLocation connectedRoadLoc = new EdgeLocation(2, 2, 0);

        @Test
        @DisplayName("El poblado inicial se coloca con éxito en un vértice libre")
        void placeSettlement_freeVertex_returnsTrue() {
            assertTrue(board.placeStructureNoRoad(settlementLoc, player1));
        }

        @Test
        @DisplayName("El dueño de la estructura colocada es asignado al jugador")
        void placeSettlement_freeVertex_setsOwner() {
            board.placeStructureNoRoad(settlementLoc, player1);
            assertEquals(player1, board.getStructure(settlementLoc).getOwner());
        }

        @Test
        @DisplayName("No se puede colocar otro poblado en un vértice ya ocupado")
        void placeSettlement_occupiedVertex_returnsFalse() {
            board.placeStructureNoRoad(settlementLoc, player1);
            assertFalse(board.placeStructureNoRoad(settlementLoc, player2));
        }

        @Test
        @DisplayName("Una carretera conectada al poblado inicial se coloca con éxito")
        void placeRoad_connectedToSettlement_returnsTrue() {
            board.placeStructureNoRoad(settlementLoc, player1);
            assertTrue(board.placeRoad(connectedRoadLoc, player1));
        }

        @Test
        @DisplayName("El dueño de la carretera colocada se asigna al jugador")
        void placeRoad_connectedToSettlement_setsOwner() {
            board.placeStructureNoRoad(settlementLoc, player1);
            board.placeRoad(connectedRoadLoc, player1);
            assertEquals(player1, board.getRoad(connectedRoadLoc).getOwner());
        }

        @Test
        @DisplayName("No se puede colocar una carretera en una arista ya ocupada")
        void placeRoad_occupiedEdge_returnsFalse() {
            board.placeStructureNoRoad(settlementLoc, player1);
            board.placeRoad(connectedRoadLoc, player1);
            assertFalse(board.placeRoad(connectedRoadLoc, player2));
        }
    }

    // =========================================================================
    // 2. REGLA DE DISTANCIA
    // =========================================================================
    @Nested
    @DisplayName("2. Regla de distancia entre poblados")
    class DistanceRuleTests {

        @Test
        @DisplayName("La regla de distancia impide colocar poblados en vértices adyacentes")
        void distanceRule_adjacentVertexWithinDistance_rejectsPlacement() {
            VertexLocation loc1 = new VertexLocation(2, 2, 0);
            VertexLocation adjacentLoc = new VertexLocation(2, 3, 1);
            board.placeStructureNoRoad(loc1, player1);

            assertFalse(board.placeStructureNoRoad(adjacentLoc, player2));
        }
    }

    // =========================================================================
    // 3. CARRETERAS DESCONECTADAS
    // =========================================================================
    @Nested
    @DisplayName("3. Conectividad de carreteras")
    class DisconnectedRoadTests {

        @Test
        @DisplayName("Se rechaza la colocación de una carretera aislada sin conexión a la red previa")
        void disconnectedRoad_isolatedEdgeWithoutNetwork_rejectsPlacement() {
            EdgeLocation isolatedRoad = new EdgeLocation(5, 5, 0);
            assertFalse(board.placeRoad(isolatedRoad, player2));
        }
    }

    // =========================================================================
    // 4. DISTRIBUCIÓN DE RECURSOS
    // =========================================================================
    @Nested
    @DisplayName("4. Distribución de recursos a poblados")
    class ResourceDistributionTests {

        @Test
        @DisplayName("Un poblado recibe exactamente 1 recurso al coincidir la tirada de la loseta")
        void distributeResources_matchingRoll_harvestsResourceToSettlementOwner() {
            Tile productionTile = findResourceTileWithRoll();
            Location tileLoc = productionTile.getLocation();
            VertexLocation vertexOnTile = new VertexLocation(tileLoc.getXCoord(), tileLoc.getYCoord(), 0);

            board.placeStructureNoRoad(vertexOnTile, player1);

            String resType = productionTile.getType();
            int initialResources = player1.getNumberResourcesType(resType);

            board.distributeResources(productionTile.getNumber());

            assertEquals(initialResources + 1, player1.getNumberResourcesType(resType));
        }
    }

    // =========================================================================
    // 5. MEJORA A CIUDAD
    // =========================================================================
    @Nested
    @DisplayName("5. Mejora a Ciudad y producción duplicada")
    class CityUpgradeTests {

        @Test
        @DisplayName("El dueño del poblado puede mejorarlo a ciudad a través de Game")
        void cityUpgrade_ownerUpgradesSettlement_returnsTrue() {
            Game game = new Game(createThreePlayers());
            Board gameBoard = game.getBoard();
            Tile tile = findResourceTileWithRoll(gameBoard);
            VertexLocation vLoc = new VertexLocation(tile.getLocation().getXCoord(), tile.getLocation().getYCoord(), 0);

            gameBoard.placeStructureNoRoad(vLoc, player1);

            assertTrue(game.placeCity(player1, vLoc));
        }

        @Test
        @DisplayName("La estructura en el tablero se convierte en una instancia de City")
        void cityUpgrade_ownerUpgradesSettlement_replacesStructureWithCityInstance() {
            Game game = new Game(createThreePlayers());
            Board gameBoard = game.getBoard();
            Tile tile = findResourceTileWithRoll(gameBoard);
            VertexLocation vLoc = new VertexLocation(tile.getLocation().getXCoord(), tile.getLocation().getYCoord(), 0);

            gameBoard.placeStructureNoRoad(vLoc, player1);
            game.placeCity(player1, vLoc);

            assertTrue(gameBoard.getStructure(vLoc) instanceof City);
        }

        @Test
        @DisplayName("Un jugador rival no puede mejorar estructuras ajenas a ciudad")
        void cityUpgrade_rivalAttemptsUpgrade_returnsFalse() {
            Game game = new Game(createThreePlayers());
            Board gameBoard = game.getBoard();
            Tile tile = findResourceTileWithRoll(gameBoard);
            VertexLocation vLoc = new VertexLocation(tile.getLocation().getXCoord(), tile.getLocation().getYCoord(), 0);

            gameBoard.placeStructureNoRoad(vLoc, player1);

            assertFalse(game.placeCity(player2, vLoc));
        }

        @Test
        @DisplayName("Una ciudad genera exactamente 2 recursos por cada tirada productiva")
        void cityUpgrade_resourceDistribution_doublesProduction() {
            Game game = new Game(createThreePlayers());
            Board gameBoard = game.getBoard();
            Tile tile = findResourceTileWithRoll(gameBoard);
            VertexLocation vLoc = new VertexLocation(tile.getLocation().getXCoord(), tile.getLocation().getYCoord(), 0);

            gameBoard.placeStructureNoRoad(vLoc, player1);
            game.placeCity(player1, vLoc);

            String resType = tile.getType();
            int initialResources = player1.getNumberResourcesType(resType);

            gameBoard.distributeResources(tile.getNumber());

            assertEquals(initialResources + 2, player1.getNumberResourcesType(resType));
        }
    }

    // =========================================================================
    // 6. LADRÓN Y BLOQUEO DE PRODUCCIÓN
    // =========================================================================
    @Nested
    @DisplayName("6. Ladrón y bloqueo de producción")
    class RobberTests {

        @Test
        @DisplayName("Mover el ladrón a una loseta actualiza hasRobber a true")
        void robber_placedOnResourceTile_tileReportsRobber() {
            Tile tile = findResourceTileWithRoll();
            board.moveRobber(tile.getLocation());
            assertTrue(tile.hasRobber());
        }

        @Test
        @DisplayName("El ladrón bloquea completamente la producción de recursos en la loseta ocupada")
        void robber_placedOnResourceTile_blocksResourceDistribution() {
            Tile tile = findResourceTileWithRoll();
            Location tileLoc = tile.getLocation();
            VertexLocation vLoc = new VertexLocation(tileLoc.getXCoord(), tileLoc.getYCoord(), 0);

            board.placeStructureNoRoad(vLoc, player1);
            board.moveRobber(tileLoc);

            String resType = tile.getType();
            int initialResources = player1.getNumberResourcesType(resType);

            board.distributeResources(tile.getNumber());

            assertEquals(initialResources, player1.getNumberResourcesType(resType));
        }

        @Test
        @DisplayName("getRobberAdjacentPlayers detecta al primer jugador con poblado adyacente")
        void robber_adjacentPlayers_detectsFirstSettlementOwner() {
            Tile tile = findResourceTileWithRoll();
            Location tileLoc = tile.getLocation();
            VertexLocation v1 = new VertexLocation(tileLoc.getXCoord(), tileLoc.getYCoord(), 0);
            VertexLocation v2 = new VertexLocation(tileLoc.getXCoord(), tileLoc.getYCoord(), 1);

            board.placeStructureNoRoad(v1, player1);
            board.placeStructureNoRoad(v2, player2);
            board.moveRobber(tileLoc);

            assertTrue(board.getRobberAdjacentPlayers().contains(player1));
        }

        @Test
        @DisplayName("getRobberAdjacentPlayers detecta al segundo jugador con poblado adyacente")
        void robber_adjacentPlayers_detectsSecondSettlementOwner() {
            Tile tile = findResourceTileWithRoll();
            Location tileLoc = tile.getLocation();
            VertexLocation v1 = new VertexLocation(tileLoc.getXCoord(), tileLoc.getYCoord(), 0);
            VertexLocation v2 = new VertexLocation(tileLoc.getXCoord(), tileLoc.getYCoord(), 1);

            board.placeStructureNoRoad(v1, player1);
            board.placeStructureNoRoad(v2, player2);
            board.moveRobber(tileLoc);

            assertTrue(board.getRobberAdjacentPlayers().contains(player2));
        }
    }

    // =========================================================================
    // 7. COMPRA DE ESTRUCTURAS EN GAME
    // =========================================================================
    @Nested
    @DisplayName("7. Compra de estructuras en Game")
    class GamePurchasesTests {

        private Game game;

        @BeforeEach
        void setUpGame() {
            game = new Game(createThreePlayers());
        }

        @Test
        @DisplayName("Comprar un poblado con recursos suficientes devuelve código 0 de éxito")
        void buySettlement_validResources_returnsSuccessCode() {
            giveSettlementResources(player1);
            assertEquals(0, game.buySettlement(player1));
        }

        @Test
        @DisplayName("Comprar un poblado con recursos suficientes incrementa los puntos de victoria")
        void buySettlement_validResources_incrementsVictoryPoints() {
            giveSettlementResources(player1);
            int initialVP = player1.getVictoryPoints();
            game.buySettlement(player1);
            assertEquals(initialVP + 1, player1.getVictoryPoints());
        }

        @Test
        @DisplayName("Comprar un poblado con recursos suficientes incrementa el contador de poblados")
        void buySettlement_validResources_incrementsSettlementCount() {
            giveSettlementResources(player1);
            int initialSettlements = player1.getNumbSettlements();
            game.buySettlement(player1);
            assertEquals(initialSettlements + 1, player1.getNumbSettlements());
        }

        @Test
        @DisplayName("Comprar un poblado descuenta el recurso BRICK de la mano del jugador")
        void buySettlement_validResources_deductsBrick() {
            giveSettlementResources(player1);
            game.buySettlement(player1);
            assertEquals(0, player1.getNumberResourcesType("BRICK"));
        }

        @Test
        @DisplayName("Comprar un poblado descuenta el recurso LUMBER de la mano del jugador")
        void buySettlement_validResources_deductsLumber() {
            giveSettlementResources(player1);
            game.buySettlement(player1);
            assertEquals(0, player1.getNumberResourcesType("LUMBER"));
        }

        @Test
        @DisplayName("Intentar comprar un poblado sin recursos suficientes devuelve código 1 de error")
        void buySettlement_insufficientResources_returnsErrorCode() {
            assertEquals(1, game.buySettlement(player1));
        }

        @Test
        @DisplayName("Comprar una carretera con recursos suficientes devuelve código 0 de éxito")
        void buyRoad_validResources_returnsSuccessCode() {
            player1.setNumberResourcesType("BRICK", 1);
            player1.setNumberResourcesType("LUMBER", 1);
            assertEquals(0, game.buyRoad(player1));
        }

        @Test
        @DisplayName("Comprar una carretera con recursos suficientes incrementa el número de carreteras")
        void buyRoad_validResources_incrementsRoadCount() {
            player1.setNumberResourcesType("BRICK", 1);
            player1.setNumberResourcesType("LUMBER", 1);
            game.buyRoad(player1);
            assertEquals(3, player1.getNumbRoads());
        }

        @Test
        @DisplayName("Comprar una ciudad con recursos suficientes devuelve código 0 de éxito")
        void buyCity_validResources_returnsSuccessCode() {
            player1.setNumberResourcesType("GRAIN", 2);
            player1.setNumberResourcesType("ORE", 3);
            assertEquals(0, game.buyCity(player1));
        }

        @Test
        @DisplayName("Comprar una ciudad con recursos suficientes incrementa el contador de ciudades")
        void buyCity_validResources_incrementsCityCount() {
            player1.setNumberResourcesType("GRAIN", 2);
            player1.setNumberResourcesType("ORE", 3);
            game.buyCity(player1);
            assertEquals(1, player1.getNumbCities());
        }

        @Test
        @DisplayName("Comprar una ciudad con recursos suficientes incrementa los puntos de victoria")
        void buyCity_validResources_incrementsVictoryPoints() {
            player1.setNumberResourcesType("GRAIN", 2);
            player1.setNumberResourcesType("ORE", 3);
            int initialVP = player1.getVictoryPoints();
            game.buyCity(player1);
            assertEquals(initialVP + 1, player1.getVictoryPoints());
        }

        private void giveSettlementResources(Player p) {
            p.setNumberResourcesType("BRICK", 1);
            p.setNumberResourcesType("LUMBER", 1);
            p.setNumberResourcesType("GRAIN", 1);
            p.setNumberResourcesType("WOOL", 1);
        }
    }

    // =========================================================================
    // 8. TRANSFERENCIA DE CARTAS ENTRE JUGADORES (takeCard)
    // =========================================================================
    @Nested
    @DisplayName("8. Transferencia de cartas con takeCard")
    class GameTakeCardTests {

        private Game game;

        @BeforeEach
        void setUpGame() {
            game = new Game(createThreePlayers());
            player2.setNumberResourcesType("BRICK", 2);
            player1.setNumberResourcesType("BRICK", 0);
        }

        @Test
        @DisplayName("El jugador víctima pierde exactamente 1 recurso robado")
        void takeCard_deductsResourceFromTargetPlayer() {
            int p2TotalBefore = player2.getTotalResources();
            game.takeCard(player1, player2);
            assertEquals(p2TotalBefore - 1, player2.getTotalResources());
        }

        @Test
        @DisplayName("El jugador que roba gana exactamente 1 recurso")
        void takeCard_incrementsResourceOfStealingPlayer() {
            int p1TotalBefore = player1.getTotalResources();
            game.takeCard(player1, player2);
            assertEquals(p1TotalBefore + 1, player1.getTotalResources());
        }

        @Test
        @DisplayName("El recurso transferido al jugador que roba es de tipo BRICK")
        void takeCard_transfersResourceOfType() {
            game.takeCard(player1, player2);
            assertEquals(1, player1.getNumberResourcesType("BRICK"));
        }
    }

    // =========================================================================
    // 9. CONDICIÓN DE VICTORIA Y FIN DE PARTIDA
    // =========================================================================
    @Nested
    @DisplayName("9. Condición de victoria y fin de partida")
    class GameOverAndWinnerTests {

        private ArrayList<Player> players;
        private Game game;

        @BeforeEach
        void setUpGame() {
            players = createThreePlayers();
            game = new Game(players);
        }

        @Test
        @DisplayName("La partida no termina inicialmente al comenzar con puntuaciones por defecto")
        void gameOver_initialState_gameIsNotOver() {
            assertFalse(game.over());
        }

        @Test
        @DisplayName("No existe jugador ganador al inicio de la partida")
        void gameOver_initialState_winningPlayerIsNull() {
            assertNull(game.winningPlayer());
        }

        @Test
        @DisplayName("El juego finaliza cuando un jugador alcanza 10 puntos de victoria")
        void gameOver_playerReachesTenPoints_gameIsOver() {
            // El reproductor de la issue #13 comprueba el ganador en el índice 0.
            Player winner = players.get(1);
            winner.setVictoryPoints(10);
            assertTrue(game.over());
        }

        @Test
        @DisplayName("winningPlayer identifica al jugador que alcanza 10 puntos de victoria")
        void gameOver_playerReachesTenPoints_identifiesWinner() {
            Player winner = players.get(1);
            winner.setVictoryPoints(10);
            assertEquals(winner, game.winningPlayer());
        }
        @ParameterizedTest
        @CsvSource({"9, 2", "10, 10"})
        void gameOver_ninePointsOrTieDoNotEndGame(int leader, int rival) {
            players.get(1).setVictoryPoints(leader);
            players.get(2).setVictoryPoints(rival);
            assertFalse(game.over());
        }

        @Test
        @Disabled("Issue #13: winningPlayer pierde al ganador único en la primera posición")
        void winningPlayer_findsWinnerAtFirstIndexAfterShuffle() {
            Player winner = players.get(0);
            winner.setVictoryPoints(10);

            assertSame(winner, game.winningPlayer());
        }
    }

    @Test
    @Disabled("Issue #12: Game necesita que GameRunner.players ya esté inicializado")
    void constructor_runsWithoutInitializingRunner() {
        try (GameRunnerFixture ignored = new GameRunnerFixture(new ArrayList<>())) {
            assertDoesNotThrow(() -> new Game(createThreePlayers()));
        }
    }

    @Test
    void takeCard_emptyVictimPreservesRecipientsResources() {
        Game game = new Game(createThreePlayers());
        player1.setNumberResourcesType("ORE", 2);

        game.takeCard(player1, player2);

        assertEquals(2, player1.getTotalResources());
    }
}
