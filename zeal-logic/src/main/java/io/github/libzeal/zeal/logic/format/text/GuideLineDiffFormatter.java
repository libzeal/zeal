package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.*;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Change;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Layout;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Row;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Token;
import io.github.libzeal.zeal.logic.format.text.DiffLine.Guide;

import java.util.ArrayList;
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
final class GuideLineDiffFormatter implements DiffFormatter {

    @Override
    public List<DiffLine> format(
            final Diff expected,
            final Diff actual,
            final int maximumWidth,
            final int maximumLines
    ) {

        final Layout layout = DiffLayout.layout(expected, actual, GuideLineDiffFormatter::token, maximumWidth, maximumLines);
        final List<DiffLine> lines = new ArrayList<>();

        for (int i = 0; i < layout.rows().size(); i++) {

            final Row row = layout.rows().get(i);
            final String suffix = layout.isTruncated() && i == layout.rows().size() - 1 ? TextLayout.ELLIPSIS : "";

            lines.add(new DiffLine.Expected(row.expected() + suffix));
            guide(row, Token::expected, Change::expected).ifPresent(lines::add);
            lines.add(new DiffLine.Actual(row.actual() + suffix));
            guide(row, Token::actual, Change::actual).ifPresent(lines::add);
        }

        layout.caption().map(DiffLine.Caption::new).ifPresent(lines::add);

        return lines;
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
    private static Optional<Guide> guide(
            final Row row,
            final Function<Token, String> text,
            final Function<Change, List<Segment>> segments
    ) {

        final StringBuilder guide = new StringBuilder();

        for (final Token token : row.tokens()) {

            final String tokenText = text.apply(token);
            final String tokenMarks = token.change()
                    .map(change -> marks(segments.apply(change)))
                    .map(marks -> marks.substring(token.offset(), token.offset() + tokenText.length()))
                    .orElse(" ".repeat(tokenText.length()));

            guide.append(tokenMarks);
        }

        final String stripped = guide.toString().stripTrailing();

        if (stripped.isEmpty()) {
            return Optional.empty();
        }
        else {
            return Optional.of(new DiffLine.Guide(stripped));
        }
    }

    private static String marks(final List<Segment> segments) {

        final StringBuilder marks = new StringBuilder();

        for (final Segment segment : segments) {

            final char mark = switch (segment) {
                case Removed removed -> '-';
                case Added added -> '+';
                case Updated updated -> '^';
                case Omitted omitted -> ' ';
                case Same same -> ' ';
            };

            marks.repeat(String.valueOf(mark), segment.text().length());
        }

        return marks.toString();
    }
}
