package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Sequence;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks that capturing a very large value reads and keeps only as much of it
 * as the capture limits allow, so that the work done grows with the limits
 * rather than with the size of the value. Each check is arranged so that a
 * single limit stops the capture.
 */
class CaptureScalingTest {

    @Test
    void givenHugeCollectionOfShortElements_whenOf_thenOnlyMaximumNumberOfElementsRead() {

        final HugeCollection collection = new HugeCollection(Integer::toString);
        final Sequence description = (Sequence) Description.of(collection);

        assertEquals(CaptureLimits.MAX_SEQUENCE_ELEMENTS, collection.read);
        assertEquals(CaptureLimits.MAX_SEQUENCE_ELEMENTS, description.elements().size());
        assertEquals(Integer.MAX_VALUE - CaptureLimits.MAX_SEQUENCE_ELEMENTS, description.omitted());
    }

    @Test
    void givenHugeCollectionOfLongElements_whenOf_thenReadingStopsAtMaximumLength() {

        final int elementLength = 1_000;
        final HugeCollection collection = new HugeCollection(i -> "x".repeat(elementLength));
        final Sequence description = (Sequence) Description.of(collection);

        assertEquals(CaptureLimits.MAX_LENGTH / elementLength, collection.read);
        assertEquals(Integer.MAX_VALUE - collection.read, description.omitted());
    }

    @Test
    void givenHugeCollectionOfHugeElements_whenOf_thenCapturedTextBoundedByMaximumLength() {

        final HugeCollection collection = new HugeCollection(i -> "x".repeat(1_000_000));
        final Sequence description = (Sequence) Description.of(collection);

        assertEquals(1, collection.read);
        assertTrue(description.toString().length() <= 2 * CaptureLimits.MAX_LENGTH, description::toString);
    }

    @Test
    void givenHugeMapOfShortEntries_whenOf_thenOnlyMaximumNumberOfEntriesRead() {

        final HugeMap map = new HugeMap(Integer::toString);
        final Description.Map description = (Description.Map) Description.of(map);

        assertEquals(CaptureLimits.MAX_SEQUENCE_ELEMENTS, map.read);
        assertEquals(CaptureLimits.MAX_SEQUENCE_ELEMENTS, description.entries().size());
        assertEquals(Integer.MAX_VALUE - CaptureLimits.MAX_SEQUENCE_ELEMENTS, description.omitted());
    }

    @Test
    void givenHugeMapOfLongValues_whenOf_thenReadingStopsAtMaximumLength() {

        final HugeMap map = new HugeMap(i -> "x".repeat(1_000));
        final Description.Map description = (Description.Map) Description.of(map);

        assertTrue(map.read <= CaptureLimits.MAX_LENGTH / 1_000, () -> "Entries read: " + map.read);
        assertEquals(Integer.MAX_VALUE - map.read, description.omitted());
    }

    @Test
    void givenTenMillionElementArray_whenOf_thenOnlyMaximumNumberOfElementsCaptured() {

        final Sequence description = (Sequence) Description.of(new int[10_000_000]);

        assertEquals(CaptureLimits.MAX_SEQUENCE_ELEMENTS, description.elements().size());
        assertEquals(10_000_000 - CaptureLimits.MAX_SEQUENCE_ELEMENTS, description.omitted());
    }

    /**
     * A collection that reports holding as many elements as possible, creating
     * them only as they are read, counting how many are read, and failing if
     * its string representation is used.
     */
    private static final class HugeCollection extends AbstractCollection<String> {

        private final IntFunction<String> element;
        private int read;

        private HugeCollection(final IntFunction<String> element) {
            this.element = element;
        }

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public String next() {
                    return element.apply(read++);
                }
            };
        }

        @Override
        public int size() {
            return Integer.MAX_VALUE;
        }

        @Override
        public String toString() {
            throw new AssertionError("The string representation was used");
        }
    }

    /**
     * A map that reports holding as many entries as possible, creating them
     * only as they are read, counting how many are read, and failing if its
     * string representation is used.
     */
    private static final class HugeMap extends AbstractMap<Integer, String> {

        private final IntFunction<String> value;
        private int read;

        private HugeMap(final IntFunction<String> value) {
            this.value = value;
        }

        @Override
        public Set<Entry<Integer, String>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<Integer, String>> iterator() {
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return true;
                        }

                        @Override
                        public Entry<Integer, String> next() {
                            final int key = read++;
                            return new SimpleImmutableEntry<>(key, value.apply(key));
                        }
                    };
                }

                @Override
                public int size() {
                    return Integer.MAX_VALUE;
                }
            };
        }

        @Override
        public int size() {
            return Integer.MAX_VALUE;
        }

        @Override
        public String toString() {
            throw new AssertionError("The string representation was used");
        }
    }
}
