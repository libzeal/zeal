package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.report.formatter.text.block.Run;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;

import static java.util.Objects.requireNonNull;

/**
 * A view of a value that is shown as text, which is shortened by leaving out
 * characters.
 *
 * @author Justin Albano
 */
final class TextView extends CountedView {

    private final String text;
    private final int omitted;
    private final boolean isFixed;

    private TextView(final String text, final int omitted, final boolean isFixed, final Enclosure enclosure) {
        super(enclosure, null);
        this.text = requireNonNull(text);
        this.omitted = omitted;
        this.isFixed = isFixed;
    }

    /**
     * Creates a view of text that can be shortened.
     *
     * @param text
     *         The text.
     * @param omitted
     *         The number of characters that were left out when the text was
     *         captured.
     * @param enclosure
     *         What is shown around the text.
     *
     * @return The view.
     */
    static TextView of(final String text, final int omitted, final Enclosure enclosure) {
        return new TextView(text, omitted, false, enclosure);
    }

    /**
     * Creates a view of text that is always shown whole within a phrase, such
     * as {@code (null)}.
     *
     * @param text
     *         The text.
     * @param enclosure
     *         What is shown around the text.
     *
     * @return The view.
     */
    static TextView fixed(final String text, final Enclosure enclosure) {
        return new TextView(text, 0, true, enclosure);
    }

    @Override
    Shown shown(final int length) {

        final String kept = isFixed ? text : kept(text, length);

        return new Shown(paragraph -> paragraph.add(Run.text(kept)), omitted + text.length() - kept.length());
    }
}
