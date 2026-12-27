package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Literal;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Value;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Paragraph;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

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
 * new DescribedPhrase(phrase, "", "", 1).render(45);
 * }</pre>
 * This creates:
 * <pre>{@code
 * Found [Frodo, ...] (+3 more) in the Shire
 * }</pre>
 * If the literal text does not fit even without the values, the phrase is cut
 * at its end, in the same way as any other text.
 */
final class DescribedPhrase implements Block {

    private static final Run ELLIPSIS = Run.item(Truncation.ELLIPSIS);
    private static final Run SPACE = Run.separator(" ");

    private final Phrase phrase;
    private final String open;
    private final String close;
    private final int maximumLines;
    private final Role[] roles;
    private final Symbols symbols;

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
     *
     * @throws NullPointerException
     *         The supplied phrase or either marker is {@code null}.
     */
    DescribedPhrase(final Phrase phrase, final String open, final String close, final int maximumLines) {
        this(phrase, open, close, maximumLines, new Role[0], Symbols.none());
    }

    // TODO Review generated documentation
    /**
     * Creates a block that shows the supplied phrase between the supplied
     * markers, along with the roles and symbols of its text.
     *
     * @param phrase
     *         The phrase.
     * @param open
     *         What is shown before the phrase, or an empty string if nothing
     *         is.
     * @param close
     *         What is shown after the phrase, or an empty string if nothing is.
     * @param maximumLines
     *         The maximum number of lines.
     * @param roles
     *         The roles of the whole phrase.
     * @param symbols
     *         The symbols of the roles. They are added once the width is known,
     *         since the values are shortened to leave room for them.
     *
     * @throws NullPointerException
     *         The supplied phrase or either marker is {@code null}.
     */
    DescribedPhrase(
            final Phrase phrase,
            final String open,
            final String close,
            final int maximumLines,
            final Role[] roles,
            final Symbols symbols
    ) {
        this.phrase = requireNonNull(phrase);
        this.open = requireNonNull(open);
        this.close = requireNonNull(close);
        this.maximumLines = maximumLines;
        this.roles = roles;
        this.symbols = symbols;
    }

    // The values are shortened to fit, so the symbols are kept until the
    // width is known, and then counted as part of the text
    @Override
    public Block mark(final Symbols symbols) {
        return new DescribedPhrase(phrase, open, close, maximumLines, roles, symbols);
    }

    @Override
    public Lines render(final int width) {

        final Lines whole = fitted(Integer.MAX_VALUE, width);

        if (whole != null) {
            return whole;
        }

        // The literal text is only kept whole if it fits without the values
        final Lines withoutValues = fitted(0, width);

        return withoutValues == null ?
                Paragraph.of(open + phrase.text() + close).maximumLines(maximumLines).as(roles).mark(symbols).render(width) :
                shortened(withoutValues, width);
    }

    /**
     * Renders the phrase with its values shortened by as little as possible.
     * Every value has the same maximum length, which is the longest that fits.
     *
     * @param withoutValues
     *         The lines of the phrase with nothing shown of its values, which
     *         are used if no longer length fits.
     * @param width
     *         The maximum width of each line, in columns.
     *
     * @return The lines of the shortened phrase.
     */
    private Lines shortened(final Lines withoutValues, final int width) {

        // Finds the longest that each value can be. Values that are shorter
        // leave the rest of their space to the longer ones.
        final long space = (long) Block.width(width) * maximumLines;
        Lines longest = withoutValues;
        int fits = 0;
        int exceeds = Math.clamp(space + 1, 1, Integer.MAX_VALUE);

        while (exceeds - fits > 1) {

            final int length = fits + (exceeds - fits) / 2;
            final Lines lines = fitted(length, width);

            if (lines == null) {
                exceeds = length;
            }
            else {
                fits = length;
                longest = lines;
            }
        }

        return longest;
    }

    /**
     * Renders the phrase with each value shortened to the supplied length, if
     * the result fits in the maximum number of lines.
     *
     * @param valueLength
     *         The maximum length of each value, in characters.
     * @param width
     *         The maximum width of each line, in columns.
     *
     * @return The lines of the phrase, or {@code null} if they do not fit.
     */
    private @Nullable Lines fitted(final int valueLength, final int width) {

        // One more line than the maximum is enough to know that the phrase does
        // not fit
        final int enoughLines = maximumLines == Integer.MAX_VALUE
                ? maximumLines
                : maximumLines + 1;

        final Lines lines = paragraph(valueLength)
                .maximumLines(enoughLines)
                .as(roles)
                .mark(symbols)
                .render(width);

        return lines.height() > maximumLines ? null : lines;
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
                        addValue(paragraph, ValueOutline.of(shortened(value, valueLength)));
            }
        }

        if (!close.isEmpty()) {
            paragraph.add(Run.closing(close));
        }

        return paragraph.build();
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
            paragraph.add(SPACE).add(Run.whole(caption(value)));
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
    private static String caption(final ValueOutline value) {
        return value.unit() == null ?
                Truncation.caption(value.omitted()) :
                Truncation.caption(value.omitted(), value.unit());
    }

    /**
     * Shortens the supplied value to the supplied length. Sequences and maps
     * are shortened by leaving out whole items, any other value is shortened by
     * cutting its text, and {@code null} is never shortened. What is left out
     * is added to what was already left out when the value was described.
     *
     * @param value
     *         The description of the value.
     * @param length
     *         The maximum length of the value, in characters, not counting any
     *         brackets or ellipses.
     *
     * @return The description of the shortened value.
     */
    private static Description shortened(final Description value, final int length) {

        if (length == Integer.MAX_VALUE) {
            return value;
        }

        return switch (value) {
            case final Description.Null ignored -> value;
            case final Description.Secret ignored -> value;
            case final Description.Text text ->
                    cut(text.captured(), text.omitted(), length);
            case final Description.Diff diff ->
                    cut(DiffContext.text(diff), 0, length);
            case final Phrase nested -> cut(nested.text(), 0, length);
            case final Description.Negated negated ->
                    new Description.Negated(shortened(negated.negated(), length));
            case final Description.Sequence sequence -> {

                final List<Description> elements = sequence.elements();
                final List<Description> kept =
                        fitting(elements, Description::text, first -> cut(first.text(), 0, length), length);

                yield new Description.Sequence(kept, sequence.omitted() + elements.size() - kept.size());
            }
            case final Description.Map map -> {

                final List<Description.Map.Entry> entries = map.entries();
                final List<Description.Map.Entry> kept =
                        fitting(entries, Description.Map.Entry::text, first -> cut(first, length), length);

                yield new Description.Map(kept, map.omitted() + entries.size() - kept.size());
            }
        };
    }

    /**
     * Cuts the text of the supplied entry of a map to the supplied length. The
     * value of the entry uses the length that is left by its key.
     *
     * @param entry
     *         The entry.
     * @param length
     *         The maximum length of the entry, in characters.
     *
     * @return The cut entry.
     */
    private static Description.Map.Entry cut(final Description.Map.Entry entry, final int length) {

        final Description.Text key = cut(entry.key().text(), 0, length);
        final Description.Text value = cut(entry.value().text(), 0, length - key.captured().length());

        return new Description.Map.Entry(key, value);
    }

    /**
     * Cuts the supplied text to the supplied length.
     *
     * @param text
     *         The text.
     * @param omitted
     *         The number of characters already left out of the text.
     * @param length
     *         The maximum length of the text, in characters.
     *
     * @return The description of the cut text, which includes the number of
     * characters that were cut.
     */
    private static Description.Text cut(final String text, final int omitted, final int length) {

        final String kept = text.length() <= length ? text : Truncation.cut(text, length);

        return new Description.Text(kept, omitted + text.length() - kept.length());
    }

    /**
     * Obtains the first items that fit in the supplied length, including the
     * separators between them. If not even the first item fits, its start is
     * obtained instead, so that some of the value is shown.
     *
     * @param items
     *         The items.
     * @param text
     *         The function that obtains the text of an item.
     * @param cut
     *         The function that cuts the first item to the supplied length.
     * @param length
     *         The maximum length of the items, in characters.
     * @param <T>
     *         The type of the items.
     *
     * @return The items that fit, which is empty if the supplied length is 0.
     */
    private static <T> List<T> fitting(
            final List<T> items,
            final Function<? super T, String> text,
            final UnaryOperator<T> cut,
            final int length
    ) {

        if (items.isEmpty() || length == 0) {
            return List.of();
        }

        int remaining = length;
        int fitting = 0;

        while (fitting < items.size()) {

            remaining -= text.apply(items.get(fitting)).length();

            if (remaining < 0) {
                break;
            }

            remaining -= ValueOutline.SEPARATOR.text().length();
            fitting++;
        }

        return fitting == 0 ? List.of(cut.apply(items.getFirst())) : items.subList(0, fitting);
    }
}
