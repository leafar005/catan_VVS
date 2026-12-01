package game;

import board.Board;
import board.City;
import board.Deck;
import board.EdgeLocation;
import board.Location;
import board.Settlement;
import board.Tile;
import board.VertexLocation;
import net.jqwik.api.ForAll;
import net.jqwik.api.GenerationMode;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import runner.GameRunner;
import support.GameRunnerFixture;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameTest {

    private static final String[] RESOURCES = {"BRICK", "WOOL", "ORE", "GRAIN", "LUMBER"};

    private ArrayList<Player> players;
    private GameRunnerFixture runner;
    private Game game;
    private Player player;

    @BeforeEach
    void setUp() {
        players = GameRunnerFixture.players(3);
        runner = new GameRunnerFixture(players);
        game = new Game(players);
        player = players.get(0);
    }

    @AfterEach
    void restoreRunner() {
        runner.close();
    }

    private void replaceCollaborator(String name, Object collaborator) throws ReflectiveOperationException {
        Field field = Game.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(game, collaborator);
    }

    private void fundPurchase() {
        for (String resource : RESOURCES) {
            player.setNumberResourcesType(resource, 5);
        }
    }

    private static ArrayList<String> offer(String resource, int amount) {
        return new ArrayList<>(Collections.nCopies(amount, resource));
    }

    @Nested
    class ConstructionTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 2, 5})
        void constructor_rejectsUnsupportedNumberOfPlayers(int count) {
            assertThrows(IllegalArgumentException.class, () -> new Game(GameRunnerFixture.players(count)));
        }

        @Test
        void constructor_rejectsDuplicateNames() {
            players.set(2, new Player(player.getName(), null));
            assertThrows(IllegalArgumentException.class, () -> new Game(players));
        }

        @ParameterizedTest
        @ValueSource(ints = {3, 4})
        void constructor_acceptsSupportedNumberOfPlayers(int count) {
            ArrayList<Player> participants = GameRunnerFixture.players(count);
            try (GameRunnerFixture ignored = new GameRunnerFixture(participants)) {
                assertNotNull(new Game(participants).getBoard());
            }
        }

        @Test
        void constructor_setsFirstPlayerWhenRunnerIsInitialized() {
            GameRunner.nextPlayer();
            ArrayList<Player> participants = new ArrayList<>(players);

            new Game(participants);

            assertSame(players.get(0), GameRunner.getCurrentPlayer());
        }

        @Test
        void getDeck_returnsInitializedDeck() {
            assertFalse(game.getDeck().isEmpty());
        }
    }

    @Nested
    class VictoryTests {

        @ParameterizedTest
        @CsvSource({"9, 2, false", "10, 2, true", "10, 10, false", "11, 10, true"})
        void over_requiresAtLeastTenPointsAndUniqueLeader(int points, int rival, boolean expected) {
            players.get(1).setVictoryPoints(points);
            players.get(2).setVictoryPoints(rival);
            assertEquals(expected, game.over());
        }

        @ParameterizedTest
        @CsvSource({"9, 2, false", "10, 2, true", "10, 10, false", "11, 10, true", "10, 9, true"})
        void winningPlayer_returnsUniqueLeaderOnly(int points, int rival, boolean hasWinner) {
            players.get(0).setVictoryPoints(8);
            players.get(1).setVictoryPoints(points);
            players.get(2).setVictoryPoints(rival);
            assertSame(hasWinner ? players.get(1) : null, game.winningPlayer());
        }

    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class DiceAndRobberTests {

        @Mock
        private Board board;

        @Test
        void roll_returnsOnlyTotalsFromTwoToTwelve() throws ReflectiveOperationException {
            replaceCollaborator("board", board);
            List<Integer> legalTotals = IntStream.rangeClosed(2, 12).boxed().toList();
            boolean allLegal = IntStream.range(0, 128).mapToObj(attempt -> game.roll(player))
                    .allMatch(legalTotals::contains);
            assertTrue(allLegal);
        }

        @Test
        void roll_canProduceTotalsAboveSeven() throws ReflectiveOperationException {
            replaceCollaborator("board", board);
            boolean highTotalSeen = IntStream.range(0, 128).map(attempt -> game.roll(player))
                    .anyMatch(total -> total > 7);
            assertTrue(highTotalSeen);
        }

        @Test
        void roll_productiveRollDistributesThatNumber() throws ReflectiveOperationException {
            replaceCollaborator("board", board);

            int roll = 7;
            for (int attempt = 0; attempt < 100 && roll == 7; attempt++) {
                roll = game.roll(player);
            }

            verify(board).distributeResources(roll);
        }

        @Test
        void roll_sevenDoesNotDistributeResources() throws ReflectiveOperationException {
            replaceCollaborator("board", board);

            int roll = 0;
            for (int attempt = 0; attempt < 200 && roll != 7; attempt++) {
                roll = game.roll(player);
            }

            verify(board, never()).distributeResources(7);
        }

        @Test
        void moveRobber_sameLocationReturnsFalse() {
            assertFalse(game.moveRobber(player, game.getBoard().getRobberLocation()));
        }

        @Test
        void moveRobber_sameLocationDoesNotUpdateBoard() throws ReflectiveOperationException {
            replaceCollaborator("board", board);
            Location current = new Location(2, 2);
            when(board.getRobberLocation()).thenReturn(current);

            game.moveRobber(player, current);

            verify(board, never()).setRobberLocation(any());
        }

        private Location prepareRobberMoveOnMockBoard() throws ReflectiveOperationException {
            replaceCollaborator("board", board);
            Location previous = new Location(2, 2);
            Location destination = new Location(3, 3);
            when(board.getRobberLocation()).thenReturn(previous);
            when(board.getTile(previous)).thenReturn(new Tile("DESERT", true));
            when(board.getTile(destination)).thenReturn(new Tile("ORE"));
            return destination;
        }

        @Test
        void moveRobber_newLandReturnsTrue() throws ReflectiveOperationException {
            Location destination = prepareRobberMoveOnMockBoard();
            assertTrue(game.moveRobber(player, destination));
        }

        @Test
        void moveRobber_updatesBoardLocation() throws ReflectiveOperationException {
            Location destination = prepareRobberMoveOnMockBoard();

            game.moveRobber(player, destination);

            verify(board).setRobberLocation(destination);
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void moveRobber_updatesTileFlag(boolean destinationTile) {
            Board actualBoard = game.getBoard();
            Location previous = actualBoard.getRobberLocation();
            Location destination = previous.getXCoord() == 3 && previous.getYCoord() == 3
                    ? new Location(2, 2) : new Location(3, 3);

            game.moveRobber(player, destination);

            assertEquals(destinationTile, actualBoard.getTile(destinationTile ? destination : previous).hasRobber());
        }

        @Test
        @Disabled("Issue #22: Game.moveRobber también acepta casillas de mar")
        void moveRobber_rejectsSeaTile() {
            assertFalse(game.moveRobber(player, new Location(0, 0)));
        }
    }

    @Nested
    class ResourceFlowTests {

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "WOOL", "ORE", "GRAIN", "LUMBER"})
        void takeCard_creditsRecipientForEveryResource(String resource) {
            Player victim = players.get(1);
            victim.setNumberResourcesType(resource, 2);
            player.setNumberResourcesType(resource, 3);

            game.takeCard(player, victim);

            assertEquals(4, player.getNumberResourcesType(resource));
        }

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "WOOL", "ORE", "GRAIN", "LUMBER"})
        void takeCard_debitsVictimForEveryResource(String resource) {
            Player victim = players.get(1);
            victim.setNumberResourcesType(resource, 2);

            game.takeCard(player, victim);

            assertEquals(1, victim.getNumberResourcesType(resource));
        }

        @Test
        void takeCard_emptyVictimDoesNotChangeRecipientHand() {
            player.setNumberResourcesType("ORE", 2);

            game.takeCard(player, players.get(1));

            assertEquals(2, player.getTotalResources());
        }

        @ParameterizedTest
        @CsvSource({"BRICK, 7, 7", "WOOL, 7, 7", "ORE, 7, 7", "GRAIN, 7, 7", "LUMBER, 8, 4"})
        void halfCards_respectsThresholdAndEvenDiscard(String resource, int before, int expected) {
            player.setNumberResourcesType(resource, before);

            game.halfCards();

            assertEquals(expected, player.getTotalResources());
        }

        @Test
        void halfCards_countsEveryResourceInMixedHand() {
            for (String resource : RESOURCES) {
                player.setNumberResourcesType(resource, 1);
            }
            player.setNumberResourcesType("LUMBER", 4);

            game.halfCards();

            assertEquals(4, player.getTotalResources());
        }

        @Test
        @Disabled("Issue #26: halfCards descuenta LUMBER aunque no se posea")
        void halfCards_doesNotDiscardUnavailableLumber() {
            player.setNumberResourcesType("BRICK", 8);

            game.halfCards();

            assertEquals(0, player.getNumberResourcesType("LUMBER"));
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2})
        void takeAll_clearsEachDonor(int donorIndex) {
            players.get(1).setNumberResourcesType("ORE", 2);
            players.get(2).setNumberResourcesType("ORE", 4);

            game.takeAll("ORE", player);

            assertEquals(0, players.get(donorIndex).getNumberResourcesType("ORE"));
        }

        @Test
        void takeAll_preservesRecipientsOriginalCards() {
            player.setNumberResourcesType("ORE", 3);
            players.get(1).setNumberResourcesType("ORE", 5);

            game.takeAll("ORE", player);

            assertEquals(8, player.getNumberResourcesType("ORE"));
        }
    }

    @Property(tries = 80, generation = GenerationMode.RANDOMIZED)
    void takeCard_conservesTheSelectedResourceAcrossPlayers(
            @ForAll @IntRange(min = 0, max = 4) int resourceIndex,
            @ForAll @IntRange(min = 1, max = 19) int victimAmount,
            @ForAll @IntRange(min = 0, max = 19) int recipientAmount) {
        ArrayList<Player> participants = GameRunnerFixture.players(3);
        Player recipient = participants.get(0);
        Player victim = participants.get(1);
        String resource = RESOURCES[resourceIndex];
        recipient.setNumberResourcesType(resource, recipientAmount);
        victim.setNumberResourcesType(resource, victimAmount);

        try (GameRunnerFixture ignored = new GameRunnerFixture(participants)) {
            new Game(participants).takeCard(recipient, victim);
        }

        assertEquals(victimAmount + recipientAmount,
                recipient.getNumberResourcesType(resource) + victim.getNumberResourcesType(resource));
    }

    @Nested
    class TradeTests {

        @ParameterizedTest
        @CsvSource({"2, 1, true", "1, 1, false", "2, 0, false"})
        void playerTrade_requiresBothPlayersToFundOffers(int brick, int ore, boolean expected) {
            Player rival = players.get(1);
            player.setNumberResourcesType("BRICK", brick);
            rival.setNumberResourcesType("ORE", ore);

            assertEquals(expected, game.playerTrade(player, rival, offer("BRICK", 2), offer("ORE", 1)));
        }

        @ParameterizedTest
        @CsvSource({"-1, 4, 0", "0, 3, 0", "1, 2, 0", "-1, 3, 2", "0, 2, 2", "1, 1, 2", "-1, 5, 1"})
        void npcTrade_checksFundsAndApplicableRatio(int portTag, int amount, int expected) {
            player.setNumberResourcesType("BRICK", 4);
            if (portTag >= 0) {
                player.addPort(portTag);
            }

            assertEquals(expected, game.npcTrade(player, "ORE", offer("BRICK", amount)));
        }

        @Test
        @Disabled("Issue #30: npcTrade acepta una oferta vacía")
        void npcTrade_rejectsEmptyOffer() {
            assertEquals(2, game.npcTrade(player, "ORE", new ArrayList<>()));
        }

        @Test
        @Disabled("Issue #31: npcTrade intenta entregar un recurso inexistente")
        void npcTrade_rejectsUnknownResourceToBuy() {
            player.setNumberResourcesType("BRICK", 4);
            assertEquals(2, game.npcTrade(player, "INVALID", offer("BRICK", 4)));
        }

        @Test
        @Disabled("Issue #32: npcTrade intenta cobrar un recurso inexistente")
        void npcTrade_rejectsUnknownResourceOffered() {
            assertEquals(2, game.npcTrade(player, "ORE", offer("INVALID", 4)));
        }
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class PurchaseTests {

        @Mock
        private Deck deck;

        @ParameterizedTest
        @CsvSource({"14, 0", "15, 2"})
        void buyRoad_checksExactCapacity(int existing, int expected) {
            fundPurchase();
            while (player.getNumbRoads() < existing) {
                player.addRoadCount();
            }

            assertEquals(expected, game.buyRoad(player));
        }

        @ParameterizedTest
        @CsvSource({"4, 0", "5, 2"})
        void buySettlement_checksExactCapacity(int existing, int expected) {
            fundPurchase();
            while (player.getNumbSettlements() < existing) {
                player.addSettlement();
            }

            assertEquals(expected, game.buySettlement(player));
        }

        @ParameterizedTest
        @CsvSource({"3, 0", "4, 2"})
        void buyCity_checksExactCapacity(int existing, int expected) {
            fundPurchase();
            while (player.getNumbCities() < existing) {
                player.addSettlement();
                player.upCity();
            }

            assertEquals(expected, game.buyCity(player));
        }

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "LUMBER"})
        void buyRoad_chargesEachResource(String resource) {
            fundPurchase();

            game.buyRoad(player);

            assertEquals(4, player.getNumberResourcesType(resource));
        }

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "LUMBER"})
        void buyRoad_rejectsEachMissingResource(String resource) {
            fundPurchase();
            player.setNumberResourcesType(resource, 0);
            assertEquals(1, game.buyRoad(player));
        }

        @Test
        void buyRoad_incrementsRoadCount() {
            fundPurchase();
            int before = player.getNumbRoads();
            game.buyRoad(player);
            assertEquals(before + 1, player.getNumbRoads());
        }

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "LUMBER", "GRAIN", "WOOL"})
        void buySettlement_chargesEachResource(String resource) {
            fundPurchase();

            game.buySettlement(player);

            assertEquals(4, player.getNumberResourcesType(resource));
        }

        @ParameterizedTest
        @ValueSource(strings = {"BRICK", "LUMBER", "GRAIN", "WOOL"})
        void buySettlement_rejectsEachMissingResource(String resource) {
            fundPurchase();
            player.setNumberResourcesType(resource, 0);
            assertEquals(1, game.buySettlement(player));
        }

        @Test
        void buySettlement_incrementsSettlementCount() {
            fundPurchase();
            int before = player.getNumbSettlements();
            game.buySettlement(player);
            assertEquals(before + 1, player.getNumbSettlements());
        }

        @Test
        void buySettlement_awardsOneVictoryPoint() {
            fundPurchase();
            int before = player.getVictoryPoints();
            game.buySettlement(player);
            assertEquals(before + 1, player.getVictoryPoints());
        }

        @ParameterizedTest
        @CsvSource({"GRAIN, 3", "ORE, 2"})
        void buyCity_chargesEachResource(String resource, int remaining) {
            fundPurchase();

            game.buyCity(player);

            assertEquals(remaining, player.getNumberResourcesType(resource));
        }

        @ParameterizedTest
        @CsvSource({"GRAIN, 1", "ORE, 2"})
        void buyCity_rejectsResourcesImmediatelyBelowCost(String resource, int amount) {
            fundPurchase();
            player.setNumberResourcesType(resource, amount);
            assertEquals(1, game.buyCity(player));
        }

        @Test
        void buyCity_awardsOneVictoryPoint() {
            fundPurchase();
            int before = player.getVictoryPoints();
            game.buyCity(player);
            assertEquals(before + 1, player.getVictoryPoints());
        }

        @Test
        void buyCity_incrementsCityCount() {
            fundPurchase();
            game.buyCity(player);
            assertEquals(1, player.getNumbCities());
        }

        @Test
        void buyCity_consumesOneSettlement() {
            fundPurchase();
            int before = player.getNumbSettlements();
            game.buyCity(player);
            assertEquals(before - 1, player.getNumbSettlements());
        }

        @Test
        @Disabled("Issue #29: buyCity permite dejar el contador en negativo")
        void buyCity_keepsSettlementCountAtZeroWhenNoneRemain() {
            player.upCity();
            player.upCity();
            fundPurchase();

            game.buyCity(player);

            assertEquals(0, player.getNumbSettlements());
        }

        @ParameterizedTest
        @ValueSource(strings = {"ORE", "WOOL", "GRAIN"})
        void buyDevCard_rejectsEachMissingResource(String resource) {
            fundPurchase();
            player.setNumberResourcesType(resource, 0);
            assertEquals(1, game.buyDevCard(player));
        }

        @Test
        void buyDevCard_withoutFundsDoesNotConsultDeck() throws ReflectiveOperationException {
            replaceCollaborator("deck", deck);

            game.buyDevCard(player);

            verifyNoInteractions(deck);
        }

        @Test
        void buyDevCard_withFundsChecksDeck() throws ReflectiveOperationException {
            replaceCollaborator("deck", deck);
            fundPurchase();

            game.buyDevCard(player);

            verify(deck).isEmpty();
        }

        @Test
        void buyDevCard_withFundsAndEmptyDeckReturnsTwo() throws ReflectiveOperationException {
            replaceCollaborator("deck", deck);
            fundPurchase();
            when(deck.isEmpty()).thenReturn(true);

            assertEquals(2, game.buyDevCard(player));
        }

        @ParameterizedTest
        @ValueSource(strings = {"ORE", "WOOL", "GRAIN"})
        void buyDevCard_withNonEmptyDeckChargesEachResource(String resource) {
            fundPurchase();

            game.buyDevCard(player);

            assertEquals(4, player.getNumberResourcesType(resource));
        }

    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class PlacementTests {

        @Mock
        private Board board;

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void placeRoad_propagatesBoardResult(boolean expected) throws ReflectiveOperationException {
            replaceCollaborator("board", board);
            EdgeLocation location = new EdgeLocation(2, 2, 0);
            when(board.placeRoad(location, player)).thenReturn(expected);
            assertEquals(expected, game.placeRoad(player, location));
        }

        @ParameterizedTest
        @ValueSource(booleans = {true, false})
        void placeSettlement_propagatesBoardResult(boolean expected) throws ReflectiveOperationException {
            replaceCollaborator("board", board);
            VertexLocation location = new VertexLocation(2, 2, 0);
            when(board.placeStructure(location, player)).thenReturn(expected);
            assertEquals(expected, game.placeSettlement(player, location));
        }

        @Test
        void placeCity_replacesOwnedSettlementWithCity() {
            VertexLocation location = new VertexLocation(2, 2, 0);
            Settlement settlement = new Settlement(2, 2, 0);
            settlement.setOwner(player);
            game.getBoard().setStructure(location, settlement);

            game.placeCity(player, location);

            assertInstanceOf(City.class, game.getBoard().getStructure(location));
        }

        @Test
        void placeCity_rejectsRivalsSettlement() {
            VertexLocation location = new VertexLocation(2, 2, 0);
            game.getBoard().placeStructureNoRoad(location, players.get(1));
            assertFalse(game.placeCity(player, location));
        }

        @Test
        @Disabled("Issue #46: placeCity acepta mejorar una ciudad existente")
        void placeCity_rejectsAlreadyUpgradedCity() {
            VertexLocation location = new VertexLocation(2, 2, 0);
            City city = new City(location);
            city.setOwner(player);
            game.getBoard().setStructure(location, city);

            assertFalse(game.placeCity(player, location));
        }

        @Test
        @Disabled("Issue #28: placeCity lanza NPE al consultar el propietario")
        void placeCity_rejectsUnownedVertex() {
            assertFalse(game.placeCity(player, new VertexLocation(2, 2, 0)));
        }
    }
}
