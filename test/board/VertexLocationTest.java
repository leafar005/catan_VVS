package board;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VertexLocationTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void constructor_keepsVertexOrientation(int orientation) {
        assertEquals(orientation, new VertexLocation(2, 3, orientation).getOrientation());
    }
}
