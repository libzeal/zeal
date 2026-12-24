package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * A simple {@link Rationale} implementation that stores descriptions of the
 * expected and actual values, and a hint, which are already constructed without
 * any indirection. Values supplied as strings are stored as textual
 * descriptions containing the whole string.
 *
 * @author Justin Albano
 */
public final class SimpleRationale implements Rationale {

    private static final SimpleRationale EMPTY = new SimpleRationale("", "");
    private final Description expected;
    private final Description actual;
    private final @Nullable Description hint;
    private final @Nullable Description negatedExpected;
    private final @Nullable Description negatedHint;

    /**
     * Creates an empty rationale, where the expected value, actual value, and
     * hint are all blank strings.
     *
     * @return An empty rationale.
     */
    public static SimpleRationale empty() {
        return EMPTY;
    }

    /**
     * Creates a new rationale without a hint.
     *
     * @param expected
     *         The expected value.
     * @param actual
     *         The actual value.
     */
    public SimpleRationale(final String expected, final String actual) {
        this(Text.of(requireNonNull(expected)), null, Text.of(requireNonNull(actual)), null, null);
    }

    /**
     * Creates a new rationale from descriptions of its expected and actual
     * values, with a negated expected value and negated hint. Unlike the
     * constructor that accepts strings, this records what was captured about
     * each value, such as the number of characters left out of an abnormally
     * large value.
     *
     * @param expected
     *         A description of the expected value.
     * @param negatedExpected
     *         A description of the expected value when the evaluation is
     *         negated. If {@code null}, the default of
     *         {@link Rationale#negatedExpected()} is used.
     * @param actual
     *         A description of the actual value.
     * @param hint
     *         A hint as to how the expected and actual values should match.
     * @param negatedHint
     *         The hint when the evaluation is negated. If {@code null}, the
     *         default of {@link Rationale#negatedHint()} is used.
     *
     * @throws NullPointerException
     *         The supplied expected or actual description is {@code null}.
     */
    public SimpleRationale(
            final Description expected,
            final @Nullable Description negatedExpected,
            final Description actual,
            final @Nullable Description hint,
            final @Nullable Description negatedHint
    ) {
        this.expected = requireNonNull(expected);
        this.actual = requireNonNull(actual);
        this.hint = hint;
        this.negatedExpected = negatedExpected;
        this.negatedHint = negatedHint;
    }

    @Override
    public Description expected() {
        return expected;
    }

    @Override
    public Description actual() {
        return actual;
    }

    @Override
    public Optional<Description> hint() {
        return Optional.ofNullable(hint);
    }

    @Override
    public Description negatedExpected() {
        return negatedExpected == null ? Rationale.super.negatedExpected() : negatedExpected;
    }

    @Override
    public Optional<Description> negatedHint() {
        return negatedHint == null ? Rationale.super.negatedHint() : Optional.of(negatedHint);
    }

    @Override
    public boolean equals(final Object o) {

        if (this == o) {
            return true;
        }
        if (!(o instanceof final SimpleRationale rationale)) {
            return false;
        }

        return Objects.equals(expected, rationale.expected) &&
                Objects.equals(actual, rationale.actual) &&
                Objects.equals(hint, rationale.hint) &&
                Objects.equals(negatedExpected, rationale.negatedExpected) &&
                Objects.equals(negatedHint, rationale.negatedHint);
    }

    @Override
    public int hashCode() {
        return Objects.hash(expected, actual, hint, negatedExpected, negatedHint);
    }
}
