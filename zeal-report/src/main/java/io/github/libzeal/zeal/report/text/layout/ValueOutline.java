package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Cuts;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.notation.Notation;
import io.github.libzeal.zeal.report.text.block.Paragraph;
import io.github.libzeal.zeal.report.text.block.Run;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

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

    static final Run SEPARATOR = Run.separator(Notation.SEPARATOR);

    /**
     * Creates the outline of the supplied description.
     *
     * @param description
     *         The description.
     *
     * @return The outline.
     */
    static ValueOutline of(final Description description) {
        return of(description, Integer.MAX_VALUE);
    }

    /**
     * Creates the outline of the supplied description, shortened to the
     * supplied length. Sequences and maps are shortened by leaving out whole
     * items, and other values by cutting their text. {@code null} values and
     * secrets are never shortened. For example, a sequence of {@code Frodo},
     * {@code Sam}, and {@code Merry} with a length of 10 only keeps
     * {@code Frodo} and {@code Sam}.
     *
     * @param description
     *         The description.
     * @param length
     *         The maximum length, in characters, not counting brackets or
     *         ellipses, or {@link Integer#MAX_VALUE} to not shorten it.
     *
     * @return The outline, which includes what was left out in its count.
     */
    static ValueOutline of(final Description description, final int length) {
        return switch (description) {
            case final Description.Null ignored ->
                    text(DescriptionText.of(description), 0);
            case final Description.Secret ignored ->
                    text(DescriptionText.of(description), 0);
            case final Description.Text text ->
                    text(text.captured(), length, text.omitted());
            case final Description.Diff diff ->
                    text(DiffText.of(diff), length, 0);
            case final Description.Phrase phrase ->
                    text(DescriptionText.of(phrase), length, 0);
            case final Description.Sequence sequence -> items(
                    Notation.SEQUENCE.open(),
                    sequence.elements(),
                    ValueOutline::elementText,
                    Notation.SEQUENCE.close(),
                    length,
                    sequence.omitted()
            );
            case final Description.Map map -> items(
                    Notation.MAP.open(),
                    map.entries(),
                    ValueOutline::entryText,
                    Notation.MAP.close(),
                    length,
                    map.omitted()
            );
            case final Description.Negated negated ->
                    of(negated.negated(), length)
                            .enclosedBy(Notation.NEGATED.open(), Notation.NEGATED.close());
        };
    }

    private static ValueOutline text(final String text, final int length, final int omitted) {

        final String kept = kept(text, length);

        return text(kept, omitted + text.length() - kept.length());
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
     *         The function that obtains the text of an item, cut to a maximum
     *         length.
     * @param close
     *         What is shown after the items.
     * @param length
     *         The maximum length of the items, in characters, including the
     *         separators between them. If not even the first item fits, only
     *         its start is shown, so that some of the value is shown.
     * @param omitted
     *         The number of items already left out.
     * @param <T>
     *         The type of the items.
     *
     * @return The outline.
     */
    private static <T> ValueOutline items(
            final String open,
            final List<T> items,
            final ItemText<T> text,
            final String close,
            final int length,
            final int omitted
    ) {

        final int fitting = fitting(items, text, length);
        final boolean isFirstCut = fitting == 0 && length > 0 && !items.isEmpty();
        final List<T> shown = items.subList(0, isFirstCut ? 1 : fitting);
        final int itemLength = isFirstCut ? length : Integer.MAX_VALUE;
        final int hidden = omitted + items.size() - shown.size();

        final Consumer<Paragraph.Builder> content = paragraph -> {

            paragraph.addAll(shown, item -> Run.item(text.of(item, itemLength)), SEPARATOR);

            if (hidden > 0 && !shown.isEmpty()) {
                paragraph.add(SEPARATOR);
            }
        };

        return new ValueOutline(open, content, close, hidden, Notation.MORE);
    }

    /**
     * Counts how many of the first items fit, including the separators between
     * them.
     *
     * @param items
     *         The items.
     * @param text
     *         The function that obtains the text of an item.
     * @param length
     *         The maximum length of the items, in characters.
     * @param <T>
     *         The type of the items.
     *
     * @return The number of items that fit.
     */
    private static <T> int fitting(final List<T> items, final ItemText<T> text, final int length) {

        // The text of the items is not needed if all of them are shown
        if (length == Integer.MAX_VALUE) {
            return items.size();
        }

        int remaining = length;
        int fitting = 0;

        while (fitting < items.size() && length > 0) {

            remaining -= text.of(items.get(fitting), Integer.MAX_VALUE).length();

            if (remaining < 0) {
                break;
            }

            remaining -= Notation.SEPARATOR.length();
            fitting++;
        }

        return fitting;
    }

    private static String elementText(final Description element, final int length) {
        return cut(DescriptionText.of(element), length);
    }

    private static String entryText(final Description.Map.Entry entry, final int length) {

        // The value uses the length that is left by the key
        final String key = DescriptionText.of(entry.key());
        final int valueLength = length - kept(key, length).length();

        return cut(key, length) + Notation.KEY_VALUE + cut(DescriptionText.of(entry.value()), valueLength);
    }

    private static String cut(final String text, final int length) {

        final String kept = kept(text, length);

        return kept.length() == text.length() ? text : kept + Notation.ELLIPSIS;
    }

    private static String kept(final String text, final int length) {
        return text.length() <= length ? text : Cuts.cut(text, length);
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

    @FunctionalInterface
    private interface ItemText<T> {

        String of(T item, int length);
    }
}
