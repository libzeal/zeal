package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;

import java.util.AbstractList;
import java.util.List;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * A block that shows a described value, such as the expected or actual value of
 * a root cause. Text is wrapped between words, while sequences and maps are
 * wrapped between their items, and a negated value is shown as
 * {@code not[value]}. Anything that does not fit, or that was left out when the
 * value was described, is counted in a caption. For example:
 * <pre>{@code
 * DescribedValue.of(Description.of(List.of("Frodo", "Sam", "Merry", "Pippin")))
 *         .maximumLines(1)
 *         .render(20);
 * }</pre>
 * This creates:
 * <pre>{@code
 * [Frodo, Sam, ...]
 * (+2 more)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class DescribedValue implements Block {

    private static final String NOT_OPEN = "not[";
    private static final String NOT_CLOSE = "]";

    private final Description description;
    private int maximumLines = Integer.MAX_VALUE;

    private DescribedValue(final Description description) {
        this.description = requireNonNull(description);
    }

    /**
     * Creates a block that shows the supplied description. The number of lines
     * is not limited unless {@link #maximumLines(int)} is set.
     *
     * @param description
     *         The description of the value.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public static DescribedValue of(final Description description) {
        return new DescribedValue(description);
    }

    /**
     * Limits the number of lines that the value can use.
     *
     * @param maximumLines
     *         The maximum number of lines, not counting the caption that is
     *         added if some of the value was left out.
     *
     * @return This block.
     *
     * @throws IllegalArgumentException
     *         The supplied maximum is less than 1.
     */
    public DescribedValue maximumLines(final int maximumLines) {

        if (maximumLines < 1) {
            throw new IllegalArgumentException(
                    "A value requires at least one line, but the maximum was "
                            + maximumLines);
        }

        this.maximumLines = maximumLines;

        return this;
    }

    @Override
    public Lines render(final int width) {
        return render(description, "", "", Block.width(width));
    }

    /**
     * Renders the supplied description between the supplied markers, which
     * enclose a negated description (such as {@code not[} and {@code ]}).
     *
     * @param description
     *         The description to render.
     * @param open
     *         What is shown before the description.
     * @param close
     *         What is shown after the description.
     * @param width
     *         The width available.
     *
     * @return The lines of the description.
     */
    private Lines render(final Description description, final String open, final String close, final int width) {
        return switch (description) {
            case final Description.Null ignored ->
                    text(description.text(), 0, open, close, width);
            case final Description.Text text ->
                    text(text.captured(), text.omitted(), open, close, width);
            case final Description.Sequence sequence -> items(
                    texts(sequence.elements(), Description::text),
                    open + "[",
                    "]" + close,
                    sequence.omitted(),
                    width
            );
            case final Description.Map map -> items(
                    texts(map.entries(), Description.Map.Entry::text),
                    open + "{",
                    "}" + close,
                    map.omitted(),
                    width
            );
            case final Description.Diff diff ->
                    text(diff.text(), 0, open, close, width);
            case final Description.Negated negated ->
                    render(negated.negated(), open + NOT_OPEN, NOT_CLOSE + close, width);
        };
    }

    /**
     * Renders the supplied text between the supplied markers, counting only the
     * hidden characters of the text, not those of the markers.
     *
     * @param captured
     *         The text.
     * @param omitted
     *         The number of characters left out of the text when it was
     *         captured.
     * @param open
     *         What is shown before the text.
     * @param close
     *         What is shown after the text.
     * @param width
     *         The width available.
     *
     * @return The lines of the text.
     */
    private Lines text(
            final String captured,
            final int omitted,
            final String open,
            final String close,
            final int width
    ) {

        // Text left out when it was captured ends with an ellipsis inside the
        // markers, such as not[abc...]. Characters are hidden from the end of
        // the enclosed text, so only those of the text itself are counted.

        if (open.isEmpty() && close.isEmpty()) {
            return TextLayout.wrap(captured, width, maximumLines, omitted).linesWithCaption();
        }

        final String ending = omitted > 0 ? TextLayout.ELLIPSIS + close : close;
        final String enclosed = open + captured + ending;
        final TextLayout.Wrapped wrapped = TextLayout.wrap(enclosed, width, maximumLines);
        final int shownEnd = enclosed.length() - wrapped.hiddenCharacters();
        final int shownOfCaptured = Math.clamp(shownEnd - open.length(), 0, captured.length());
        final int hidden = Counts.sum(captured.length() - shownOfCaptured, omitted);

        return new TextLayout.Wrapped(wrapped.lines(), hidden).linesWithCaption();
    }


    private static <T> List<String> texts(final List<T> items, final Function<? super T, String> text) {
        // The text of each item is obtained only when the lines need it, since
        // most items of a long sequence or map are not shown

        return new AbstractList<>() {

            @Override
            public String get(final int index) {
                return text.apply(items.get(index));
            }

            @Override
            public int size() {
                return items.size();
            }
        };
    }

    private Lines items(
            final List<String> items,
            final String open,
            final String close,
            final int omitted,
            final int width
    ) {
        return TextLayout.wrapItems(items, open, close, omitted, width, maximumLines).linesWithCaption();
    }
}
