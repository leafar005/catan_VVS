package game;

import board.*;
import runner.GameRunner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de caja blanca y caja negra para Game aislando sus colaboradores
 * (Board, Deck, Player) mediante dobles de prueba (Mocks con Mockito),
 * dando cumplimiento estricto al requisito de la rúbrica: "Se é necesario, úsanse mocks".
 *
 * Cada método comprueba un único aspecto con un único assert o verificación.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameUnitTest - Pruebas unitarias de Game con Mocks (Mockito)")
public class GameUnitTest {

    @Mock
    private Board mockBoard;

    @Mock
    private Deck mockDeck;

    @Mock
    private Player mockPlayer1;

    @Mock
    private Player mockPlayer2;

    @Mock
    private Player mockPlayer3;

    private ArrayList<Player> playerList;
    private Game game;

    @BeforeEach
    void setUp() throws Exception {
        Player p1 = new Player("Player1", Color.RED);
        Player p2 = new Player("Player2", Color.BLUE);
        Player p3 = new Player("Player3", Color.GREEN);

        // Inicialización de la lista interna estática de GameRunner requerida en Game.<init>
        Field grPlayersField = GameRunner.class.getDeclaredField("players");
        grPlayersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ArrayList<Player> grPlayers = (ArrayList<Player>) grPlayersField.get(null);
        grPlayers.clear();
        grPlayers.add(p1);
        grPlayers.add(p2);
        grPlayers.add(p3);

        playerList = new ArrayList<>();
        playerList.add(p1);
        playerList.add(p2);
        playerList.add(p3);

        game = new Game(playerList);

        // Inyección de colaboradores simulados (Mocks) en los campos privados de Game
        injectField(game, "board", mockBoard);
        injectField(game, "deck", mockDeck);
    }

    private void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    // =========================================================================
    // 1. VALIDACIÓN EN CONSTRUCTOR DE GAME
    // =========================================================================
    @Nested
    @DisplayName("1. Validación del número y unicidad de jugadores en el constructor")
    class ConstructorValidationTests {

        @Test
        @DisplayName("Lanza IllegalArgumentException si la lista tiene menos de 3 jugadores")
        void constructor_lessThanThreePlayers_throwsIllegalArgumentException() {
            ArrayList<Player> twoPlayers = new ArrayList<>();
            twoPlayers.add(new Player("Alice", Color.RED));
            twoPlayers.add(new Player("Bob", Color.BLUE));

            assertThrows(IllegalArgumentException.class, () -> new Game(twoPlayers));
        }

        @Test
        @DisplayName("Lanza IllegalArgumentException si la lista tiene más de 4 jugadores")
        void constructor_moreThanFourPlayers_throwsIllegalArgumentException() {
            ArrayList<Player> fivePlayers = new ArrayList<>();
            fivePlayers.add(new Player("P1", Color.RED));
            fivePlayers.add(new Player("P2", Color.BLUE));
            fivePlayers.add(new Player("P3", Color.GREEN));
            fivePlayers.add(new Player("P4", Color.YELLOW));
            fivePlayers.add(new Player("P5", Color.WHITE));

            assertThrows(IllegalArgumentException.class, () -> new Game(fivePlayers));
        }

        @Test
        @DisplayName("Lanza IllegalArgumentException si hay jugadores con nombres duplicados")
        void constructor_duplicatePlayerNames_throwsIllegalArgumentException() {
            ArrayList<Player> duplicates = new ArrayList<>();
            duplicates.add(new Player("Alice", Color.RED));
            duplicates.add(new Player("Alice", Color.BLUE));
            duplicates.add(new Player("Bob", Color.GREEN));

            assertThrows(IllegalArgumentException.class, () -> new Game(duplicates));
        }
    }

    // =========================================================================
    // 2. AISLAMIENTO DE DECK AL COMPRAR CARTAS DE DESARROLLO (MOCKS)
    // =========================================================================
    @Nested
    @DisplayName("2. Compra de Cartas de Desarrollo aislando Deck y Player")
    class BuyDevCardMockTests {

        @Test
        @DisplayName("buyDevCard sin recursos devuelve código 1 de error")
        void buyDevCard_insufficientResources_returnsErrorCodeOne() {
            Player p = new Player("Buyer", Color.RED);
            p.setNumberResourcesType("ORE", 0);
            p.setNumberResourcesType("WOOL", 0);
            p.setNumberResourcesType("GRAIN", 0);

            assertEquals(1, game.buyDevCard(p));
        }

        @Test
        @DisplayName("buyDevCard sin recursos nunca consulta el estado de la baraja simulada")
        void buyDevCard_insufficientResources_neverChecksMockDeck() {
            Player p = new Player("Buyer", Color.RED);
            p.setNumberResourcesType("ORE", 0);
            p.setNumberResourcesType("WOOL", 0);
            p.setNumberResourcesType("GRAIN", 0);

            game.buyDevCard(p);

            verify(mockDeck, never()).isEmpty();
        }

        @Test
        @DisplayName("buyDevCard con recursos suficientes comprueba si la baraja simulada está vacía")
        void buyDevCard_sufficientResources_checksIfMockDeckIsEmpty() {
            Player p = new Player("Buyer", Color.RED);
            p.setNumberResourcesType("ORE", 1);
            p.setNumberResourcesType("WOOL", 1);
            p.setNumberResourcesType("GRAIN", 1);

            game.buyDevCard(p);

            verify(mockDeck, times(1)).isEmpty();
        }

        @Test
        @DisplayName("buyDevCard con recursos cuando la baraja está vacía devuelve código 2")
        void buyDevCard_emptyDeck_returnsErrorCodeTwo() {
            Player p = new Player("Buyer", Color.RED);
            p.setNumberResourcesType("ORE", 1);
            p.setNumberResourcesType("WOOL", 1);
            p.setNumberResourcesType("GRAIN", 1);

            when(mockDeck.isEmpty()).thenReturn(true);

            assertEquals(2, game.buyDevCard(p));
        }
    }

    // =========================================================================
    // 3. AISLAMIENTO DE BOARD EN TIRADAS DE DADOS (MOCKS)
    // =========================================================================
    @Nested
    @DisplayName("3. Interacción con Board simulado en tiradas")
    class RollDiceMockTests {

        @Test
        @DisplayName("Una tirada productiva delega la distribución de recursos en el Board simulado")
        void roll_productiveRoll_delegatesToMockBoard() {
            Player p = new Player("Roller", Color.RED);

            // Bucle hasta obtener una tirada distinta de 7 para verificar interacción con Board
            int rollResult = 7;
            while (rollResult == 7) {
                rollResult = game.roll(p);
            }

            verify(mockBoard, atLeastOnce()).distributeResources(rollResult);
        }
    }

    // =========================================================================
    // 4. AISLAMIENTO DE BOARD AL MOVER EL LADRÓN (MOCKS)
    // =========================================================================
    @Nested
    @DisplayName("4. Movimiento de Ladrón aislando Board")
    class MoveRobberMockTests {

        @Test
        @DisplayName("Mover el ladrón a su misma ubicación actual devuelve false sin actualizar el tablero")
        void moveRobber_sameLocation_returnsFalse() {
            Location currentLoc = new Location(2, 2);
            when(mockBoard.getRobberLocation()).thenReturn(currentLoc);

            Player p = new Player("RobberMover", Color.RED);
            assertFalse(game.moveRobber(p, currentLoc));
        }

        @Test
        @DisplayName("Mover el ladrón a su misma ubicación actual nunca llama a setRobberLocation")
        void moveRobber_sameLocation_neverCallsSetRobberLocation() {
            Location currentLoc = new Location(2, 2);
            when(mockBoard.getRobberLocation()).thenReturn(currentLoc);

            Player p = new Player("RobberMover", Color.RED);
            game.moveRobber(p, currentLoc);

            verify(mockBoard, never()).setRobberLocation(any());
        }

        @Test
        @DisplayName("Mover el ladrón a una nueva ubicación llama a setRobberLocation en el Board simulado")
        void moveRobber_differentLocation_callsSetRobberLocation() {
            Location currentLoc = new Location(2, 2);
            Location newLoc = new Location(3, 3);
            when(mockBoard.getRobberLocation()).thenReturn(currentLoc);

            Tile mockNewTile = mock(Tile.class);
            Tile mockOldTile = mock(Tile.class);
            when(mockBoard.getTile(newLoc)).thenReturn(mockNewTile);
            when(mockBoard.getTile(currentLoc)).thenReturn(mockOldTile);

            Player p = new Player("RobberMover", Color.RED);
            game.moveRobber(p, newLoc);

            verify(mockBoard, times(1)).setRobberLocation(newLoc);
        }
    }

    // =========================================================================
    // 5. VALIDACIÓN DE LÍMITES DE CAPACIDAD DE ESTRUCTURAS
    // =========================================================================
    @Nested
    @DisplayName("5. Límites máximos de estructuras por jugador")
    class StructureCapacityLimitTests {

        @Test
        @DisplayName("buySettlement con 5 poblados devuelve código 2 de límite de capacidad")
        void buySettlement_capacityLimitReached_returnsCodeTwo() {
            Player p = new Player("Builder", Color.RED);
            p.setNumberResourcesType("BRICK", 2);
            p.setNumberResourcesType("LUMBER", 2);
            p.setNumberResourcesType("GRAIN", 2);
            p.setNumberResourcesType("WOOL", 2);
            for (int i = 0; i < 5; i++) {
                p.addSettlement();
            }

            assertEquals(2, game.buySettlement(p));
        }

        @Test
        @DisplayName("buyRoad con 15 carreteras devuelve código 2 de límite de capacidad")
        void buyRoad_capacityLimitReached_returnsCodeTwo() {
            Player p = new Player("Builder", Color.RED);
            p.setNumberResourcesType("BRICK", 2);
            p.setNumberResourcesType("LUMBER", 2);
            for (int i = 0; i < 15; i++) {
                p.addRoadCount();
            }

            assertEquals(2, game.buyRoad(p));
        }

        @Test
        @DisplayName("buyCity con 4 ciudades devuelve código 2 de límite de capacidad")
        void buyCity_capacityLimitReached_returnsCodeTwo() {
            Player p = new Player("Builder", Color.RED);
            p.setNumberResourcesType("GRAIN", 3);
            p.setNumberResourcesType("ORE", 4);
            for (int i = 0; i < 4; i++) {
                p.upCity();
            }

            assertEquals(2, game.buyCity(p));
        }
    }
}
