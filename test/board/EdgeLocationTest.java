package board;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EdgeLocationTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void constructor_keepsEdgeOrientation(int orientation) {
        assertEquals(orientation, new EdgeLocation(2, 3, orientation).getOrientation());
    }
}
