package board;

import game.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SettlementTest {

    @ParameterizedTest
    @CsvSource({"0, 0, 0", "2, 3, 1", "6, 6, 0"})
    void constructor_usesGivenVertex(int x, int y, int orientation) {
        VertexLocation vertex = new Settlement(x, y, orientation).getLocation();
        assertEquals(List.of(x, y, orientation), List.of(vertex.getXCoord(), vertex.getYCoord(), vertex.getOrientation()));
    }

    @Test
    void constructor_setsSettlementType() {
        assertEquals(0, new Settlement(2, 2, 0).getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"BRICK", "WOOL", "ORE", "GRAIN", "LUMBER"})
    void giveResources_addsOneUnitToOwnersStock(String resource) {
        Settlement settlement = new Settlement(2, 2, 0);
        Player owner = new Player("Dueño", null);
        settlement.setOwner(owner);
        owner.setNumberResourcesType(resource, 3);

        settlement.giveResources(resource);

        assertEquals(4, owner.getNumberResourcesType(resource));
    }
}
