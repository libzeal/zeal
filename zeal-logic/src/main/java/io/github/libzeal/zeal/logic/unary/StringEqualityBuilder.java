package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Comparison;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Observation;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.RationaleTemplate;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * A builder used to create conditions that pass if a string equals an expected
 * string. If the strings differ, the condition shows where they differ. For any
 * other check, use {@link ConditionBuilder} instead.
 * <p>
 * The string is either the subject itself or is obtained from the subject:
 * <pre>{@code
 * StringEqualityBuilder.equalTo("Ada Lovelace").build();
 *
 * StringEqualityBuilder.observing(Person::name)
 *         .equalTo("Ada Lovelace")
 *         .name("hasName[Ada Lovelace]")
 *         .hint("Person has the wrong name")
 *         .build();
 * }</pre>
 * The expected string is only supplied once: the check, the expected and actual
 * values, and the index of the first difference are all derived from it. If
 * either string is {@code null}, there are no characters to compare, so both
 * values are shown as they are.
 *
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
public final class StringEqualityBuilder<S> {

    private static final String DEFAULT_HINT = "Subject is not equal to expected";
    private static final String DEFAULT_EXPLANATION = "Subject is equal to expected";

    private final Function<? super S, String> observe;
    private final @Nullable String expected;
    private boolean nullable = false;
    private @Nullable String name = null;
    private @Nullable String negatedExpected = null;
    private String hint = DEFAULT_HINT;
    private String explanation = DEFAULT_EXPLANATION;

    private StringEqualityBuilder(final Function<? super S, String> observe, final @Nullable String expected) {
        this.observe = observe;
        this.expected = expected;
    }

    /**
     * Creates a builder for a condition that passes if the subject equals the
     * supplied string. If the string is obtained from the subject, the
     * {@link #observing(Function)} method should be used instead.
     *
     * @param expected
     *         The expected string.
     *
     * @return The builder (fluent interface).
     */
    public static StringEqualityBuilder<String> equalTo(final @Nullable String expected) {
        return new StringEqualityBuilder<>(Function.identity(), expected);
    }

    /**
     * Creates a builder for a condition that checks a string obtained from the
     * subject, such as its name.
     *
     * @param observe
     *         The function used to obtain the string from the subject.
     * @param <S>
     *         The type of the subject.
     *
     * @return The observation builder (fluent interface), which is used to
     * supply the expected string.
     *
     * @throws NullPointerException
     *         The supplied observation function is {@code null}.
     */
    public static <S> Observing<S> observing(final Function<? super S, String> observe) {
        return new Observing<>(observe);
    }

    /**
     * Allows the condition to have a null subject. The observation function
     * must then accept {@code null}.
     *
     * @return The builder (fluent interface).
     */
    public StringEqualityBuilder<S> nullable() {
        this.nullable = true;
        return this;
    }

    /**
     * Sets the name of the condition. The name defaults to {@code isEqualTo}
     * with the expected string, such as {@code isEqualTo[foo]}.
     *
     * @param name
     *         The desired name.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    public StringEqualityBuilder<S> name(final String name) {
        this.name = requireNonNull(name);
        return this;
    }

    /**
     * Sets the expected value of the negation of the condition. This value
     * defaults to anything except the expected string.
     *
     * @param negatedExpected
     *         The desired expected value of the negation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied expected value is {@code null}.
     */
    public StringEqualityBuilder<S> negatedExpected(final String negatedExpected) {
        this.negatedExpected = requireNonNull(negatedExpected);
        return this;
    }

    /**
     * Sets the hint shown when the strings differ. The index of the first
     * difference is added to the end of the hint, such as
     * {@code Person has the wrong name (first difference at index 10)}.
     *
     * @param hint
     *         The desired hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied hint is {@code null}.
     */
    public StringEqualityBuilder<S> hint(final String hint) {
        this.hint = requireNonNull(hint);
        return this;
    }

    /**
     * Sets the explanation shown when the strings are equal.
     *
     * @param explanation
     *         The desired explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied explanation is {@code null}.
     */
    public StringEqualityBuilder<S> explanation(final String explanation) {
        this.explanation = requireNonNull(explanation);
        return this;
    }

    /**
     * Creates the condition based on the current state of the builder.
     *
     * @return The built condition.
     */
    public Condition<S> build() {

        final String name = this.name != null ? this.name : Conditions.equalToName(expected);
        final String hint = this.hint;
        final String explanation = this.explanation;
        final String negatedExpected = this.negatedExpected != null
                ? this.negatedExpected
                : Conditions.anythingExcept(expected);

        final Observation<S, String> observation = new Observation<>(nullable, observe, this::isEqual);
        final Hints<S, String> hints = new Hints<>(
                context -> hint + differenceFrom(context.observed()),
                context -> explanation,
                context -> explanation,
                context -> hint + differenceFrom(context.observed())
        );
        final RationaleTemplate<S, String> rationale = new RationaleTemplate<>(
                Description.of(expected),
                Text.of(negatedExpected),
                context -> compare(context.observed()),
                hints
        );

        return subject -> new ObservableUnaryExpression<>(name, subject, observation, rationale, false);
    }

    private boolean isEqual(final @Nullable String actual) {
        return Objects.equals(expected, actual);
    }

    private Comparison compare(final @Nullable String actual) {

        if (expected == null || actual == null || isEqual(actual)) {
            return new Comparison(Description.of(expected), Description.of(actual));
        }

        final Diff.Pair diff = Diff.between(expected, actual);

        return new Comparison(diff.expected(), diff.actual());
    }

    private String differenceFrom(final @Nullable String actual) {

        if (expected == null || actual == null || isEqual(actual)) {
            return "";
        }

        final int index = Diff.between(expected, actual).expected().firstDiffIndex().orElseThrow();

        return " (first difference at index " + index + ")";
    }

    /**
     * Builder used to supply the string that the observed string is expected to
     * equal.
     *
     * @param observe
     *         The function used to obtain the string from the subject.
     * @param <S>
     *         The type of the subject.
     */
    public record Observing<S>(Function<? super S, String> observe) {

        /**
         * Creates a new observation builder.
         *
         * @param observe
         *         The function used to obtain the string from the subject.
         *
         * @throws NullPointerException
         *         The supplied observation function is {@code null}.
         */
        public Observing {
            requireNonNull(observe);
        }

        /**
         * Creates a builder for a condition that passes if the observed string
         * equals the supplied string.
         *
         * @param expected
         *         The expected string.
         *
         * @return The builder (fluent interface).
         */
        public StringEqualityBuilder<S> equalTo(final @Nullable String expected) {
            return new StringEqualityBuilder<>(observe, expected);
        }
    }
}
