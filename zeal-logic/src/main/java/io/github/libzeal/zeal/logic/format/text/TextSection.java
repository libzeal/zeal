package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import java.util.List;

/**
 * A group of information representing a section that is displayed as part of a
 * textual {@link EvaluationFormatter}.
 *
 * @author Justin Albano
 */
sealed interface TextSection permits Summary, RootCauses, Tree {

    /**
     * Obtains the textual lines for the section. Each element represents a
     * single line and should not contain trailing new lines as each line will
     * be displayed on a new line. New lines should be added only if extra
     * padding is desired.
     *
     * @return The textual lines corresponding to the section.
     */
    List<String> lines();
}
