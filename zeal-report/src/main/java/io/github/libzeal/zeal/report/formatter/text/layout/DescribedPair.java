package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import org.jspecify.annotations.Nullable;

/**
 * The texts of an expected and an actual description that are shown next to
 * each other without marking their changes, such as in the summary.
 *
 * @param expected
 *         The text of the expected description.
 * @param actual
 *         The text of the actual description.
 *
 * @author Justin Albano
 */
record DescribedPair(String expected, String actual) {

    /**
     * Obtains the texts of the supplied expected and actual descriptions, with
     * the unchanged text of a diff cut to the
     * {@value DiffExcerpt#DEFAULT_CONTEXT} characters next to each change. A
     * pair of diffs is cut by the changes of both diffs, since a diff by itself
     * cannot tell that its start or end is next to a change that only the other
     * diff holds, such as text added to the end of the actual string. A diff
     * inside a negated description (such as {@code not[...]}) still counts as
     * part of the pair.
     *
     * @param expected
     *         The expected description.
     * @param actual
     *         The actual description.
     *
     * @return The texts of the expected and actual descriptions.
     */
    static DescribedPair of(final Description expected, final Description actual) {

        final Diff expectedDiff = diffOf(expected);
        final Diff actualDiff = diffOf(actual);

        if (expectedDiff != null && actualDiff != null && Diff.isPair(expectedDiff, actualDiff)) {

            final DiffExcerpt.Pair pair = DiffExcerpt.between(expectedDiff, actualDiff, DiffExcerpt.DEFAULT_CONTEXT);

            return new DescribedPair(text(expected, pair.expected()), text(actual, pair.actual()));
        }

        return new DescribedPair(text(expected, excerptOf(expectedDiff)), text(actual, excerptOf(actualDiff)));
    }

    private static @Nullable Diff diffOf(final Description description) {
        return switch (description) {
            case final Diff diff -> diff;
            case final Description.Negated negated -> diffOf(negated.negated());
            default -> null;
        };
    }

    private static @Nullable DiffExcerpt excerptOf(final @Nullable Diff diff) {
        return diff == null ? null : DiffExcerpt.of(diff, DiffExcerpt.DEFAULT_CONTEXT);
    }

    private static String text(final Description description, final @Nullable DiffExcerpt excerpt) {

        if (excerpt == null) {
            return DescriptionText.of(description);
        }

        return description instanceof Description.Negated(
                final Description negated
        ) ?
                Enclosure.negated().around(text(negated, excerpt)) :
                excerpt.text();
    }
}
