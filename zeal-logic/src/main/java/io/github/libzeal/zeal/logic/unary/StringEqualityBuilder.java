package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.CharacterMatcher;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Message;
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
 * other condition, use {@link ConditionBuilder} instead.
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
 * <p>
 * Use {@link #ignoringCase()} if the strings may differ in case.
 *
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
public final class StringEqualityBuilder<S> {

    private static final String DEFAULT_HINT = "Subject is not equal to expected";
    private static final String DEFAULT_EXPLANATION = "Subject is equal to expected";
    private static final String IGNORING_CASE = ", ignoring case";

    private final Function<? super S, String> observe;
    private final @Nullable String expected;
    private boolean nullable = false;
    private boolean ignoringCase = false;
    private @Nullable Description name = null;
    private @Nullable Statement negatedExpected = null;
    private @Nullable String hint = null;
    private @Nullable String explanation = null;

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
        return name(ConditionName.of(name));
    }

    /**
     * Sets the name of the condition. The name defaults to {@code isEqualTo}
     * with the expected string, such as {@code isEqualTo[foo]}.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link ConditionName}, whose values are laid out by the formatter.
     *
     * @param name
     *         The desired name.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    public StringEqualityBuilder<S> name(final Description name) {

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

        return negatedExpected(Statement.of(negatedExpected));
    }

    /**
     * Sets the expected value of the negation of the condition as a statement
     * that contains values. This value defaults to "anything except" the
     * expected string.
     *
     * @param negatedExpected
     *         The statement of the desired expected value of the negation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public StringEqualityBuilder<S> negatedExpected(final Statement negatedExpected) {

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
     * Ignores case when comparing the strings, using the same rules as
     * {@link String#equalsIgnoreCase(String)}. Differences in case are not
     * shown as differences, and the default name, hint, explanation, and
     * negated expected value state that case is ignored.
     *
     * @return The builder (fluent interface).
     */
    public StringEqualityBuilder<S> ignoringCase() {

        this.ignoringCase = true;

        return this;
    }

    /**
     * Creates the condition based on the current state of the builder.
     *
     * @return The built condition.
     */
    public Condition<S> build() {

        // The strings are compared when the subject is observed, so that the
        // check, the values, and the hints all share a single comparison
        final boolean ignoringCase = this.ignoringCase;
        final Function<S, Compared> compare = subject -> Compared.of(this.expected, observe.apply(subject), ignoringCase);

        final String suffix = ignoringCase ? IGNORING_CASE : "";
        final Description name = this.name != null ? this.name : defaultName();
        final Statement hint = Statement.of(this.hint != null ? this.hint : DEFAULT_HINT + suffix);
        final Statement explanation = Statement.of(this.explanation != null ? this.explanation : DEFAULT_EXPLANATION + suffix);
        final Description expected = Description.of(this.expected);
        final Statement negatedExpected = this.negatedExpected != null
                ? this.negatedExpected
                : Statement.of(Conditions.anythingExcept(expected).literal(suffix));

        final Observation<S, Compared> observation = new Observation<>(nullable, compare, Compared::isEqual);
        final Message<S, Compared> failed = context -> context.observed().withDifference(hint);
        final Message<S, Compared> passed = context -> explanation;
        final Hints<S, Compared> hints = new Hints<>(failed, passed, passed, failed);
        final RationaleTemplate<S, Compared> rationale = new RationaleTemplate<>(
                capture -> expected,
                (expectedValue, capture) -> negatedExpected.describe(capture),
                (context, capture) -> context.observed().values(),
                hints
        );

        return subject -> new ObservableUnaryExpression<>(name, subject, observation, rationale, false);
    }

    private ConditionName defaultName() {
        return ignoringCase ? ConditionName.of("isEqualToIgnoringCase", expected) : Conditions.equalToName(expected);
    }

    /**
     * The result of comparing the observed string with the expected string. The
     * diff is {@code null} if the strings are equal or if either of them is
     * {@code null}.
     */
    private record Compared(
            @Nullable String expected,
            @Nullable String actual,
            boolean isEqual,
            Diff.@Nullable Pair diff
    ) {

        private static Compared of(
                final @Nullable String expected,
                final @Nullable String actual,
                final boolean ignoringCase
        ) {

            if (expected == null || actual == null) {
                return new Compared(expected, actual, Objects.equals(expected, actual), null);
            }

            final boolean isEqual = ignoringCase ? expected.equalsIgnoreCase(actual) : expected.equals(actual);

            if (isEqual) {
                return new Compared(expected, actual, true, null);
            }

            final CharacterMatcher matcher = ignoringCase ? CharacterMatcher.IGNORING_CASE : CharacterMatcher.EXACT;

            return new Compared(expected, actual, false, Diff.between(expected, actual, matcher));
        }

        private Comparison values() {
            return diff == null
                    ? new Comparison(Description.of(expected), Description.of(actual))
                    : new Comparison(diff.expected(), diff.actual());
        }

        /**
         * Adds the index of the first difference between the strings to the
         * supplied hint, if there is a difference to report.
         *
         * @param hint
         *         The hint.
         *
         * @return The hint with the index added, or the supplied hint if the
         * strings are equal or either is {@code null}.
         */
        private Statement withDifference(final Statement hint) {

            if (diff == null) {
                return hint;
            }
            else {
                return hint.literal(" (first difference at index ")
                        .value(diff.expected().firstDiffIndex().orElseThrow())
                        .literal(")");
            }
        }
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
