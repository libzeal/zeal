package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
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
    private final int size;

    private Statement(final @Nullable Statement previous) {
        this.previous = previous;
        this.size = previous == null ? 1 : previous.size + 1;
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
     * such as a name (see {@link Names Names}) or a {@link Description.Diff}.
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

        Statement joined = this;

        for (final Statement part : statement.inOrder()) {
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

        final List<Phrase.Part> parts = new ArrayList<>(size);

        for (final Statement part : inOrder()) {
            part.addTo(parts, capture);
        }

        return new Phrase(parts);
    }

    private Statement[] inOrder() {

        // Each statement only knows the part before it, so that adding a part
        // does not copy the parts that are already there
        final Statement[] ordered = new Statement[size];
        int index = size;

        for (Statement part = this; part != null; part = part.previous) {
            index--;
            ordered[index] = part;
        }

        return ordered;
    }

    /**
     * Creates a statement that shows how this statement differs from another
     * statement that looks the same, by adding types to the values whose types
     * differ (see {@link TypedDescription}). The parts of the statements are
     * compared by position.
     *
     * @param other
     *         The statement that looks the same.
     *
     * @return A statement with types added, or this statement if the statements
     * are not made up of the same number of parts.
     */
    final Statement withTypesUnlike(final Statement other) {

        if (size != other.size) {
            return this;
        }

        final Statement[] others = other.inOrder();
        Statement typed = null;
        int index = 0;

        for (final Statement part : inOrder()) {
            typed = part.partWithTypesUnlike(others[index]).addedTo(typed);
            index++;
        }

        return requireNonNull(typed);
    }

    /**
     * Creates a statement whose last part is the last part of this statement,
     * with types added if it is a value that differs from the last part of the
     * other statement.
     *
     * @param other
     *         The statement to compare to.
     *
     * @return The statement with types added.
     */
    Statement partWithTypesUnlike(final Statement other) {
        return this;
    }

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
     * Describes the last part of this statement on its own.
     *
     * @param capture
     *         How much of each value to capture.
     *
     * @return The description of the last part.
     */
    abstract Description describePart(Capture capture);

    /**
     * Adds the last part of this statement to the supplied parts of a phrase.
     * The parts of a nested phrase are added individually.
     *
     * @param parts
     *         The parts to add to.
     * @param capture
     *         How much of each value to capture.
     */
    void addTo(final List<Phrase.Part> parts, final Capture capture) {
        switch (describePart(capture)) {
            case Phrase(final List<Phrase.Part> nested) -> parts.addAll(nested);
            case final Description description ->
                    parts.add(new Phrase.Value(description));
        }
    }

    private static final class Literal extends Statement {

        private final Phrase.Literal literal;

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
            return new Phrase(List.of(literal));
        }

        @Override
        void addTo(final List<Phrase.Part> parts, final Capture capture) {
            parts.add(literal);
        }
    }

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
        Statement partWithTypesUnlike(final Statement other) {
            return other instanceof final Value otherValue ?
                    Statement.of(TypedDescription.of(value, otherValue.value)) :
                    this;
        }

        @Override
        Description describePart(final Capture capture) {
            return capture.describe(value);
        }
    }

    private static final class Described extends Statement {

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
    }
}
