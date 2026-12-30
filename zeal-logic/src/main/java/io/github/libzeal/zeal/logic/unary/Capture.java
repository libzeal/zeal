package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import org.jspecify.annotations.Nullable;

/**
 * Describes how much of the expected and actual values is captured when an
 * expression is evaluated. Values are always captured during the evaluation, so
 * that later changes to them do not change the evaluation, but the values of an
 * expression that evaluates to true are rarely shown, so only a summary of them
 * is captured.
 *
 * @author Justin Albano
 */
enum Capture {

    /**
     * Captures the values in full (see {@link Description#of(Object)}).
     */
    FULL {
        @Override
        Description describe(final @Nullable Object value) {
            return Description.of(value);
        }
    },

    /**
     * Captures only the first few elements of the values (see
     * {@link Description#summaryOf(Object)}).
     */
    SUMMARY {
        @Override
        Description describe(final @Nullable Object value) {
            return Description.summaryOf(value);
        }
    };

    /**
     * Obtains how much to capture for an expression with the supplied result.
     *
     * @param result
     *         The result of the expression, after any negation is applied.
     *
     * @return A summary if the result is true; a full capture otherwise.
     */
    static Capture forResult(final boolean result) {
        return result ? SUMMARY : FULL;
    }

    /**
     * Describes the supplied value.
     *
     * @param value
     *         The value to describe.
     *
     * @return The description of the value.
     */
    abstract Description describe(@Nullable Object value);
}
