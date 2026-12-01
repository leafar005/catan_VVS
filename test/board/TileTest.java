package board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TileTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"DESERT", "ORE"})
    void constructor_keepsTileTypeIncludingSea(String type) {
        assertEquals(type, new Tile(type).getType());
    }

    @ParameterizedTest
    @CsvSource({"0, 0, 0", "2, 3, 2", "6, 6, 12"})
    void constructor_keepsGivenRoll(int x, int y, int roll) {
        assertEquals(roll, new Tile(x, y, roll, "ORE").getNumber());
    }

    @Test
    void constructor_assignsGivenCoordinates() {
        Location location = new Tile(2, 3, 8, "ORE").getLocation();
        assertEquals(List.of(2, 3), List.of(location.getXCoord(), location.getYCoord()));
    }

    @Test
    void constructor_withoutFlagStartsWithoutRobber() {
        assertFalse(new Tile("ORE").hasRobber());
    }

    @Test
    void constructor_withFlagStartsWithRobber() {
        assertTrue(new Tile("DESERT", true).hasRobber());
    }

    @Test
    void setCoords_replacesPreviousLocation() {
        Tile tile = new Tile(0, 0, 5, "LUMBER");
        tile.setCoords(6, 5);
        Location location = tile.getLocation();
        assertEquals(List.of(6, 5), List.of(location.getXCoord(), location.getYCoord()));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2, 12})
    void setNumber_replacesPreviousNumber(int number) {
        Tile tile = new Tile(2, 3, 8, "ORE");
        tile.setNumber(number);
        assertEquals(number, tile.getNumber());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void setRobber_changesPreviousFlag(boolean expected) {
        Tile tile = new Tile("ORE", !expected);
        tile.setRobber(expected);
        assertEquals(expected, tile.hasRobber());
    }
}
