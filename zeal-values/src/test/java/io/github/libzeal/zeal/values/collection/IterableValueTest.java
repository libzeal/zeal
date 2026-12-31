package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.values.ObjectValueTest;
import io.github.libzeal.zeal.values.core.test.ValueTestCaseBuilder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IterableValueTest extends ObjectValueTest<Iterable<String>, IterableValue<String>>
    implements SequenceValueContract<Iterable<String>, IterableValue<String>> {

    // Plain iterables use identity for equals, hashCode, and toString, so the same instances must be returned each time
    private static final Iterable<String> VALUE_A = iterableOf("foo");
    private static final Iterable<String> VALUE_B = iterableOf("bar");

    @Override
    protected IterableValue<String> expression(final Iterable<String> value) {
        return new IterableValue<>(value);
    }

    @Override
    protected Iterable<String> nonNullValueA() {
        return VALUE_A;
    }

    @Override
    protected Iterable<String> nonNullValueB() {
        return VALUE_B;
    }

    @Override
    public Iterable<String> subjectOf(final String... elements) {
        return iterableOf(elements);
    }

    private static Iterable<String> iterableOf(final String... elements) {
        final List<String> list = List.of(elements);
        return list::iterator;
    }

    // ---- duplicate elements ----

    @Test
    void givenTwoOccurrences_whenIncludesExactlyTwice_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "a", "b"))
            .expression(value -> value.includesExactly("a", 2))
            .result(true)
            .name("includesExactly[a, 2]")
            .expected("found 'a' 2 times")
            .actual("found 'a' 2 times")
            .run();
    }

    // ---- collection subjects (size, includes, and occurrences delegate to the collection) ----

    @Nested
    class GivenCollectionSubject implements SequenceValueContract<Iterable<String>, IterableValue<String>> {

        @Override
        public ValueTestCaseBuilder<Iterable<String>, IterableValue<String>> newTestCase() {
            return ValueTestCaseBuilder.forValue(IterableValue::new);
        }

        @Override
        public Iterable<String> subjectOf(final String... elements) {
            return Arrays.asList(elements);
        }

        @Test
        void givenTwoOccurrences_whenIncludesExactlyTwice_thenTrue() {
            newTestCase()
                .subject(subjectOf("a", "a", "b"))
                .expression(value -> value.includesExactly("a", 2))
                .result(true)
                .name("includesExactly[a, 2]")
                .expected("found 'a' 2 times")
                .actual("found 'a' 2 times")
                .run();
        }

        @Test
        void givenCountingCollection_whenHasSizeOf_thenSizeUsedWithoutIterating() {

            final CountingCollection collection = new CountingCollection(100);

            newTestCase()
                .subject(collection)
                .expression(value -> value.hasSizeOf(100))
                .result(true)
                .name("hasSizeOf[100]")
                .expected("size = 100")
                .actual("size = 100")
                .run();

            assertTrue(collection.read() <= NAMED_ELEMENTS, "Read " + collection.read() + " elements");
        }

        @Test
        void givenCountingCollection_whenIncludes_thenContainsUsedWithoutIterating() {

            final CountingCollection collection = new CountingCollection(100);

            newTestCase()
                .subject(collection)
                .expression(value -> value.includes("e99"))
                .result(true)
                .name("includes[e99]")
                .expected("includes[e99]")
                .actual("includes[e99]")
                .run();

            assertTrue(collection.read() <= NAMED_ELEMENTS, "Read " + collection.read() + " elements");
        }

        @Test
        void givenCollectionNotPermittingNull_whenIncludesNull_thenFalse() {
            newTestCase()
                .subject(List.of("a", "b"))
                .expression(value -> value.includes(null))
                .result(false)
                .name("includes[(null)]")
                .expected("includes[(null)]")
                .actual("excludes[(null)]")
                .run();
        }

        @Test
        void givenCollectionThrowingForNonNullNeedle_whenIncludes_thenExceptionPropagated() {

            final IterableValue<String> value = new IterableValue<>(collectionThrowingOnSearch("a", "b")).includes("a");

            assertThrows(NullPointerException.class, () -> value.evaluate(defaults()));
        }

        // A collection that fails when searched, which ensures that only a null needle is treated as not found
        private static Collection<String> collectionThrowingOnSearch(final String... elements) {

            final List<String> list = Arrays.asList(elements);

            return new AbstractCollection<>() {

                @Override
                public Iterator<String> iterator() {
                    return list.iterator();
                }

                @Override
                public int size() {
                    return list.size();
                }

                @Override
                public boolean contains(final Object o) {
                    throw new NullPointerException("Searched");
                }
            };
        }

        // The number of elements read to name a value of a collection
        private static final int NAMED_ELEMENTS = 25;

        // A collection that counts the elements read through its iterator, which ensures that the collection's own size
        // and contains are used: naming the value reads only its first elements, while iterating to find the size or
        // the last element would read all of them
        private static final class CountingCollection extends AbstractCollection<String> {

            private final List<String> elements;
            private int read = 0;

            private CountingCollection(final int size) {
                this.elements = IntStream.range(0, size).mapToObj(i -> "e" + i).toList();
            }

            @Override
            public Iterator<String> iterator() {

                final Iterator<String> iterator = elements.iterator();

                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return iterator.hasNext();
                    }

                    @Override
                    public String next() {
                        read++;
                        return iterator.next();
                    }
                };
            }

            @Override
            public int size() {
                return elements.size();
            }

            @Override
            public boolean contains(final Object o) {
                return elements.contains(o);
            }

            private int read() {
                return read;
            }
        }
    }
}
