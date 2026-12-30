package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Literal;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Value;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Blocks;
import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.block.Run;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;

import static java.util.Objects.requireNonNull;

/**
 * A view of a phrase. The whole phrase is shown if it fits in the maximum
 * number of lines. Otherwise, each of its values is shortened and followed by a
 * count of what was left out, so that the literal text around the values is
 * kept. For example:
 * <pre>{@code
 * final Phrase phrase = Phrase.of("Found ")
 *         .value(List.of("Frodo", "Sam", "Merry", "Pippin"))
 *         .literal(" in the Shire");
 *
 * DescribedValue.of(phrase)
 *         .maximumLines(1)
 *         .render(Space.of(45));
 * }</pre>
 * This creates:
 * <pre>{@code
 * Found [Frodo, ...] (+3 more) in the Shire
 * }</pre>
 * If the literal text does not fit even without the values, the phrase is cut
 * at its end, in the same way as any other text. Finding the longest values
 * that fit is left to {@link Blocks#longestFit}.
 *
 * @param phrase
 *         The phrase.
 * @param enclosure
 *         What is shown around the phrase.
 */
record PhraseView(Phrase phrase, Enclosure enclosure) implements ValueView {

    PhraseView {
        requireNonNull(phrase);
        requireNonNull(enclosure);
    }

    @Override
    public void addTo(final Paragraph.Builder paragraph, final int length) {

        // A phrase within another phrase is shortened as a whole
        TextView.of(DescriptionText.of(phrase), 0, enclosure).addTo(paragraph, length);
    }

    @Override
    public Block block(final int maximumLines, final Role... roles) {

        // The literal text is only kept whole if it fits without the values
        final Paragraph cutAtEnd = Paragraph.of(enclosure.around(DescriptionText.of(phrase)))
                .maximumLines(maximumLines)
                .as(roles);

        return Blocks.longestFit(maximumLines, valueLength -> paragraph(valueLength, roles), cutAtEnd);
    }

    /**
     * Makes the paragraph of the phrase, with each value shortened to the
     * supplied length.
     *
     * @param valueLength
     *         The maximum length of each value, in characters.
     * @param roles
     *         The roles of the whole phrase.
     *
     * @return The paragraph.
     */
    private Paragraph paragraph(final int valueLength, final Role... roles) {

        final Paragraph.Builder paragraph = Paragraph.builder();

        if (!enclosure.open().isEmpty()) {
            paragraph.add(Run.opening(enclosure.open()));
        }

        for (final Phrase.Fragment fragment : phrase.fragments()) {
            switch (fragment) {
                case Literal(final String text) ->
                        paragraph.add(Run.text(text));
                case Value(final Description value) ->
                        ValueView.of(value).addTo(paragraph, valueLength);
            }
        }

        if (!enclosure.close().isEmpty()) {
            paragraph.add(Run.closing(enclosure.close()));
        }

        return paragraph.build().as(roles);
    }
}
