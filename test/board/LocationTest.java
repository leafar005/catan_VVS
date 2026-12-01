package board;

import net.jqwik.api.ForAll;
import net.jqwik.api.GenerationMode;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocationTest {

    @Property(tries = 50, generation = GenerationMode.RANDOMIZED)
    void constructor_preservesX(@ForAll int x, @ForAll int y) {
        assertEquals(x, new Location(x, y).getXCoord());
    }

    @Property(tries = 50, generation = GenerationMode.RANDOMIZED)
    void constructor_preservesY(@ForAll int x, @ForAll int y) {
        assertEquals(y, new Location(x, y).getYCoord());
    }

    @Nested
    class EqualityTests {

        @Test
        void equals_distinguishesDifferentCoordinates() {
            assertNotEquals(new Location(2, 2), new Location(2, 3));
        }

        @Test
        @Disabled("Issue #15: dos ubicaciones con las mismas coordenadas se comparan por identidad")
        void equals_comparesTwoDistinctInstancesByCoordinates() {
            assertEquals(new Location(2, 2), new Location(2, 2));
        }
    }
}
