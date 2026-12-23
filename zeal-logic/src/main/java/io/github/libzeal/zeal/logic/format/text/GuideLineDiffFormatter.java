package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.*;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Change;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Layout;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Row;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Token;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Formats a difference with a guideline under each string that marks its
 * changes:
 * <ul>
 *     <li>{@code -} marks text missing from the actual string</li>
 *     <li>{@code +} marks text missing from the expected string</li>
 *     <li>{@code ^} marks text that differs between the strings</li>
 * </ul>
 * <p>
 * For example:
 * <pre>
 * "Not all those who wander are lost."
 *                     ^          -
 * "Not all those who wonder are lst."
 *                     ^
 * </pre>
 * Guidelines are only shown beneath lines that have changes.
 *
 * @author Justin Albano
 */
public final class GuideLineDiffFormatter implements DiffFormatter {

    private final int context;

    /**
     * Creates a new guideline formatter that shows
     * {@value DiffContext#DEFAULT_CONTEXT} unchanged characters on each side of
     * a change.
     */
    public GuideLineDiffFormatter() {
        this(DiffContext.DEFAULT_CONTEXT);
    }

    /**
     * Creates a new guideline formatter that shows the supplied number of
     * unchanged characters on each side of a change. Longer unchanged text is
     * left out and replaced by an ellipsis, unless only a few characters would
     * be left out.
     *
     * @param context
     *         The number of unchanged characters shown on each side of a
     *         change. A context of 0 shows only the changes.
     *
     * @throws IllegalArgumentException
     *         The supplied context is negative.
     */
    public GuideLineDiffFormatter(final int context) {

        if (context < 0) {
            throw new IllegalArgumentException("Context must not be negative. Was: " + context);
        }

        this.context = context;
    }

    @Override
    public List<DiffPart> format(
            final Diff expected,
            final Diff actual,
            final int maximumWidth,
            final int maximumLines
    ) {

        final Layout layout = DiffLayout.layout(expected, actual, GuideLineDiffFormatter::token, maximumWidth, maximumLines, context);

        return layout.parts(
                row -> DiffLayout.withLine(
                        DiffLayout.escapedLine(row.expected()),
                        guide(row, Token::expected, Change::expected).orElse(null)
                ),
                row -> DiffLayout.withLine(
                        DiffLayout.escapedLine(row.actual()),
                        guide(row, Token::actual, Change::actual).orElse(null)
                )
        );
    }

    private static Token token(final Change change) {
        return Token.of(change, change.expectedText(), change.actualText());
    }

    /**
     * Creates the guideline under one string of the supplied row, marking the
     * changes in that string.
     *
     * @param row
     *         The row.
     * @param text
     *         The function that obtains the text of a token in that string.
     * @param segments
     *         The function that obtains the segments of a change in that
     *         string.
     *
     * @return An {@link Optional} populated with the guideline if the string
     * has any changes on the row; an empty {@link Optional} otherwise.
     */
    private static Optional<String> guide(
            final Row row,
            final Function<Token, String> text,
            final Function<Change, List<Segment>> segments
    ) {

        final StringBuilder guide = new StringBuilder();

        for (final Token token : row.tokens()) {

            final String tokenText = text.apply(token);

            // When a change is split across rows, the shorter string runs out
            // of text first, so there is nothing left to mark in it
            if (tokenText.isEmpty()) {
                continue;
            }

            final Optional<Change> change = token.change();

            if (change.isPresent()) {
                appendMarks(guide, segments.apply(change.get()), token.offset(), tokenText.length());
            }
            else {
                guide.repeat(' ', tokenText.length());
            }
        }

        final String stripped = guide.toString().stripTrailing();

        if (stripped.isEmpty()) {
            return Optional.empty();
        }
        else {
            return Optional.of(stripped);
        }
    }

    /**
     * Appends the marks of the part of a change that a token shows, which
     * starts at the supplied offset into the change.
     *
     * @param guide
     *         The guideline to append to.
     * @param segments
     *         The segments of the change.
     * @param offset
     *         The offset into the change at which the token starts.
     * @param length
     *         The length of the token.
     */
    private static void appendMarks(
            final StringBuilder guide,
            final List<Segment> segments,
            final int offset,
            final int length
    ) {

        final int end = offset + length;
        int position = 0;

        for (final Segment segment : segments) {

            final int segmentEnd = position + segment.text().length();
            final int count = Math.min(segmentEnd, end) - Math.max(position, offset);

            if (count > 0) {
                guide.repeat(mark(segment), count);
            }

            position = segmentEnd;

            if (position >= end) {
                break;
            }
        }
    }

    private static char mark(final Segment segment) {
        return switch (segment) {
            case Removed removed -> '-';
            case Added added -> '+';
            case Updated updated -> '^';
            case Omitted omitted -> ' ';
            case Same same -> ' ';
        };
    }
}
