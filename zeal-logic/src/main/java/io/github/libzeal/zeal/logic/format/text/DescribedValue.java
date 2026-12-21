package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A block that shows a described value, such as the expected or actual value of
 * a root cause. Text is wrapped between words, while sequences and maps are
 * wrapped between their items. Anything that does not fit, or that was left out
 * when the value was described, is counted in a caption. For example:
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
 * @since 0.5.0
 */
public final class DescribedValue implements Block {

    private static final int NARROWEST = TextLayout.ELLIPSIS.length() + 1;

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

        final int available = Math.max(NARROWEST, width);

        return Lines.of(switch (description) {
            case final Description.Text text -> {

                final TextLayout.Wrapped wrapped = TextLayout.wrap(text.text(), available, maximumLines);

                yield new TextLayout.Wrapped(
                        wrapped.lines(),
                        wrapped.hiddenCharacters() + text.omitted()
                ).linesWithCaption();
            }
            case final Description.Sequence sequence -> items(
                    sequence.elements().stream().map(Description::text).toList(),
                    "[",
                    "]",
                    sequence.omitted(),
                    available
            );
            case final Description.Map map -> items(
                    map.entries().stream().map(Description.Map.Entry::text).toList(),
                    "{",
                    "}",
                    map.omitted(),
                    available
            );
            case final Description.Diff diff ->
                    TextLayout.wrap(diff.text(), available, maximumLines).linesWithCaption();
        });
    }

    private List<String> items(
            final List<String> items,
            final String open,
            final String close,
            final int omitted,
            final int width
    ) {
        return TextLayout.wrapItems(items, open, close, omitted, width, maximumLines).linesWithCaption();
    }
}
