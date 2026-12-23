package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Paragraph;
import io.github.libzeal.zeal.logic.format.text.layout.Run;

import java.util.ArrayList;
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

    static final String NOT_OPEN = "not[";
    static final String NOT_CLOSE = "]";

    private static final Run SEPARATOR = Run.separator(", ");
    private static final String MORE = "more";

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
        return paragraph(description, "", "").maximumLines(maximumLines).render(width);
    }

    /**
     * Makes the paragraph of the supplied description between the supplied
     * markers, which enclose a negated description (such as {@code not[} and
     * {@code ]}).
     *
     * @param description
     *         The description.
     * @param open
     *         What is shown before the description.
     * @param close
     *         What is shown after the description.
     *
     * @return The paragraph.
     */
    private static Paragraph paragraph(
            final Description description,
            final String open,
            final String close
    ) {
        return switch (description) {
            case final Description.Null ignored ->
                    text(description.text(), 0, open, close);
            case final Description.Text text ->
                    text(text.captured(), text.omitted(), open, close);
            case final Description.Sequence sequence ->
                    items(sequence.elements(), Description::text, open + "[", "]" + close, sequence.omitted());
            case final Description.Map map ->
                    items(map.entries(), Description.Map.Entry::text, open + "{", "}" + close, map.omitted());
            case final Description.Diff diff ->
                    text(DiffContext.text(diff), 0, open, close);
            case final Description.Negated negated ->
                    paragraph(negated.negated(), open + NOT_OPEN, NOT_CLOSE + close);
        };
    }

    /**
     * Makes the paragraph of the supplied text between the supplied markers.
     * Text left out when it was captured ends with an ellipsis inside the
     * markers, such as {@code not[abc...]}, and only the characters of the text
     * are counted, not those of the markers.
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
     *
     * @return The paragraph.
     */
    private static Paragraph text(
            final String captured,
            final int omitted,
            final String open,
            final String close
    ) {

        final List<Run> runs = new ArrayList<>(4);

        if (!open.isEmpty()) {
            runs.add(Run.decoration(open));
        }

        runs.add(Run.text(captured));

        if (omitted > 0) {
            runs.add(Run.omitted(omitted));
        }

        if (!close.isEmpty()) {
            runs.add(Run.decoration(close));
        }

        return Paragraph.of(runs);
    }

    /**
     * Makes the paragraph of the supplied items between the supplied brackets,
     * which are shown even if the paragraph is cut short, as in
     * {@code [Frodo, ...]}. The text of an item is obtained only if the
     * paragraph reaches it, since most items of a long sequence or map are not
     * shown.
     *
     * @param items
     *         The items.
     * @param text
     *         The function that obtains the text of an item.
     * @param open
     *         What is shown before the items.
     * @param close
     *         What is shown after the items.
     * @param omitted
     *         The number of items left out when they were captured.
     * @param <T>
     *         The type of the items.
     *
     * @return The paragraph.
     */
    private static <T> Paragraph items(
            final List<T> items,
            final Function<? super T, String> text,
            final String open,
            final String close,
            final int omitted
    ) {

        final Paragraph.Builder paragraph = Paragraph.builder()
                .add(Run.decoration(open))
                .addAll(items, item -> Run.item(text.apply(item)), SEPARATOR)
                .counting(MORE);

        if (omitted > 0) {

            if (!items.isEmpty()) {
                paragraph.add(SEPARATOR);
            }

            paragraph.add(Run.omitted(omitted));
        }

        return paragraph.closing(Run.decoration(close)).build();
    }
}
