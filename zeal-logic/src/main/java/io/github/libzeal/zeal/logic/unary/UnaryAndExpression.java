package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.operator.AndExpression;

/**
 * A group of expressions with a single subject that passes if every one of its
 * children passes. This is a very common mechanism for expressions, such as
 * values, where a set of conditions are evaluated in sequence and all must be
 * true for the evaluation to be true.
 * <p>
 * Subclasses supply the subject, name, and children, but not how they are
 * evaluated. This ensures that the configuration is always followed. For
 * example:
 * <pre>{@code
 * final class HobbitExpression extends UnaryAndExpression<String> {
 *
 *     private final String hobbit;
 *
 *     HobbitExpression(String hobbit) {
 *         this.hobbit = hobbit;
 *     }
 *
 *     @Override
 *     public String subject() {
 *         return hobbit;
 *     }
 *
 *     @Override
 *     public List<Expression> children() {
 *         return List.of(
 *                 Conditions.<String>of("isNotBlank", s -> !s.isBlank()).bind(hobbit),
 *                 Conditions.<String>of("isShort", s -> s.length() < 9).bind(hobbit)
 *         );
 *     }
 * }
 * }</pre>
 *
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
public abstract non-sealed class UnaryAndExpression<S> implements CompoundUnaryExpression<S> {

    @Override
    public final CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return AndExpression.named(name(), children()).evaluate(configuration);
    }
}
