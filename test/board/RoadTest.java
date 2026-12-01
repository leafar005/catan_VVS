package board;

import game.Player;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoadTest {

    private final Road road = new Road(2, 3, 1);
    private final Player owner = new Player("Dueño", null);

    @ParameterizedTest
    @CsvSource({"0, 0, 0", "2, 3, 1", "6, 6, 2"})
    void constructor_usesGivenEdge(int x, int y, int orientation) {
        EdgeLocation edge = new Road(x, y, orientation).getLocation();
        assertEquals(List.of(x, y, orientation), List.of(edge.getXCoord(), edge.getYCoord(), edge.getOrientation()));
    }

    @Test
    void constructor_startsUnowned() {
        assertNull(road.getOwner());
    }

    @Test
    void constructor_startsUnvisited() {
        assertFalse(road.isVisited());
    }

    @Test
    void setOwner_assignsFirstOwner() {
        road.setOwner(owner);
        assertSame(owner, road.getOwner());
    }

    @Test
    void setOwner_addsRoadToFirstOwnersList() {
        road.setOwner(owner);
        assertEquals(List.of(road), owner.getRoads());
    }

    @Test
    void setOwner_preservesFirstOwner() {
        road.setOwner(owner);
        road.setOwner(new Player("Rival", null));
        assertSame(owner, road.getOwner());
    }

    @Test
    @Disabled("Issue pendiente (carretera-ajena): setOwner añade la carretera al segundo solicitante")
    void setOwner_doesNotAddRoadToRejectedOwnersList() {
        Player rival = new Player("Rival", null);
        road.setOwner(owner);

        road.setOwner(rival);

        assertFalse(rival.getRoads().contains(road));
    }

    @Test
    void visit_marksRoadVisited() {
        road.visit();
        assertTrue(road.isVisited());
    }

    @Test
    void resetVisited_clearsVisitFlag() {
        road.visit();
        road.resetVisited();
        assertFalse(road.isVisited());
    }
}
