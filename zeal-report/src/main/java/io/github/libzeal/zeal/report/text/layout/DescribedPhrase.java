package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Literal;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Value;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.notation.Notation;
import io.github.libzeal.zeal.report.text.block.*;
import io.github.libzeal.zeal.report.text.theme.Role;

import static java.util.Objects.requireNonNull;

/**
 * A block that shows a phrase. The whole phrase is shown if it fits in the
 * maximum number of lines. Otherwise, each of its values is shortened and
 * followed by a count of what was left out, so that the literal text around the
 * values is kept. For example:
 * <pre>{@code
 * final Phrase phrase = Phrase.of("Found ")
 *         .value(List.of("Frodo", "Sam", "Merry", "Pippin"))
 *         .literal(" in the Shire");
 * DescribedValue.of(phrase).maximumLines(1).render(Space.of(45));
 * }</pre>
 * This creates:
 * <pre>{@code
 * Found [Frodo, ...] (+3 more) in the Shire
 * }</pre>
 * If the literal text does not fit even without the values, the phrase is cut
 * at its end, in the same way as any other text. Finding the longest values
 * that fit is left to {@link Blocks#longestFit}.
 */
final class DescribedPhrase implements Block {

    private static final Run ELLIPSIS = Run.item(Notation.ELLIPSIS);
    private static final Run SPACE = Run.separator(" ");

    private final Phrase phrase;
    private final String open;
    private final String close;
    private final int maximumLines;
    private final Role[] roles;

    /**
     * Creates a block that shows the supplied phrase between the supplied
     * markers, which enclose a negated phrase (such as {@code not[} and
     * {@code ]}).
     *
     * @param phrase
     *         The phrase.
     * @param open
     *         What is shown before the phrase, or an empty string if nothing
     *         is.
     * @param close
     *         What is shown after the phrase, or an empty string if nothing
     *         is.
     * @param maximumLines
     *         The maximum number of lines.
     * @param roles
     *         The roles of the whole phrase.
     *
     * @throws NullPointerException
     *         The supplied phrase or either marker is {@code null}.
     */
    DescribedPhrase(
            final Phrase phrase,
            final String open,
            final String close,
            final int maximumLines,
            final Role[] roles
    ) {
        this.phrase = requireNonNull(phrase);
        this.open = requireNonNull(open);
        this.close = requireNonNull(close);
        this.maximumLines = maximumLines;
        this.roles = roles;
    }

    @Override
    public Lines render(final Space space) {

        // The literal text is only kept whole if it fits without the values
        final Paragraph cutAtEnd = Paragraph.of(open + DescriptionText.of(phrase) + close)
                .maximumLines(maximumLines)
                .as(roles);

        return Blocks.longestFit(maximumLines, this::paragraph, cutAtEnd).render(space);
    }

    /**
     * Makes the paragraph of the phrase, with each value shortened to the
     * supplied length.
     *
     * @param valueLength
     *         The maximum length of each value, in characters.
     *
     * @return The paragraph.
     */
    private Paragraph paragraph(final int valueLength) {

        final Paragraph.Builder paragraph = Paragraph.builder();

        if (!open.isEmpty()) {
            paragraph.add(Run.opening(open));
        }

        for (final Phrase.Part part : phrase.parts()) {
            switch (part) {
                case Literal(final String text) ->
                        paragraph.add(Run.text(text));
                case Value(final Description value) ->
                        addValue(paragraph, ValueOutline.of(value, valueLength));
            }
        }

        if (!close.isEmpty()) {
            paragraph.add(Run.closing(close));
        }

        return paragraph.build().as(roles);
    }

    /**
     * Adds a value of the phrase to the supplied paragraph, followed by a count
     * of what was left out of it, such as {@code [Frodo, ...] (+3 more)}.
     *
     * @param paragraph
     *         The paragraph to add to.
     * @param value
     *         The outline of the value.
     */
    private static void addValue(final Paragraph.Builder paragraph, final ValueOutline value) {

        if (!value.open().isEmpty()) {
            paragraph.add(Run.opening(value.open()));
        }

        value.content().accept(paragraph);

        if (value.omitted() > 0) {
            paragraph.add(ELLIPSIS);
        }
        if (!value.close().isEmpty()) {
            paragraph.add(Run.closing(value.close()));
        }
        if (value.omitted() > 0) {
            paragraph.add(SPACE).add(caption(value));
        }
    }

    /**
     * Obtains the count of what was left out of the supplied value, such as
     * {@code (+3 more)} for a sequence or {@code (+3)} for text.
     *
     * @param value
     *         The outline of the value.
     *
     * @return The count.
     */
    private static Run caption(final ValueOutline value) {
        return value.unit() == null ?
                Run.caption(value.omitted()) :
                Run.caption(value.omitted(), value.unit());
    }
}
