package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Cuts;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.*;
import io.github.libzeal.zeal.report.util.Truncation;

import java.util.List;
import java.util.StringJoiner;

/**
 * A utility class that creates the text of descriptions. A {@link Description}
 * only records facts about a value, so this decides how they are shown, such as
 * which brackets are used and how anything left out is counted. Every part of a
 * report uses it, and so should custom layouts and formatters, so that the same
 * value looks the same everywhere.
 *
 * @author Justin Albano
 */
public final class DescriptionText {

    static final String SEQUENCE_OPEN = "[";
    static final String SEQUENCE_CLOSE = "]";
    static final String MAP_OPEN = "{";
    static final String MAP_CLOSE = "}";
    static final String NEGATED_OPEN = "not[";
    static final String NEGATED_CLOSE = "]";
    static final String SEPARATOR = ", ";
    static final String MORE = "more";

    private static final int MAXIMUM_LENGTH = 10_000;

    private DescriptionText() {
    }

    /**
     * Creates the text of a description on a single line, without any styling.
     * For example:
     * <ul>
     * <li>A value: {@code Frodo}</li> <li>A {@code null} value:
     * {@code (null)}</li> <li>A secret: {@code (secret)}</li> <li>A sequence:
     * {@code [Frodo, Sam, ...] (+7 more)}</li> <li>A map:
     * {@code {Frodo=Shire, Boromir=Gondor}}</li> <li>A negated value:
     * {@code not[Mordor]}</li>
     * </ul>
     * <p>
     * Values that were cut when they were captured end with an ellipsis. The
     * text of a very large sequence or map is also cut.
     *
     * @param description
     *         The description.
     *
     * @return The text of the description.
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public static String of(final Description description) {
        return switch (description) {
            case final Null ignored -> "(null)";
            case final Secret ignored -> "(secret)";
            case final Text text ->
                    text.isTruncated() ? text.captured() + Truncation.ELLIPSIS : text.captured();
            case final Sequence sequence -> {

                final List<String> elements = sequence.elements()
                        .stream()
                        .map(DescriptionText::of)
                        .toList();

                yield join(elements, SEQUENCE_OPEN, SEQUENCE_CLOSE, sequence.omitted());
            }
            case final Description.Map map -> {

                final List<String> entries = map.entries()
                        .stream()
                        .map(DescriptionText::of)
                        .toList();

                yield join(entries, MAP_OPEN, MAP_CLOSE, map.omitted());
            }
            case final Diff diff -> of(diff);
            case final Phrase phrase -> of(phrase);
            case final Negated negated ->
                    NEGATED_OPEN + of(negated.negated()) + NEGATED_CLOSE;
        };
    }
    
    /**
     * Creates the text of an entry of a map, such as {@code Frodo=Shire}.
     *
     * @param entry
     *         The description of the entry.
     *
     * @return The text of the entry.
     */
    static String of(final Description.Map.Entry entry) {
        return of(entry.key()) + "=" + of(entry.value());
    }

    private static String of(final Diff diff) {

        final StringBuilder text = new StringBuilder();

        for (final Diff.Segment segment : diff.segments()) {
            switch (segment) {
                case final Diff.Captured captured ->
                        text.append(captured.text());
                case final Diff.Omitted ignored ->
                        text.append(Truncation.ELLIPSIS);
            }
        }

        return text.toString();
    }

    private static String of(final Phrase phrase) {

        final StringBuilder text = new StringBuilder();

        for (final Phrase.Part part : phrase.parts()) {
            switch (part) {
                case Phrase.Literal(final String literal) ->
                        text.append(literal);
                case Phrase.Value(final Description value) ->
                        text.append(of(value));
            }
        }

        return text.toString();
    }

    private static String join(
            final List<String> items,
            final String open,
            final String close,
            final int omitted
    ) {

        final StringJoiner joiner = new StringJoiner(SEPARATOR, open, close);

        items.forEach(joiner::add);

        if (omitted > 0) {
            joiner.add(Truncation.ELLIPSIS);
        }

        final String joined = joiner.toString();
        final String text = joined.length() <= MAXIMUM_LENGTH ?
                joined :
                Cuts.cut(joined, MAXIMUM_LENGTH) + Truncation.ELLIPSIS;

        return omitted == 0 ? text : text + " " + Truncation.caption(omitted, MORE);
    }
}
