package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Text and values that make up part of the rationale of a condition, such as
 * its expected value, actual value, or hint (see {@link ConditionBuilder}). For
 * example:
 * <pre>{@code
 * final List<String> hobbits = List.of("Frodo", "Sam");
 *
 * ConditionBuilder.<String>of(hobbits::contains)
 *         .expected(Statement.of("one of ").value(hobbits))
 *         .hint(context -> Statement.ofValue(context.subject())
 *                 .literal(" is not one of ")
 *                 .value(hobbits))
 *         .build();
 * }</pre>
 * If the subject is {@code "Gollum"}, the hint of this condition is:
 * <pre>{@code
 * Gollum is not one of [Frodo, Sam]
 * }</pre>
 * Values should be added as they are, using {@link #value(Object)}, rather than
 * converted to text, so that formatters can lay out and shorten each value if
 * necessary. Nothing is added between the parts of a statement, so any spaces
 * must be included in the literal text.
 * <p>
 * A statement is immutable: each method that adds to a statement returns a new
 * statement, so a statement can be reused as the start of other statements.
 *
 * <h2>Statements and Descriptions</h2>
 * A statement is a template for a {@link Description}, rather than a
 * description itself. A description records what a value looked like at one
 * point in time, but the author of a condition writes a statement before it is
 * known how much of each value should be recorded. That depends on the result
 * of the evaluation, which is only decided once the subject has been evaluated
 * and any negation has been applied. A statement therefore holds on to the
 * values themselves, and an evaluation uses it as follows:
 * <ol>
 *     <li>The subject is evaluated and checked, which decides if the evaluation
 *     passed or failed.</li>
 *     <li>The result is decided from the outcome of the evaluation. If the
 *     expression is negated, the result is the opposite of the outcome.</li>
 *     <li>The statements that apply to the outcome are described, using the
 *     result to decide how much of each value is captured.</li>
 * </ol>
 * How much is captured only depends on the result, not on the outcome of the
 * check:
 * <pre>
 * Outcome of check   Negated   Result   Values are captured
 * passed             no        true     as a summary
 * failed             no        false    in full
 * passed             yes       false    in full
 * failed             yes       true     as a summary
 * </pre>
 * A false result is likely to be reported, so its values are captured in full
 * (see {@link Description#of(Object)}). A true result is rarely shown, so only
 * the first few elements of each collection, map, and array are captured (see
 * {@link Description#summaryOf(Object)}), which keeps passing conditions fast
 * however large their values are. Authors of conditions do not need to make
 * this choice: the same statement is used for either result.
 * <p>
 * Statements are described before the evaluation completes, so later changes to
 * a value do not change the evaluation. However, changes made to a value
 * between creating the statement and evaluating the condition are included,
 * since the value was not captured yet.
 *
 * @author Justin Albano
 */
public abstract sealed class Statement {

    private final @Nullable Statement previous;

    private Statement(final @Nullable Statement previous) {
        this.previous = previous;
    }

    /**
     * Creates a statement that starts with the supplied literal text.
     *
     * @param literal
     *         The literal text.
     *
     * @return The statement.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public static Statement of(final String literal) {
        return new Literal(null, new Phrase.Literal(literal));
    }

    /**
     * Creates a statement that starts with a value that is already described,
     * such as a name (see {@link ConditionName}) or a {@link Description.Diff}.
     * The description is used as it is, whatever the result of the evaluation,
     * so values that are not described yet should be supplied using
     * {@link #ofValue(Object)} instead.
     *
     * @param description
     *         The description.
     *
     * @return The statement.
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public static Statement of(final Description description) {
        return new Described(null, description);
    }

    /**
     * Obtains a statement without any parts. A hint or explanation that is this
     * statement is left out of the report, which is useful if there is only
     * something to explain in some cases:
     * <pre>{@code
     * .hint(context -> context.subject().isEmpty() ?
     *         Statement.of("Subject is empty") :
     *         Statement.empty())
     * }</pre>
     *
     * @return The empty statement.
     */
    public static Statement empty() {
        return Described.EMPTY;
    }

    /**
     * Creates a statement that starts with the supplied value. For example, the
     * following statement is described as {@code Gollum is not a hobbit}:
     * <pre>{@code
     * Statement.ofValue("Gollum").literal(" is not a hobbit");
     * }</pre>
     *
     * @param value
     *         The value.
     *
     * @return The statement.
     */
    public static Statement ofValue(final @Nullable Object value) {
        return new Value(null, value);
    }

    /**
     * Adds literal text to the end of this statement.
     *
     * @param text
     *         The literal text.
     *
     * @return A new statement that ends with the supplied text.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public final Statement literal(final String text) {
        return new Literal(this, new Phrase.Literal(text));
    }

    /**
     * Adds a value to the end of this statement. The value is described when
     * the condition is evaluated.
     *
     * @param value
     *         The value.
     *
     * @return A new statement that ends with the supplied value.
     */
    public final Statement value(final @Nullable Object value) {
        return new Value(this, value);
    }

    /**
     * Adds another statement to the end of this statement. For example, both of
     * the following are described in the same way:
     * <pre>{@code
     * Statement.of("Found ").append(Statement.ofValue("Frodo").literal(" in the Shire"));
     * Statement.of("Found ").value("Frodo").literal(" in the Shire");
     * }</pre>
     *
     * @param statement
     *         The statement to add.
     *
     * @return A new statement that ends with the supplied statement.
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public final Statement append(final Statement statement) {

        requireNonNull(statement);

        // Each statement only knows the part before it, so that adding a part
        // does not copy the parts that are already there
        final Deque<Statement> added = new ArrayDeque<>();

        for (Statement part = statement; part != null; part = part.previous) {
            added.push(part);
        }

        Statement joined = this;

        for (final Statement part : added) {
            joined = part.addedTo(joined);
        }

        return joined;
    }

    /**
     * Describes this statement. A statement with a single part is described as
     * that part alone, such as a {@link Description.Sequence} for a list, while
     * any other statement is described as a {@link Phrase}.
     *
     * @param capture
     *         How much of each value to capture.
     *
     * @return The description of this statement.
     */
    final Description describe(final Capture capture) {

        if (previous == null) {
            return describePart(capture);
        }

        // Every condition is described, even if it passes, so the parts are
        // added from last to first to an array that never needs to grow
        final Phrase.Fragment[] parts = new Phrase.Fragment[partCount()];
        int start = parts.length;

        for (Statement statement = this; statement != null; statement = statement.previous) {
            start -= statement.ownPartCount();
            statement.addTo(parts, start, capture);
        }

        return new Phrase(List.of(parts));
    }

    /**
     * Counts the parts of the phrase that describes this statement.
     * <p>
     * A statement is a chain: each statement holds a single piece and the
     * statement before it, so the chain can only be read from the last piece to
     * the first. Describing a statement therefore reads the chain twice:
     * <ol>
     *     <li>
     *         <strong>Count</strong>: The number of parts that each piece adds
     *         is summed (see {@link #ownPartCount()}). Text and values add one
     *         part, but a nested phrase or the name of a condition can add
     *         more. For example, {@code isEqualTo[5]} adds three:
     *         {@code isEqualTo[}, {@code 5}, and {@code ]}.
     *     </li>
     *     <li>
     *         <strong>Fill</strong>: An array of exactly that size is filled
     *         from the end. The start index begins at the length of the array,
     *         and each piece moves it back by the number of parts it adds, and
     *         then adds its parts from there.
     *     </li>
     * </ol>
     * For example, the following statement has three parts:
     * <pre>{@code
     * Statement.of("Found ").value("Frodo").literal(" in the Shire")
     * }</pre>
     * The array is filled as follows:
     * <pre>{@code
     * start = 2: [_, _, " in the Shire"]
     * start = 1: [_, Frodo, " in the Shire"]
     * start = 0: ["Found ", Frodo, " in the Shire"]
     * }</pre>
     * This keeps the parts in order without creating a reversed copy of the
     * chain, and the array never needs to grow.
     *
     * @return The number of parts.
     */
    private int partCount() {

        int count = 0;

        for (Statement statement = this; statement != null; statement = statement.previous) {
            count += statement.ownPartCount();
        }

        return count;
    }

    /**
     * Obtains the number of parts that the last part of this statement adds to
     * a phrase, which is more than one if it is a nested phrase.
     *
     * @return The number of parts.
     */
    abstract int ownPartCount();

    /**
     * Adds the last part of this statement to the end of another statement.
     *
     * @param previous
     *         The statement to add to, or {@code null} to start a statement
     *         with the part.
     *
     * @return A new statement that ends with the last part of this statement.
     */
    abstract Statement addedTo(@Nullable Statement previous);

    /**
     * Adds the last part of this statement to the supplied parts of a phrase.
     * The parts of a nested phrase are added individually.
     *
     * @param parts
     *         The parts to add to, which must have room for the parts of this
     *         statement (see {@link #ownPartCount()}).
     * @param start
     *         The index of the first part to add.
     * @param capture
     *         How much of each value to capture.
     */
    abstract void addTo(Phrase.Fragment[] parts, int start, Capture capture);

    /**
     * Describes the last part of this statement on its own.
     *
     * @param capture
     *         How much of each value to capture.
     *
     * @return The description of the last part.
     */
    abstract Description describePart(Capture capture);

    /**
     * A statement that ends with fixed text, such as {@code " is not one of "}.
     * The text is always shown in full, regardless of how much of each value is
     * captured. On its own, it is described as a {@link Phrase}, which is kept
     * so that a statement that is described many times only creates it once.
     */
    private static final class Literal extends Statement {

        private final Phrase.Literal literal;
        private @Nullable Phrase phrase = null;

        private Literal(final @Nullable Statement previous, final Phrase.Literal literal) {
            super(previous);
            this.literal = literal;
        }

        @Override
        Statement addedTo(final @Nullable Statement previous) {
            return new Literal(previous, literal);
        }

        @Override
        Description describePart(final Capture capture) {

            // Most conditions are constants, so the same text is described
            // every time. If threads describe it at once, their phrases are
            // equal

            Phrase described = phrase;

            if (described == null) {
                described = new Phrase(List.of(literal));
                phrase = described;
            }

            return described;
        }

        @Override
        void addTo(final Phrase.Fragment[] parts, final int start, final Capture capture) {
            parts[start] = literal;
        }

        @Override
        int ownPartCount() {
            return 1;
        }
    }

    /**
     * A statement that ends with a value, such as the subject of a condition.
     * The value is only described when the statement is, since how much of it
     * is captured depends on whether the evaluation passes. If the value
     * changes before then, the changed value is described.
     */
    private static final class Value extends Statement {

        private final @Nullable Object value;

        private Value(final @Nullable Statement previous, final @Nullable Object value) {
            super(previous);
            this.value = value;
        }

        @Override
        Statement addedTo(final @Nullable Statement previous) {
            return new Value(previous, value);
        }

        @Override
        Description describePart(final Capture capture) {
            return capture.describe(value);
        }

        @Override
        void addTo(final Phrase.Fragment[] parts, final int start, final Capture capture) {
            parts[start] = new Phrase.Value(capture.describe(value));
        }

        @Override
        int ownPartCount() {
            return 1;
        }
    }

    /**
     * A statement that ends with an existing description, such as a
     * {@link ConditionName} or a {@link Description.Diff}. The description is
     * used as it is, regardless of how much of each value is captured. If it is
     * joined with other parts, the parts of a phrase or the name of a condition
     * are added individually, and any other description is added as a single
     * value.
     */
    private static final class Described extends Statement {

        private static final Statement EMPTY = new Described(null, new Phrase(List.of()));

        private final Description description;

        private Described(final @Nullable Statement previous, final Description description) {
            super(previous);
            this.description = requireNonNull(description);
        }

        @Override
        Statement addedTo(final @Nullable Statement previous) {
            return new Described(previous, description);
        }

        @Override
        Description describePart(final Capture capture) {
            return description;
        }

        @Override
        int ownPartCount() {
            return partsOf(description).size();
        }

        @Override
        void addTo(final Phrase.Fragment[] parts, final int start, final Capture capture) {

            int index = start;

            for (final Phrase.Fragment part : partsOf(description)) {
                parts[index] = part;
                index++;
            }
        }

        /**
         * Obtains the parts that a description adds to a phrase.
         *
         * @param description
         *         The description.
         *
         * @return The parts of a phrase or the name of a condition, or a single
         * value for any other description.
         */
        private static List<Phrase.Fragment> partsOf(final Description description) {
            return switch (description) {
                case Phrase(final List<Phrase.Fragment> parts) -> parts;
                case final Description.ConditionName name ->
                        name.phrase().fragments();
                default -> List.of(new Phrase.Value(description));
            };
        }
    }
}
