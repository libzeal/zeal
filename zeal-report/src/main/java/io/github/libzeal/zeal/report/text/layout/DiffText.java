package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.notation.Notation;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A utility class that creates the plain text of diffs, without marking their
 * changes, for values that are shown by themselves, such as in the summary.
 *
 * @author Justin Albano
 */
final class DiffText {

    private DiffText() {
    }

    /**
     * Obtains the text of the supplied description as it is shown by itself,
     * rather than next to the other description of its pair, with the unchanged
     * text of a diff cut to the {@value DiffExcerpt#DEFAULT_CONTEXT} characters
     * next to each change. A diff inside a negated description (such as
     * {@code not[...]}) is cut in the same way.
     *
     * @param description
     *         The description.
     *
     * @return The text of the description.
     */
    static String of(final Description description) {
        return diffOf(description) instanceof final Diff diff ?
                text(description, DiffExcerpt.of(diff, DiffExcerpt.DEFAULT_CONTEXT)) :
                DescriptionText.of(description);
    }

    /**
     * Obtains the texts of the supplied expected and actual descriptions, as
     * {@link #of(Description)} does for each, but cutting a pair of diffs by
     * the changes of both diffs. A diff by itself cannot tell that its start or
     * end is next to a change that only the other diff holds, such as text
     * added to the end of the actual string. A diff inside a negated
     * description (such as {@code not[...]}) still counts as part of the pair.
     *
     * @param expected
     *         The expected description.
     * @param actual
     *         The actual description.
     *
     * @return The texts of the expected and actual descriptions.
     */
    static Texts between(final Description expected, final Description actual) {

        if (diffOf(expected) instanceof final Diff expectedDiff
                && diffOf(actual) instanceof final Diff actualDiff
                && Diff.isPair(expectedDiff, actualDiff)) {

            final DiffExcerpt.Pair pair = DiffExcerpt.between(expectedDiff, actualDiff, DiffExcerpt.DEFAULT_CONTEXT);

            return new Texts(text(expected, pair.expected()), text(actual, pair.actual()));
        }

        return new Texts(of(expected), of(actual));
    }

    private static @Nullable Diff diffOf(final Description description) {
        return switch (description) {
            case final Diff diff -> diff;
            case final Description.Negated negated -> diffOf(negated.negated());
            default -> null;
        };
    }

    private static String text(final Description description, final DiffExcerpt excerpt) {

        if (description instanceof Description.Negated(
                final Description negated
        )) {
            return Notation.NEGATED.open() + text(negated, excerpt) + Notation.NEGATED.close();
        }

        final StringBuilder text = new StringBuilder();

        append(text, excerpt.pieces(), false);

        return text.toString();
    }

    /**
     * Appends the supplied pieces to the supplied text.
     *
     * @param text
     *         The text to append to.
     * @param pieces
     *         The pieces.
     * @param followsEllipsis
     *         True if the text ends with an ellipsis for text that was left
     *         out; false otherwise.
     *
     * @return True if the text now ends with such an ellipsis; false otherwise.
     */
    private static boolean append(
            final StringBuilder text,
            final List<? extends DiffExcerpt.Piece> pieces,
            final boolean followsEllipsis
    ) {

        // Changes are not marked, so text left out at the end of a change and
        // right after it is shown as a single ellipsis
        boolean endsWithEllipsis = followsEllipsis;

        for (final DiffExcerpt.Piece piece : pieces) {
            endsWithEllipsis = switch (piece) {
                case DiffExcerpt.Text(final String kept) -> {
                    text.append(kept);
                    yield false;
                }
                case DiffExcerpt.LeftOut ignored -> {

                    if (!endsWithEllipsis) {
                        text.append(Notation.ELLIPSIS);
                    }

                    yield true;
                }
                case DiffExcerpt.Change(
                        final List<DiffExcerpt.Unmarked> changed
                ) -> append(text, changed, endsWithEllipsis);
            };
        }

        return endsWithEllipsis;
    }

    /**
     * The texts of a pair of descriptions, as they are shown by themselves.
     *
     * @param expected
     *         The text of the expected description.
     * @param actual
     *         The text of the actual description.
     */
    record Texts(String expected, String actual) {
    }
}
