package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;

/**
 * Defines how a value is shown in a text layout. Each kind of value has its own
 * view.
 * <p>
 * This is used through {@link DescribedValue}. To obtain the text of a value
 * instead, use {@link DescriptionText}.
 *
 * @author Justin Albano
 */
sealed interface ValueView permits CountedView, PhraseView {

    /**
     * Creates the view for the supplied description. A negated description has
     * the view of the value that is negated, enclosed in {@code not[} and
     * {@code ]}.
     *
     * @param description
     *         The description.
     *
     * @return The view.
     */
    static ValueView of(final Description description) {
        return of(description, Enclosure.none());
    }

    private static ValueView of(final Description description, final Enclosure enclosure) {
        return switch (description) {
            case final Description.Null ignored ->
                    TextView.fixed(DescriptionText.of(description), enclosure);
            case final Description.Secret ignored ->
                    TextView.fixed(DescriptionText.of(description), enclosure);
            case final Description.Text text ->
                    TextView.of(text.captured(), text.omitted(), enclosure);
            case final Description.Diff diff ->
                    TextView.of(DiffExcerpt.of(diff, DiffExcerpt.DEFAULT_CONTEXT).text(), 0, enclosure);
            case final Description.Sequence sequence ->
                    ItemsView.of(sequence, enclosure);
            case final Description.Map map -> ItemsView.of(map, enclosure);
            case final Description.Phrase phrase ->
                    new PhraseView(phrase, enclosure);
            case final Description.ConditionName name ->
                    of(name.phrase(), enclosure);
            case final Description.Negated negated ->
                    of(negated.negated(), enclosure.around(Enclosure.negated()));
        };
    }

    /**
     * Adds the value to a paragraph that also shows other text, shortened to
     * the supplied length. If anything is left out, the value is followed by
     * its own count, such as {@code [Frodo, ...] (+3 more)}. {@code null}
     * values and secrets are never shortened.
     *
     * @param paragraph
     *         The paragraph to add to.
     * @param length
     *         The maximum length, in characters, not counting brackets or
     *         ellipses, or {@link Integer#MAX_VALUE} to not shorten the value.
     */
    void addTo(Paragraph.Builder paragraph, int length);

    /**
     * Creates a block that only shows the value. If the value does not fit,
     * what was left out is counted in a caption at the end.
     *
     * @param maximumLines
     *         The maximum number of lines, not counting the caption.
     * @param roles
     *         The roles of the value.
     *
     * @return The block.
     */
    Block block(int maximumLines, Role... roles);
}
