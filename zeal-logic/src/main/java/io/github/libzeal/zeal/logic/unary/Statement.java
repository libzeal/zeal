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
    private final int fragmentCount;

    private Statement(final @Nullable Statement previous, final int ownFragmentCount) {
        this.previous = previous;
        this.fragmentCount = ownFragmentCount + (previous == null ? 0 : previous.fragmentCount);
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

        // Each statement only knows the piece before it, so that adding a piece
        // does not copy the pieces that are already there
        final Deque<Statement> added = new ArrayDeque<>();

        for (Statement piece = statement; piece != null; piece = piece.previous) {
            added.push(piece);
        }

        Statement joined = this;

        for (final Statement piece : added) {
            joined = piece.withPrevious(joined);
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
            return describeLast(capture);
        }

        final PhraseBuilder phrase = new PhraseBuilder(fragmentCount);

        for (Statement piece = this; piece != null; piece = piece.previous) {
            piece.prependTo(phrase, capture);
        }

        return phrase.build();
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
    abstract Statement withPrevious(@Nullable Statement previous);

    void prependTo(final PhraseBuilder phrase, final Capture capture) {
        phrase.prepend(describeLast(capture));
    }

    /**
     * Describes the last part of this statement on its own.
     *
     * @param capture
     *         How much of each value to capture.
     *
     * @return The description of the last part.
     */
    abstract Description describeLast(Capture capture);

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
            super(previous, 1);
            this.literal = literal;
        }

        @Override
        Statement withPrevious(final @Nullable Statement previous) {
            return new Literal(previous, literal);
        }

        @Override
        Description describeLast(final Capture capture) {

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
        void prependTo(final PhraseBuilder phrase, final Capture capture) {
            phrase.prepend(literal);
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
            super(previous, 1);
            this.value = value;
        }

        @Override
        Statement withPrevious(final @Nullable Statement previous) {
            return new Value(previous, value);
        }

        @Override
        Description describeLast(final Capture capture) {
            return capture.describe(value);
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
            super(previous, fragmentCountOf(description));
            this.description = requireNonNull(description);
        }

        @Override
        Statement withPrevious(final @Nullable Statement previous) {
            return new Described(previous, description);
        }

        @Override
        Description describeLast(final Capture capture) {
            return description;
        }

        private static int fragmentCountOf(final Description description) {
            return switch (description) {
                case Phrase(final List<Phrase.Fragment> fragments) -> fragments.size();
                case final ConditionName name -> {
                    // The name is not converted to a phrase, since most names
                    // are only counted, rather than added to a phrase. The
                    // arguments are surrounded and separated by text
                    final int arguments = name.arguments().size();

                    yield arguments == 0 ? 1 : 2 * arguments + 1;
                }
                default -> 1;
            };
        }
    }

    private static final class PhraseBuilder {

        private final Phrase.Fragment[] fragments;
        private int index;

        private PhraseBuilder(final int fragmentCount) {
            this.fragments = new Phrase.Fragment[fragmentCount];
            this.index = fragmentCount;
        }

        private void prepend(final Description description) {
            switch (description) {
                case Phrase(final List<Phrase.Fragment> nested) -> prependAll(nested);
                case final ConditionName name -> prependAll(name.phrase().fragments());
                default -> prepend(new Phrase.Value(description));
            }
        }

        private void prependAll(final List<Phrase.Fragment> added) {
            for (final Phrase.Fragment fragment : added.reversed()) {
                prepend(fragment);
            }
        }

        private void prepend(final Phrase.Fragment fragment) {
            index--;
            fragments[index] = fragment;
        }

        private Phrase build() {
            return new Phrase(List.of(fragments));
        }
    }
}
