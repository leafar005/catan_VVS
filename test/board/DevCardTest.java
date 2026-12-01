package board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DevCardTest {

    @ParameterizedTest
    @ValueSource(strings = {"Knight", "Victory Point"})
    void constructor_storesMainType(String type) {
        assertEquals(type, new DevCard(type).getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Knight", "Victory Point"})
    void constructor_withoutSubtypeLeavesItNull(String type) {
        assertNull(new DevCard(type).getSubType());
    }

    @Test
    void constructor_withSubtypeKeepsTheMainType() {
        assertEquals("Progress", new DevCard("Progress", "Monopoly").getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Road building", "Year of plenty", "Monopoly"})
    void constructor_keepsProgressSubtype(String subtype) {
        assertEquals(subtype, new DevCard("Progress", subtype).getSubType());
    }
}
