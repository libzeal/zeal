package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * An object that creates an expression based on a subject.
 *
 * @param <T>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Condition<T> {

    /**
     * Binds a subject to the condition to create an expression.
     *
     * @param subject
     *         The subject to bind.
     *
     * @return An expression resulting from binding the supplied subject with
     * the condition.
     */
    UnaryExpression<T> bind(@Nullable T subject);

    /**
     * Creates the negation of this condition, which passes when this condition
     * fails. The negation of each bound expression is created using
     * {@link UnaryExpression#negated(Description)}, so the negated expected
     * value and negated hint are used as the expected value and hint of the
     * negation, respectively.
     * <p>
     * A condition should only be negated when the desired condition is
     * literally "not" this condition. For example, {@code isNotEqualTo} is the
     * negation of {@code isEqualTo}, but {@code isLessThanOrEqualTo} is
     * <em>not</em> the negation of {@code isGreaterThan} for floating-point
     * values, since {@code NaN} is neither.
     *
     * @param name
     *         The name of the negation.
     *
     * @return The negation of this condition.
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    default Condition<T> negated(final String name) {
        return negated(Phrase.of(name));
    }

    /**
     * Creates the negation of this condition, which passes when this condition
     * fails. The negation of each bound expression is created using
     * {@link UnaryExpression#negated(Description)}, so the negated expected
     * value and negated hint are used as the expected value and hint of the
     * negation, respectively.
     * <p>
     * A condition should only be negated when the desired condition is
     * literally "not" this condition. For example, {@code isNotEqualTo} is the
     * negation of {@code isEqualTo}, but {@code isLessThanOrEqualTo} is
     * <em>not</em>= the negation of {@code isGreaterThan} for floating-point
     * values, since {@code NaN} is neither.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the negation.
     *
     * @return The negation of this condition.
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    default Condition<T> negated(final Description name) {

        requireNonNull(name);

        return subject -> bind(subject).negated(name);
    }

    default Condition<T> masked() {
        return subject -> {
            try {
                return Masking.mask(bind(subject), subject);
            }
            catch (final Throwable thrown) {
                throw Masking.replace(thrown, Expression.DEFAULT_NAME);
            }
        };
    }

    /**
     * A type-safe tautological condition that always results in a true
     * expression.
     *
     * @param <T>
     *         The type of the subject.
     *
     * @return A tautology.
     */
    static <T> Condition<T> tautology() {
        return subject -> new UnaryTerminalAdapter<>(
                subject,
                Expressions.tautology()
        );
    }

    /**
     * A type-safe contradictory condition that always results in a false
     * expression.
     *
     * @param <T>
     *         The type of the subject.
     *
     * @return A contradiction.
     */
    static <T> Condition<T> contradiction() {
        return subject -> new UnaryTerminalAdapter<>(
                subject,
                Expressions.contradiction()
        );
    }
}
