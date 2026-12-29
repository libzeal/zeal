package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.formatter.text.block.Table;

import java.util.List;

/**
 * Formats the expected and actual descriptions of a diff together, so that the
 * reader can see where they differ.
 *
 * @author Justin Albano
 * @see Diff#between(String, String)
 */
public interface DiffFormatter {

    /**
     * Formats the supplied pair of diffs as parts, in the order in which they
     * should be displayed. Each part only denotes what it shows. The formatter
     * does not add labels or align the parts, since that depends on where the
     * diff is displayed.
     * <p>
     * The suggested approach for a formatter is to:
     * <ul>
     *     <li>
     *         Show each string separately by returning a
     *         {@link DiffPart.Expected} followed by a {@link DiffPart.Actual},
     *         or show both strings at once by returning a
     *         {@link DiffPart.Combined}.
     *     </li>
     *     <li>
     *         Include anything that explains a string, such as a caption that
     *         counts what was left out, in the same part as the string.
     *     </li>
     *     <li>
     *         Optionally, summarize the changes with a
     *         {@link DiffPart.Changes} part (see
     *         {@link Diff#changes(Diff, Diff)}).
     *     </li>
     * </ul>
     * <p>
     * The suggested approach for displaying the parts is to label the first
     * part of each type and to line up the remaining parts beneath it. For
     * example, using a {@link Table}:
     * <pre>{@code
     * final Set<String> labeled = new HashSet<>();
     *
     * for (final DiffPart part : parts) {
     *
     *     final String label = switch (part) {
     *         case DiffPart.Expected ignored -> "Expected";
     *         case DiffPart.Actual ignored -> "Actual";
     *         case DiffPart.Combined ignored -> "Difference";
     *         case DiffPart.Changes ignored -> "Changes";
     *     };
     *
     *     table.row(labeled.add(label) ?
     *             Table.Row.of(label, part.content()) :
     *             Table.Row.unlabeled(part.content()));
     * }
     * }</pre>
     * With the {@link SplitDiffFormatter}, a diff is then displayed as:
     * <pre>
     * Expected : "Not all those who w[-a-]nder are lost."
     * Actual   : "Not all those who w{+o+}nder are lost."
     * Changes  : ~1
     * </pre>
     *
     * @param expected
     *         The diff of the expected string.
     * @param actual
     *         The diffs of the actual string.
     * @param maximumWidth
     *         The maximum width of each line, excluding any label.
     * @param maximumLines
     *         The maximum number of lines for each string. Captions are not
     *         counted.
     *
     * @return The parts of the formatted diff, in display order.
     *
     * @throws NullPointerException
     *         Either of the supplied diffs is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied descriptions are not a pair (see
     *         {@link Diff#isPair(Diff, Diff)}).
     */
    List<DiffPart> format(
            Diff expected,
            Diff actual,
            int maximumWidth,
            int maximumLines
    );
}
