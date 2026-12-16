package io.github.libzeal.zeal.logic;

/**
 * A logical expression, such as AND and OR.
 *
 * @author Justin Albano
 */
public sealed interface CompoundLogicalExpression extends CompoundExpression
        permits AndExpression,
        OrExpression,
        NotExpression,
        NandExpression,
        NorExpression,
        XorExpression {
}
