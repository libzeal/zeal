package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.text.block.Paragraph;
import io.github.libzeal.zeal.report.text.block.Run;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The pieces that make up a described value when it is shown, which allows a
 * value to be shown in different ways, such as on its own or within a phrase.
 * For example, a sequence that contains {@code Frodo} and {@code Sam}, with 2
 * elements left out, has the following pieces:
 * <ul>
 *     <li>Open: {@code [}</li>
 *     <li>Content: {@code Frodo, Sam, }</li>
 *     <li>Close: {@code ]}</li>
 *     <li>Omitted: {@code 2}</li>
 *     <li>Unit: {@code more}</li>
 * </ul>
 * The ellipsis and the count of what was left out are not part of the content,
 * since where they are shown depends on how the value is shown.
 *
 * @param open
 *         What is shown before the content, or an empty string if nothing is.
 * @param content
 *         The function that adds the content to a paragraph. If items were left
 *         out, the content ends with a separator, so that an ellipsis can
 *         follow it.
 * @param close
 *         What is shown after the content, or an empty string if nothing is.
 * @param omitted
 *         The number of characters or items left out of the content.
 * @param unit
 *         The unit of what was left out, or {@code null} if characters were
 *         left out.
 *
 * @author Justin Albano
 */
record ValueOutline(
        String open,
        Consumer<Paragraph.Builder> content,
        String close,
        int omitted,
        @Nullable String unit
) {

    static final Run SEPARATOR = Run.separator(DescriptionText.SEPARATOR);


    /**
     * Creates the outline of the supplied description.
     *
     * @param description
     *         The description.
     *
     * @return The outline.
     */
    static ValueOutline of(final Description description) {
        return switch (description) {
            case final Description.Null ignored -> text(DescriptionText.of(description), 0);
            case final Description.Secret ignored -> text(DescriptionText.of(description), 0);
            case final Description.Text text ->
                    text(text.captured(), text.omitted());
            case final Description.Diff diff -> text(DiffContext.text(diff), 0);
            case final Description.Phrase phrase -> text(DescriptionText.of(phrase), 0);
            case final Description.Sequence sequence ->
                    items(
                            DescriptionText.SEQUENCE_OPEN,
                            sequence.elements(),
                            DescriptionText::of,
                            DescriptionText.SEQUENCE_CLOSE,
                            sequence.omitted()
                    );
            case final Description.Map map ->
                    items(
                            DescriptionText.MAP_OPEN,
                            map.entries(),
                            DescriptionText::of,
                            DescriptionText.MAP_CLOSE,
                            map.omitted()
                    );
            case final Description.Negated negated ->
                    of(negated.negated()).enclosedBy(DescriptionText.NEGATED_OPEN, DescriptionText.NEGATED_CLOSE);
        };
    }

    /**
     * Creates the outline of the supplied text.
     *
     * @param text
     *         The text.
     * @param omitted
     *         The number of characters left out of the text.
     *
     * @return The outline.
     */
    private static ValueOutline text(final String text, final int omitted) {
        return new ValueOutline("", paragraph -> paragraph.add(Run.text(text)), "", omitted, null);
    }

    /**
     * Creates the outline of the supplied items. The text of an item is
     * obtained only if the paragraph reaches it, since most items of a long
     * sequence or map are not shown.
     *
     * @param open
     *         What is shown before the items.
     * @param items
     *         The items.
     * @param text
     *         The function that obtains the text of an item.
     * @param close
     *         What is shown after the items.
     * @param omitted
     *         The number of items left out.
     * @param <T>
     *         The type of the items.
     *
     * @return The outline.
     */
    private static <T> ValueOutline items(
            final String open,
            final List<T> items,
            final Function<? super T, String> text,
            final String close,
            final int omitted
    ) {

        final Consumer<Paragraph.Builder> content = paragraph -> {

            paragraph.addAll(items, item -> Run.item(text.apply(item)), SEPARATOR);

            if (omitted > 0 && !items.isEmpty()) {
                paragraph.add(SEPARATOR);
            }
        };

        return new ValueOutline(open, content, close, omitted, DescriptionText.MORE);
    }

    /**
     * Encloses this outline in the supplied markers, such as {@code not[} and
     * {@code ]} for a negated value.
     *
     * @param before
     *         What is shown before the value.
     * @param after
     *         What is shown after the value.
     *
     * @return The enclosed outline.
     */
    ValueOutline enclosedBy(final String before, final String after) {
        return new ValueOutline(before + open, content, close + after, omitted, unit);
    }
}
