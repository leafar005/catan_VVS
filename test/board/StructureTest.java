package board;

import game.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class StructureTest {

    private final Structure structure = new Structure() {
        @Override
        public void giveResources(String resource) {
            throw new UnsupportedOperationException();
        }
    };

    @Test
    void constructor_startsUnowned() {
        assertNull(structure.getOwner());
    }

    @Test
    void setOwner_assignsFirstOwner() {
        Player first = new Player("Primero", null);
        structure.setOwner(first);
        assertSame(first, structure.getOwner());
    }

    @Test
    void setOwner_preservesFirstOwner() {
        Player first = new Player("Primero", null);
        structure.setOwner(first);
        structure.setOwner(new Player("Segundo", null));
        assertSame(first, structure.getOwner());
    }

    @Test
    void setLocation_replacesPreviousVertex() {
        structure.setLocation(new VertexLocation(0, 0, 0));
        VertexLocation next = new VertexLocation(6, 6, 1);
        structure.setLocation(next);
        assertSame(next, structure.getLocation());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void setType_storesChosenType(int type) {
        structure.setType(1 - type);
        structure.setType(type);
        assertEquals(type, structure.getType());
    }
}
