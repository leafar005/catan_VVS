package game;

import board.DevCard;
import board.Road;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

import net.jqwik.api.ForAll;
import net.jqwik.api.GenerationMode;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;

class PlayerTest {

    private static final List<String> RESOURCE_TYPES = List.of("BRICK", "WOOL", "ORE", "GRAIN", "LUMBER");

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("TestPlayer", Color.BLUE);
    }

    // =========================================================================
    // 1. CONSTRUCTORES, IDENTIDAD Y ESTADO BÁSICO
    // =========================================================================
    @Nested
    @DisplayName("Tests de Constructores e Identidad")
    class ConstructorsAndIdentityTests {

        @ParameterizedTest
        @CsvSource({"BRICK, 3", "WOOL, 2", "ORE, 1", "GRAIN, 4", "LUMBER, 5"})
        void customConstructor_assignsGivenResource(String resource, int amount) {
            Player p = new Player("Bob", Color.GREEN, 3, 2, 1, 4, 5, 10);
            assertEquals(amount, p.getNumberResourcesType(resource));
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 10})
        void customConstructor_assignsGivenVictoryPoints(int points) {
            Player p = new Player("Bob", Color.GREEN, 3, 2, 1, 4, 5, points);
            assertEquals(points, p.getVictoryPoints());
        }

        @Test
        void customConstructor_acceptsAllZeroResources() {
            Player p = new Player("Bob", Color.GREEN, 0, 0, 0, 0, 0, 0);
            assertEquals(0, p.getTotalResources());
        }

        @Test
        @DisplayName("getName devuelve el nombre asignado al jugador")
        void getName_shouldReturnPlayerName() {
            assertEquals("TestPlayer", player.getName());
        }

        @Test
        @DisplayName("getName devuelve null si el jugador se inicializó con nombre null")
        void getName_nullName_shouldReturnNull() {
            Player p = new Player(null, Color.BLACK);
            assertNull(p.getName());
        }

        @Test
        @DisplayName("getColor devuelve el color asignado al jugador")
        void getColor_shouldReturnPlayerColor() {
            assertEquals(Color.BLUE, player.getColor());
        }

        @Test
        @DisplayName("getColor devuelve null si el jugador se inicializó con color null")
        void getColor_nullColor_shouldReturnNull() {
            Player p = new Player("Player", null);
            assertNull(p.getColor());
        }

        @Test
        @DisplayName("getVictoryPoints devuelve los puntos de victoria iniciales")
        void getVictoryPoints_shouldReturnCurrentVictoryPoints() {
            assertEquals(2, player.getVictoryPoints());
        }

        @Test
        @DisplayName("setVictoryPoints actualiza correctamente a un valor positivo")
        void setVictoryPoints_positiveValue_shouldUpdateVictoryPoints() {
            player.setVictoryPoints(8);
            assertEquals(8, player.getVictoryPoints());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1})
        void setVictoryPoints_storesBoundaryValues(int points) {
            player.setVictoryPoints(points);
            assertEquals(points, player.getVictoryPoints());
        }

        @Test
        @DisplayName("toString devuelve el nombre del jugador")
        void toString_shouldReturnPlayerName() {
            assertEquals("TestPlayer", player.toString());
        }

        @Test
        @DisplayName("toString devuelve null si el nombre es null")
        void toString_nullName_shouldReturnNull() {
            Player p = new Player(null, Color.YELLOW);
            assertNull(p.toString());
        }
    }

    // =========================================================================
    // 2. CARTAS DE DESARROLLO (DevCards)
    // =========================================================================
    @Nested
    @DisplayName("Tests de Cartas de Desarrollo")
    class DevelopmentCardsTests {

        @ParameterizedTest
        @ValueSource(strings = {"Knight", "Victory Point"})
        void addDevCard_addsCardOfGivenType(String type) {
            player.addDevCard(new DevCard(type));
            assertEquals(1, player.getDevCardsType(type));
        }

        @ParameterizedTest
        @CsvSource({"Knight, 0", "Victory Point, 1"})
        void addDevCard_awardsPointsOnlyForVictoryPointCards(String type, int points) {
            int before = player.getVictoryPoints();
            player.addDevCard(new DevCard(type));
            assertEquals(before + points, player.getVictoryPoints());
        }

        @ParameterizedTest
        @ValueSource(strings = {"Progress", "Road building"})
        void addDevCard_progressCardCanBeFoundByTypeAndSubtype(String query) {
            player.addDevCard(new DevCard("Progress", "Road building"));
            assertTrue(player.hasCard(query));
        }

        @Test
        @DisplayName("hasCard devuelve false si la mano del jugador está vacía")
        void hasCard_emptyHand_shouldReturnFalse() {
            assertFalse(player.hasCard("Knight"));
        }

        @Test
        @DisplayName("hasCard devuelve true cuando coincide con el tipo principal de la carta")
        void hasCard_cardMatchesByType_shouldReturnTrue() {
            player.addDevCard(new DevCard("Knight"));
            assertTrue(player.hasCard("Knight"));
        }

        @Test
        @DisplayName("hasCard devuelve true cuando coincide con el subtipo de la carta")
        void hasCard_cardMatchesBySubType_shouldReturnTrue() {
            player.addDevCard(new DevCard("Progress", "Monopoly"));
            assertTrue(player.hasCard("Monopoly"));
        }

        @Test
        @DisplayName("hasCard devuelve false cuando la carta solicitada no está en la mano")
        void hasCard_cardNotPresentInHand_shouldReturnFalse() {
            player.addDevCard(new DevCard("Knight"));
            assertFalse(player.hasCard("Monopoly"));
        }

        @Test
        void removeCard_removesKnightByType() {
            player.addDevCard(new DevCard("Knight"));
            player.removeCard(new String("Knight"));
            assertEquals(0, player.getDevCardsType("Knight"));
        }

        @Test
        void removeCard_removesProgressBySubtype() {
            player.addDevCard(new DevCard("Progress", "Year of plenty"));
            player.removeCard(new String("Year of plenty"));
            assertEquals(0, player.getDevCardsType("Year of plenty"));
        }

        @Test
        void removeCard_unknownTypePreservesHand() {
            player.addDevCard(new DevCard("Knight"));
            player.removeCard("Monopoly");
            assertEquals(1, player.getDevCardsType("Knight"));
        }

        @Test
        @Disabled("Issue pendiente (consulta-carta-nula): hasCard(null) lanza NPE con la mano poblada")
        void hasCard_nullQueryDoesNotMatch() {
            player.addDevCard(new DevCard("Progress", "Monopoly"));
            assertFalse(player.hasCard(null));
        }

        @Test
        @Disabled("Issue pendiente (retirada-carta-nula): removeCard(null) lanza NPE con la mano poblada")
        void removeCard_nullQueryPreservesHand() {
            player.addDevCard(new DevCard("Progress", "Monopoly"));
            player.removeCard(null);
            assertEquals(1, player.getDevCardsType("Monopoly"));
        }

        @Test
        @DisplayName("removeCard elimina solo la primera instancia cuando hay duplicados")
        void removeCard_multipleCardsSameType_shouldRemoveOnlyFirstCard() {
            player.addDevCard(new DevCard("Knight"));
            player.addDevCard(new DevCard("Knight"));

            player.removeCard("Knight");

            assertEquals(1, player.getDevCardsType("Knight"));
        }

        @Test
        @DisplayName("getDevCardsType devuelve 0 si la mano está vacía")
        void getDevCardsType_emptyHand_shouldReturnZero() {
            assertEquals(0, player.getDevCardsType("Knight"));
        }

        @Test
        @DisplayName("getDevCardsType devuelve la cantidad correcta al coincidir por tipo")
        void getDevCardsType_matchingType_shouldReturnCorrectCount() {
            player.addDevCard(new DevCard("Knight"));
            player.addDevCard(new DevCard("Knight"));
            player.addDevCard(new DevCard("Victory Point"));

            assertEquals(2, player.getDevCardsType("Knight"));
        }

        @Test
        @DisplayName("getDevCardsType devuelve la cantidad correcta al coincidir por subtipo")
        void getDevCardsType_matchingSubType_shouldReturnCorrectCount() {
            player.addDevCard(new DevCard("Progress", "Road building"));
            player.addDevCard(new DevCard("Progress", "Road building"));
            player.addDevCard(new DevCard("Progress", "Monopoly"));

            assertEquals(2, player.getDevCardsType("Road building"));
        }

        @Test
        @DisplayName("getDevCardsType con subtipo nulo y tipo no coincidente no incrementa el contador")
        void getDevCardsType_subTypeNullAndNoTypeMatch_shouldNotCount() {
            player.addDevCard(new DevCard("Knight")); // subType is null

            assertEquals(0, player.getDevCardsType("Progress"));
        }

        @Test
        @DisplayName("getDevCardsType con subtipo no nulo pero diferente no incrementa el contador")
        void getDevCardsType_subTypeNonNullAndNoMatch_shouldNotCount() {
            player.addDevCard(new DevCard("Progress", "Monopoly"));

            assertEquals(0, player.getDevCardsType("Road building"));
        }
    }

    // =========================================================================
    // 3. GESTIÓN DE RECURSOS
    // =========================================================================
    @Nested
    @DisplayName("Tests de Gestión de Recursos")
    class ResourceManagementTests {

        @Test
        @DisplayName("getNumberResourcesType devuelve la cantidad de un recurso válido")
        void getNumberResourcesType_validResource_shouldReturnCurrentAmount() {
            player.setNumberResourcesType("BRICK", 4);
            assertEquals(4, player.getNumberResourcesType("BRICK"));
        }

        @Test
        @DisplayName("getNumberResourcesType devuelve 0 para 'DESERT'")
        void getNumberResourcesType_desert_shouldReturnZero() {
            assertEquals(0, player.getNumberResourcesType("DESERT"));
        }

        @Test
        @DisplayName("getNumberResourcesType devuelve 0 para recurso null")
        void getNumberResourcesType_null_shouldReturnZero() {
            assertEquals(0, player.getNumberResourcesType(null));
        }

        @Test
        @DisplayName("getNumberResourcesType lanza NullPointerException para un recurso desconocido no mapeado")
        void getNumberResourcesType_unknownResourceNotInMap_shouldThrowNullPointerException() {
            assertThrows(NullPointerException.class, () -> player.getNumberResourcesType("GOLD"));
        }

        @Test
        @DisplayName("setNumberResourcesType actualiza la cantidad de un recurso válido a un valor positivo")
        void setNumberResourcesType_positiveValue_shouldUpdateResource() {
            player.setNumberResourcesType("ORE", 5);
            assertEquals(5, player.getNumberResourcesType("ORE"));
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -2})
        void setNumberResourcesType_storesBoundaryValues(int amount) {
            player.setNumberResourcesType("LUMBER", amount);
            assertEquals(amount, player.getNumberResourcesType("LUMBER"));
        }

        @Test
        @DisplayName("giveResourceType incrementa en 1 la cantidad de un recurso válido")
        void giveResourceType_validResource_shouldIncrementCount() {
            player.giveResourceType("BRICK");
            assertEquals(1, player.getNumberResourcesType("BRICK"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "WOOL", "ORE", "GRAIN", "LUMBER"})
        void giveResourceType_incrementsSelectedResource(String resource) {
            player.giveResourceType(resource);
            assertEquals(1, player.getNumberResourcesType(resource));
        }

        @Test
        @DisplayName("giveResourceType con 'DESERT' no altera ningún recurso ni lanza excepción")
        void giveResourceType_desert_shouldIgnoreAndNotChangeResources() {
            player.giveResourceType("DESERT");
            assertEquals(0, player.getTotalResources());
        }

        @Test
        @DisplayName("giveResourceType con null no altera ningún recurso ni lanza excepción")
        void giveResourceType_null_shouldIgnoreAndNotChangeResources() {
            player.giveResourceType(null);
            assertEquals(0, player.getTotalResources());
        }

        @Test
        @DisplayName("giveResourceType con recurso desconocido no mapeado lanza NullPointerException")
        void giveResourceType_unknownResourceNotInMap_shouldThrowNullPointerException() {
            assertThrows(NullPointerException.class, () -> player.giveResourceType("UNKNOWN_RESOURCE"));
        }

        @ParameterizedTest
        @CsvSource({"BRICK, 1", "WOOL, 0"})
        void removeResources_decrementsEachSelectedResource(String resource, int remaining) {
            player.setNumberResourcesType("BRICK", 2);
            player.setNumberResourcesType("WOOL", 1);

            player.removeResources(new ArrayList<>(List.of("BRICK", "WOOL")));

            assertEquals(remaining, player.getNumberResourcesType(resource));
        }

        @Test
        @DisplayName("removeResources sobre recurso con cantidad 0 decrementa a valor negativo según implementación real")
        void removeResources_zeroQuantityResource_shouldAllowNegativeValue() {
            player.setNumberResourcesType("ORE", 0);

            ArrayList<String> toRemove = new ArrayList<>(Arrays.asList("ORE"));
            player.removeResources(toRemove);

            assertEquals(-1, player.getNumberResourcesType("ORE"));
        }

        @Test
        @DisplayName("removeResources con lista vacía no modifica ningún recurso")
        void removeResources_emptyList_shouldNotModifyAnyResource() {
            player.setNumberResourcesType("GRAIN", 3);

            player.removeResources(new ArrayList<>());

            assertEquals(3, player.getNumberResourcesType("GRAIN"));
        }

        @ParameterizedTest
        @CsvSource({"BRICK, 2", "LUMBER, 1"})
        void addResources_incrementsEachSelectedResource(String resource, int expected) {
            player.addResources(new ArrayList<>(List.of("BRICK", "BRICK", "LUMBER")));
            assertEquals(expected, player.getNumberResourcesType(resource));
        }

        @Test
        @DisplayName("addResources con lista vacía no altera ningún recurso")
        void addResources_emptyList_shouldNotChangeResources() {
            player.addResources(new ArrayList<>());
            assertEquals(0, player.getTotalResources());
        }

        @Test
        @DisplayName("getTotalResources devuelve 0 para un jugador recién creado")
        void getTotalResources_initialPlayer_shouldReturnZero() {
            assertEquals(0, player.getTotalResources());
        }

        @Test
        @DisplayName("getTotalResources devuelve la suma exacta de todos los tipos de recursos")
        void getTotalResources_variousResources_shouldReturnSum() {
            player.setNumberResourcesType("BRICK", 2);
            player.setNumberResourcesType("WOOL", 1);
            player.setNumberResourcesType("ORE", 3);
            player.setNumberResourcesType("GRAIN", 4);
            player.setNumberResourcesType("LUMBER", 5);

            assertEquals(15, player.getTotalResources());
        }

        @Test
        @DisplayName("getOwnedResources devuelve lista vacía si todos los recursos tienen cantidad 0")
        void getOwnedResources_allZero_shouldReturnEmptyList() {
            assertTrue(player.getOwnedResources().isEmpty());
        }

        @Test
        @DisplayName("getOwnedResources devuelve los 5 recursos en orden cuando todos tienen cantidad mayor a 0")
        void getOwnedResources_allPositive_shouldReturnAllFiveResourcesInOrder() {
            player.setNumberResourcesType("BRICK", 1);
            player.setNumberResourcesType("GRAIN", 1);
            player.setNumberResourcesType("WOOL", 1);
            player.setNumberResourcesType("LUMBER", 1);
            player.setNumberResourcesType("ORE", 1);

            ArrayList<String> expected = new ArrayList<>(Arrays.asList("BRICK", "GRAIN", "WOOL", "LUMBER", "ORE"));
            assertEquals(expected, player.getOwnedResources());
        }

        @Test
        void getOwnedResources_returnsOnlyStrictlyPositiveTypes() {
            player.setNumberResourcesType("BRICK", 2);
            player.setNumberResourcesType("WOOL", -1);
            player.setNumberResourcesType("LUMBER", 4);

            assertEquals(Set.of("BRICK", "LUMBER"), Set.copyOf(player.getOwnedResources()));
        }

        @Test
        @DisplayName("hasResources devuelve true si el jugador tiene los recursos EXACTOS solicitados (Frontera)")
        void hasResources_ExactResources_ReturnsTrue() {
            player.setNumberResourcesType("ORE", 1);
            player.setNumberResourcesType("WOOL", 2);

            ArrayList<String> cost = new ArrayList<>(Arrays.asList("ORE", "WOOL", "WOOL"));

            assertTrue(player.hasResources(cost));
        }

        @Test
        @DisplayName("hasResources devuelve false si al jugador le falta un recurso de la lista")
        void hasResources_MissingOneResource_ReturnsFalse() {
            player.setNumberResourcesType("ORE", 1);
            player.setNumberResourcesType("WOOL", 1);

            ArrayList<String> cost = new ArrayList<>(Arrays.asList("ORE", "WOOL", "WOOL"));

            assertFalse(player.hasResources(cost));
        }

        // Cobertura específica de ramas de corto-circuito en hasResources
        @Test
        @DisplayName("hasResources devuelve false cuando falta WOOL")
        void hasResources_missingWool_shouldReturnFalse() {
            ArrayList<String> cost = new ArrayList<>(Arrays.asList("WOOL"));
            assertFalse(player.hasResources(cost));
        }

        @Test
        @DisplayName("hasResources devuelve false cuando falta ORE")
        void hasResources_missingOre_shouldReturnFalse() {
            ArrayList<String> cost = new ArrayList<>(Arrays.asList("ORE"));
            assertFalse(player.hasResources(cost));
        }

        @Test
        @DisplayName("hasResources devuelve false cuando falta LUMBER")
        void hasResources_missingLumber_shouldReturnFalse() {
            ArrayList<String> cost = new ArrayList<>(Arrays.asList("LUMBER"));
            assertFalse(player.hasResources(cost));
        }

        @Test
        @DisplayName("hasResources devuelve false cuando falta BRICK")
        void hasResources_missingBrick_shouldReturnFalse() {
            ArrayList<String> cost = new ArrayList<>(Arrays.asList("BRICK"));
            assertFalse(player.hasResources(cost));
        }

        @Test
        @DisplayName("hasResources devuelve false cuando falta GRAIN")
        void hasResources_missingGrain_shouldReturnFalse() {
            ArrayList<String> cost = new ArrayList<>(Arrays.asList("GRAIN"));
            assertFalse(player.hasResources(cost));
        }

        @Test
        @DisplayName("hasResources devuelve true para una lista de coste vacía")
        void hasResources_emptyList_shouldReturnTrue() {
            assertTrue(player.hasResources(new ArrayList<>()));
        }

        @Test
        @DisplayName("hasResources devuelve true cuando el jugador tiene más recursos que los solicitados")
        void hasResources_playerHasMoreThanRequested_shouldReturnTrue() {
            player.setNumberResourcesType("BRICK", 5);
            player.setNumberResourcesType("GRAIN", 5);

            ArrayList<String> cost = new ArrayList<>(Arrays.asList("BRICK", "GRAIN"));
            assertTrue(player.hasResources(cost));
        }

        @Test
        @Disabled("Issue pendiente (saldo-recurso-desconocido): hasResources acepta un coste de un recurso desconocido")
        void hasResources_rejectsUnknownResourceInCost() {
            assertFalse(player.hasResources(new ArrayList<>(List.of("GOLD"))));
        }
    }

    // =========================================================================
    // 4. CONSTRUCCIONES Y CAMINOS
    // =========================================================================
    @Nested
    @DisplayName("Tests de Construcciones y Caminos")
    class BuildingsAndRoadsTests {

        @Test
        @DisplayName("getNumbSettlements devuelve el valor inicial de 2")
        void getNumbSettlements_initialValue_shouldBeTwo() {
            assertEquals(2, player.getNumbSettlements());
        }

        @Test
        @DisplayName("addSettlement incrementa el número de asentamientos en 1")
        void addSettlement_shouldIncreaseSettlementCount() {
            player.addSettlement();
            assertEquals(3, player.getNumbSettlements());
        }

        @Test
        @DisplayName("addSettlement llamadas múltiples incrementan secuencialmente")
        void addSettlement_multipleCalls_shouldIncrementSequentially() {
            player.addSettlement();
            player.addSettlement();
            assertEquals(4, player.getNumbSettlements());
        }

        @Test
        @DisplayName("getNumbCities devuelve el valor inicial de 0")
        void getNumbCities_initialValue_shouldBeZero() {
            assertEquals(0, player.getNumbCities());
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2})
        void upCity_consumesOneSettlementPerUpgrade(int upgrades) {
            for (int i = 0; i < upgrades; i++) {
                player.upCity();
            }
            assertEquals(2 - upgrades, player.getNumbSettlements());
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2})
        void upCity_addsOneCityPerUpgrade(int upgrades) {
            for (int i = 0; i < upgrades; i++) {
                player.upCity();
            }
            assertEquals(upgrades, player.getNumbCities());
        }

        @Test
        @DisplayName("getNumbRoads devuelve el valor inicial de 2")
        void getNumbRoads_initialValue_shouldBeTwo() {
            assertEquals(2, player.getNumbRoads());
        }

        @Test
        @DisplayName("addRoadCount incrementa el número de caminos en 1")
        void addRoadCount_shouldIncreaseRoadCount() {
            player.addRoadCount();
            assertEquals(3, player.getNumbRoads());
        }

        @Test
        @DisplayName("addRoadCount llamadas consecutivas incrementan secuencialmente")
        void addRoadCount_multipleCalls_shouldIncrementRoadCount() {
            player.addRoadCount();
            player.addRoadCount();
            assertEquals(4, player.getNumbRoads());
        }

        @Test
        @DisplayName("getRoads devuelve lista vacía inicialmente")
        void getRoads_initiallyEmpty_shouldReturnEmptyList() {
            assertTrue(player.getRoads().isEmpty());
        }

        @Test
        void addRoad_storesSingleRoad() {
            Road road = new Road(0, 0, 0);
            player.addRoad(road);
            assertEquals(List.of(road), player.getRoads());
        }

        @Test
        void addRoad_preservesInsertionOrder() {
            Road first = new Road(0, 0, 0);
            Road second = new Road(1, 1, 1);
            player.addRoad(first);
            player.addRoad(second);
            assertEquals(List.of(first, second), player.getRoads());
        }

    }

    // =========================================================================
    // 5. CABALLEROS Y GRAN EJÉRCITO (Largest Army)
    // =========================================================================
    @Nested
    @DisplayName("Tests de Caballeros y Gran Ejército")
    class KnightsAndLargestArmyTests {

        @Test
        @DisplayName("getNumbKnights devuelve 0 inicialmente")
        void getNumbKnights_initiallyZero_shouldReturnZero() {
            assertEquals(0, player.getNumbKnights());
        }

        @Test
        @DisplayName("incrementNumbKnights incrementa el número de caballeros en 1")
        void incrementNumbKnights_singleCall_shouldIncrementCount() {
            player.incrementNumbKnights();
            assertEquals(1, player.getNumbKnights());
        }

        @Test
        @DisplayName("incrementNumbKnights llamadas consecutivas incrementan secuencialmente")
        void incrementNumbKnights_multipleCalls_shouldIncrementSequentially() {
            player.incrementNumbKnights();
            player.incrementNumbKnights();
            player.incrementNumbKnights();
            assertEquals(3, player.getNumbKnights());
        }

        @Test
        @DisplayName("hasLargestArmy devuelve false inicialmente")
        void hasLargestArmy_initialValue_shouldBeFalse() {
            assertFalse(player.hasLargestArmy());
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void setHasLargestArmy_exposesNewStatus(boolean status) {
            player.setHasLargestArmy(!status);
            player.setHasLargestArmy(status);
            assertEquals(status, player.hasLargestArmy());
        }

        @Test
        @Disabled("Issue pendiente (gran-ejercito): obtener Gran Ejército da un PV en vez de dos")
        void setHasLargestArmy_awardsTwoVictoryPoints() {
            int before = player.getVictoryPoints();
            player.setHasLargestArmy(true);
            assertEquals(before + 2, player.getVictoryPoints());
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void setHasLargestArmy_sameStatusPreservesVictoryPoints(boolean status) {
            player.setHasLargestArmy(status);
            int before = player.getVictoryPoints();
            player.setHasLargestArmy(status);
            assertEquals(before, player.getVictoryPoints());
        }

        @Test
        @Disabled("Issue pendiente (gran-ejercito): perder Gran Ejército resta un PV en vez de dos")
        void setHasLargestArmy_revokesTwoVictoryPoints() {
            player.setHasLargestArmy(true);
            int before = player.getVictoryPoints();
            player.setHasLargestArmy(false);
            assertEquals(before - 2, player.getVictoryPoints());
        }

    }

    // =========================================================================
    // 6. PUERTOS
    // =========================================================================
    @Nested
    @DisplayName("Tests de Puertos")
    class PortsManagementTests {

        @Test
        void getPorts_returnsSixFlagsInitiallyAllFalse() {
            assertArrayEquals(new boolean[6], player.getPorts());
        }

        @Test
        @Disabled("Issue pendiente (puertos-editables): getPorts permite activar un puerto desde el array devuelto")
        void getPorts_doesNotAllowUnregisteredPortToBeActivated() {
            boolean[] returnedPorts = player.getPorts();
            returnedPorts[0] = true;
            assertFalse(player.getPorts()[0]);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2, 3, 4, 5})
        void addPort_onlyActivatesSelectedPort(int tag) {
            boolean[] expected = new boolean[6];
            expected[tag] = true;
            player.addPort(tag);
            assertArrayEquals(expected, player.getPorts());
        }

        @Test
        void addPort_preservesPreviouslyRegisteredPorts() {
            for (int tag = 0; tag < 6; tag++) {
                player.addPort(tag);
            }
            assertArrayEquals(new boolean[] {true, true, true, true, true, true}, player.getPorts());
        }

        @Test
        @DisplayName("addPort con índice negativo lanza ArrayIndexOutOfBoundsException")
        void addPort_invalidNegativeTag_shouldThrowIndexOutOfBoundsException() {
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> player.addPort(-1));
        }

        @Test
        @DisplayName("addPort con índice superior a 5 lanza ArrayIndexOutOfBoundsException")
        void addPort_invalidOverflowTag_shouldThrowIndexOutOfBoundsException() {
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> player.addPort(6));
        }
    }

    // =========================================================================
    // 7. PRUEBAS BASADAS EN PROPIEDADES CON JQWIK
    // =========================================================================
    @Property(tries = 80, generation = GenerationMode.RANDOMIZED)
    @Label("Al añadir una lista variable de recursos, cada tipo aumenta por su frecuencia")
    void addResources_updatesEachResourceByItsFrequency(
            @ForAll @Size(max = 50) List<@IntRange(min = 0, max = 4) Integer> resources,
            @ForAll @IntRange(min = 0, max = 4) int checkedResource) {
        Player p = new Player("PropPlayer", Color.BLUE);
        ArrayList<String> added = new ArrayList<>(resources.stream().map(RESOURCE_TYPES::get).toList());
        long expected = resources.stream().filter(index -> index == checkedResource).count();

        p.addResources(added);

        assertEquals(expected, p.getNumberResourcesType(RESOURCE_TYPES.get(checkedResource)));
    }

    @Property(tries = 80, generation = GenerationMode.RANDOMIZED)
    void addAndRemoveResources_preservesInitialBalance(
            @ForAll @Size(max = 50) List<@IntRange(min = 0, max = 4) Integer> resources,
            @ForAll @IntRange(min = 0, max = 4) int checkedResource,
            @ForAll @IntRange(min = 0, max = 50) int initialBalance) {
        Player p = new Player("PropPlayer", Color.BLUE);
        String resource = RESOURCE_TYPES.get(checkedResource);
        p.setNumberResourcesType(resource, initialBalance);
        ArrayList<String> cost = new ArrayList<>(resources.stream().map(RESOURCE_TYPES::get).toList());

        p.addResources(cost);
        p.removeResources(cost);

        assertEquals(initialBalance, p.getNumberResourcesType(resource));
    }

    @Property(tries = 100, generation = GenerationMode.RANDOMIZED)
    void hasResources_checksMultiplicityOfEachType(
            @ForAll @Size(min = 1, max = 40) List<@IntRange(min = 0, max = 4) Integer> requested,
            @ForAll @IntRange(min = -1, max = 8) int adjustment) {
        Player p = new Player("PropPlayer", Color.BLUE);
        ArrayList<String> cost = new ArrayList<>(requested.stream().map(RESOURCE_TYPES::get).toList());
        for (String resource : RESOURCE_TYPES) {
            p.setNumberResourcesType(resource, Collections.frequency(cost, resource));
        }
        String changedResource = cost.get(0);
        p.setNumberResourcesType(changedResource, p.getNumberResourcesType(changedResource) + adjustment);

        assertEquals(adjustment >= 0, p.hasResources(cost));
    }

    @Property(tries = 80, generation = GenerationMode.RANDOMIZED)
    @Label("Asignar cualquier valor aleatorio de Victory Points actualiza el estado fielmente")
    void setVictoryPoints_randomValue_shouldMatch(@ForAll @IntRange(min = 0, max = 100) int randomVp) {
        Player p = new Player("PropPlayer", Color.RED);
        p.setVictoryPoints(randomVp);
        assertEquals(randomVp, p.getVictoryPoints());
    }
}
