package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.values.ObjectValueTest;
import org.junit.jupiter.api.Test;

class ArrayValueTest extends ObjectValueTest<String[], ArrayValue<String>>
    implements OrderedSequenceValueContract<String[], ArrayValue<String>> {

    // Arrays use identity for equals, hashCode, and toString, so the same instances must be returned each time
    private static final String[] VALUE_A = {"foo"};
    private static final String[] VALUE_B = {"bar"};

    @Override
    protected ArrayValue<String> expression(final String[] value) {
        return new ArrayValue<>(value);
    }

    @Override
    protected String[] nonNullValueA() {
        return VALUE_A;
    }

    @Override
    protected String[] nonNullValueB() {
        return VALUE_B;
    }

    @Override
    public String[] subjectOf(final String... elements) {
        return elements;
    }

    // -------------------------------------------------------------------------
    // includesExactly
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // includesAll
    // -------------------------------------------------------------------------

    @Test
    void givenOneDesiredMissingAndDuplicateSubjectElements_whenIncludesAll_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "a", "b"))
            .expression(value -> value.includesAllOf("a", "c"))
            .result(false)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [c]")
            .run();
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentInstanceWithSameElements_whenIsEqualTo_thenTrue() {
        newTestCase()
            .subject(new String[]{"foo", "bar"})
            .expression(value -> value.isEqualTo(new String[]{"foo", "bar"}))
            .result(true)
            .name("isEqualTo[[foo, bar]]")
            .expected("[foo, bar]")
            .actual("[foo, bar]")
            .hint("Subject is equal to expected (using equals)")
            .run();
    }

    @Test
    void givenDifferentElements_whenIsEqualTo_thenFalse() {
        newTestCase()
            .subject(new String[]{"foo", "bar"})
            .expression(value -> value.isEqualTo(new String[]{"bar", "foo"}))
            .result(false)
            .name("isEqualTo[[bar, foo]]")
            .expected("[bar, foo]")
            .actual("[foo, bar]")
            .hint("Subject is not equal to expected (using equals)")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentInstanceWithSameElements_whenIsNotEqualTo_thenFalse() {
        newTestCase()
            .subject(new String[]{"foo", "bar"})
            .expression(value -> value.isNotEqualTo(new String[]{"foo", "bar"}))
            .result(false)
            .name("isNotEqualTo[[foo, bar]]")
            .expected("anything except [foo, bar]")
            .actual("[foo, bar]")
            .hint("Subject is equal to expected (using equals)")
            .run();
    }

    @Test
    void givenDifferentElements_whenIsNotEqualTo_thenTrue() {
        newTestCase()
            .subject(new String[]{"foo", "bar"})
            .expression(value -> value.isNotEqualTo(new String[]{"foo"}))
            .result(true)
            .name("isNotEqualTo[[foo]]")
            .expected("anything except [foo]")
            .actual("[foo, bar]")
            .hint("Subject is not equal to expected (using equals)")
            .run();
    }
}
