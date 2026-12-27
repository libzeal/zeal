package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;

/**
 * A service responsible for formatting an {@link Evaluation}.
 *
 * @author Justin Albano
 */
public interface EvaluationFormatter {

    // TODO - Updated documentation: Added the output settings
    /**
     * Formats the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation to format.
     * @param output
     *         The settings for everything that is written, such as whether to
     *         use color. The formatter is expected to follow them.
     *
     * @return The formatted evaluation.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    String format(Evaluation evaluation, OutputConfiguration output);
}
