package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.TerminalExpression;

/**
 * An expression that has a single subject is not composed of any
 * sub-expressions. This type is sealed, so a custom one is created using a
 * {@link ConditionBuilder}.
 *
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
public sealed interface TerminalUnaryExpression<S>
        extends UnaryExpression<S>, TerminalExpression
        permits FixedUnaryExpression, MaskedTerminalExpression,
        ObservableUnaryExpression, UnaryTerminalAdapter {
}
