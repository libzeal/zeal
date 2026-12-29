package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.formatter.text.block.Run;
import io.github.libzeal.zeal.report.notation.Notation;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A view of a sequence or map, which is shortened by leaving out whole items.
 * For example, a sequence of {@code Frodo}, {@code Sam}, and {@code Merry} with
 * a length of 10 only keeps {@code Frodo} and {@code Sam}.
 *
 * @param <T>
 *         The type of the items.
 *
 * @author Justin Albano
 */
final class ItemsView<T> extends CountedView {

    private static final Run SEPARATOR = Run.separator(Notation.separator());

    private final List<T> items;
    private final ItemText<T> text;
    private final int omitted;

    private ItemsView(
            final List<T> items,
            final ItemText<T> text,
            final int omitted,
            final Enclosure enclosure
    ) {
        super(enclosure, Notation.more());
        this.items = requireNonNull(items);
        this.text = requireNonNull(text);
        this.omitted = omitted;
    }

    /**
     * Creates a view of the supplied sequence.
     *
     * @param sequence
     *         The sequence.
     * @param enclosure
     *         What is shown around the sequence (beyond its standard
     *         brackets).
     *
     * @return The view.
     */
    static ItemsView<Description> of(final Description.Sequence sequence, final Enclosure enclosure) {
        return new ItemsView<>(
                sequence.elements(),
                ItemsView::elementText,
                sequence.omitted(),
                enclosure.around(Enclosure.sequence())
        );
    }

    /**
     * Creates a view of the supplied map.
     *
     * @param map
     *         The map.
     * @param enclosure
     *         What is shown around the map (beyond its standard braces).
     *
     * @return The view.
     */
    static ItemsView<Description.Map.Entry> of(final Description.Map map, final Enclosure enclosure) {
        return new ItemsView<>(
                map.entries(),
                ItemsView::entryText,
                map.omitted(),
                enclosure.around(Enclosure.map())
        );
    }

    @Override
    Shown shown(final int length) {

        // If not even the first item fits, only its start is shown, so that
        // some of the value is shown
        final int fitting = fitting(length);
        final boolean isFirstCut = fitting == 0 && length > 0 && !items.isEmpty();
        final List<T> shown = items.subList(0, isFirstCut ? 1 : fitting);
        final int itemLength = isFirstCut ? length : Integer.MAX_VALUE;
        final int hidden = omitted + items.size() - shown.size();

        // The text of an item is obtained only if the paragraph reaches it,
        // since most items of a long sequence or map are not shown
        return new Shown(
                paragraph -> {

                    paragraph.addAll(shown, item -> Run.item(text.of(item, itemLength)), SEPARATOR);

                    if (hidden > 0 && !shown.isEmpty()) {
                        paragraph.add(SEPARATOR);
                    }
                },
                hidden
        );
    }

    /**
     * Counts how many of the first items fit, including the separators between
     * them.
     *
     * @param length
     *         The maximum length of the items, in characters.     *
     *
     * @return The number of items that fit.
     */
    private int fitting(final int length) {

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

            remaining -= Notation.separator().length();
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

        return cut(key, length) + Notation.keyValue() + cut(DescriptionText.of(entry.value()), valueLength);
    }

    private static String cut(final String text, final int length) {

        final String kept = kept(text, length);

        return kept.length() == text.length() ? text : kept + Notation.ellipsis();
    }

    /**
     * Obtains the text of an item, cut to a maximum length.
     *
     * @param <T>
     *         The type of the item.
     */
    @FunctionalInterface
    private interface ItemText<T> {

        String of(T item, int length);
    }
}
