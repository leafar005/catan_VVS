package board;

import game.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CityTest {

    private final VertexLocation location = new VertexLocation(2, 3, 1);
    private final City city = new City(location);

    @Test
    void constructor_keepsGivenLocation() {
        assertSame(location, city.getLocation());
    }

    @Test
    void constructor_setsCityType() {
        assertEquals(1, city.getType());
    }

    @ParameterizedTest
    @CsvSource({"BRICK, 0", "ORE, 1", "WOOL, 4", "GRAIN, 17", "LUMBER, 18"})
    void giveResources_addsTwoUnitsToOwnersStock(String resource, int before) {
        Player owner = new Player("Dueño", null);
        city.setOwner(owner);
        owner.setNumberResourcesType(resource, before);

        city.giveResources(resource);

        assertEquals(before + 2, owner.getNumberResourcesType(resource));
    }
}
