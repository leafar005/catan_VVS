package board;

import net.jqwik.api.ForAll;
import net.jqwik.api.GenerationMode;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    @Nested
    class DrawingTests {

        private Deck deck;

        @BeforeEach
        void setUp() {
            deck = new Deck();
        }

        @ParameterizedTest
        @CsvSource({"Knight, 14", "Victory Point, 5", "Progress, 6"})
        void constructor_containsExpectedCountOfEachType(String type, long expected) {
            long count = IntStream.range(0, 25).mapToObj(i -> deck.draw())
                    .filter(Objects::nonNull).filter(card -> type.equals(card.getType())).count();
            assertEquals(expected, count);
        }

        @ParameterizedTest
        @CsvSource({"Road building, 2", "Year of plenty, 2", "Monopoly, 2"})
        void constructor_containsExpectedCountOfEachProgressSubtype(String subtype, long expected) {
            long count = IntStream.range(0, 25).mapToObj(i -> deck.draw())
                    .filter(Objects::nonNull).filter(card -> subtype.equals(card.getSubType())).count();
            assertEquals(expected, count);
        }

        @Test
        void draw_onlyYieldsTwentyFiveCards() {
            long count = IntStream.range(0, 26).mapToObj(i -> deck.draw()).filter(Objects::nonNull).count();
            assertEquals(25L, count);
        }

        @ParameterizedTest
        @CsvSource({"0, false", "1, false", "24, false", "25, true", "26, true"})
        void isEmpty_checksFirstAndLastDrawingBoundaries(int draws, boolean expected) {
            for (int i = 0; i < draws; i++) {
                deck.draw();
            }

            assertEquals(expected, deck.isEmpty());
        }

        @Test
        void draw_returnsNullAfterTheLastCard() {
            for (int i = 0; i < 25; i++) {
                deck.draw();
            }

            assertNull(deck.draw());
        }
    }

    @Property(tries = 60, generation = GenerationMode.RANDOMIZED)
    void shuffledDeckPreservesCountOfEverySelectedKind(@ForAll @IntRange(min = 0, max = 4) int kind) {
        List<String> kinds = List.of("Knight", "Victory Point", "Road building", "Year of plenty", "Monopoly");
        List<Long> expectedCounts = List.of(14L, 5L, 2L, 2L, 2L);
        Deck shuffledDeck = new Deck();
        long count = IntStream.range(0, 25).mapToObj(i -> shuffledDeck.draw())
                .map(card -> card.getSubType() == null ? card.getType() : card.getSubType())
                .filter(kinds.get(kind)::equals).count();

        assertEquals(expectedCounts.get(kind).longValue(), count);
    }
}
