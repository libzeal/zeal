package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Cuts;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.block.Run;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.notation.Notation;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

import static java.util.Objects.requireNonNull;

/**
 * A view of a value that is shortened by leaving out its end, which is replaced
 * by an ellipsis and counted. What the value is enclosed in is always shown, as
 * in {@code [Frodo, ...]}, and is not counted.
 *
 * @author Justin Albano
 */
abstract sealed class CountedView implements ValueView permits TextView, ItemsView {

    private static final Run ELLIPSIS = Run.item(Notation.ellipsis());
    private static final Run SPACE = Run.separator(" ");

    private final Enclosure enclosure;
    private final @Nullable String unit;

    /**
     * Creates a view.
     *
     * @param enclosure
     *         What is shown around the value.
     * @param unit
     *         The unit of what is left out, such as {@code more}, or
     *         {@code null} if characters are left out.
     */
    CountedView(final Enclosure enclosure, final @Nullable String unit) {
        this.enclosure = requireNonNull(enclosure);
        this.unit = unit;
    }

    /**
     * Decides what is shown of the value.
     *
     * @param length
     *         The maximum length, in characters, or {@link Integer#MAX_VALUE}
     *         to show everything that was captured.
     *
     * @return What is shown.
     */
    abstract Shown shown(int length);

    @Override
    public final void addTo(final Paragraph.Builder paragraph, final int length) {

        final Shown shown = shown(length);
        final boolean isCut = shown.omitted() > 0;

        addOpening(paragraph);
        shown.content().accept(paragraph);

        if (isCut) {
            paragraph.add(ELLIPSIS);
        }
        if (!enclosure.close().isEmpty()) {
            paragraph.add(Run.closing(enclosure.close()));
        }
        if (isCut) {
            paragraph.add(SPACE).add(caption(shown.omitted()));
        }
    }

    private void addOpening(final Paragraph.Builder paragraph) {
        if (!enclosure.open().isEmpty()) {
            paragraph.add(Run.opening(enclosure.open()));
        }
    }

    /**
     * Obtains the count of what was left out, such as {@code (+3 more)} for a
     * sequence or {@code (+3)} for text.
     *
     * @param omitted
     *         The number of characters or items left out.
     *
     * @return The count.
     */
    private Run caption(final int omitted) {
        return unit == null ? Run.caption(omitted) : Run.caption(omitted, unit);
    }

    @Override
    public final Block block(final int maximumLines, final Role... roles) {

        final Shown shown = shown(Integer.MAX_VALUE);
        final Paragraph.Builder paragraph = Paragraph.builder();

        addOpening(paragraph);
        shown.content().accept(paragraph);

        if (shown.omitted() > 0) {
            paragraph.add(Run.omitted(shown.omitted()));
        }
        if (!enclosure.close().isEmpty()) {
            paragraph.closing(Run.closing(enclosure.close()));
        }
        if (unit != null) {
            paragraph.counting(unit);
        }

        return paragraph.build()
                .maximumLines(maximumLines)
                .as(roles);
    }

    /**
     * Obtains the start of the supplied text that is kept.
     *
     * @param text
     *         The text.
     * @param length
     *         The maximum length, in characters.
     *
     * @return The start of the text, or the whole text if it is not too long.
     */
    static String kept(final String text, final int length) {
        return text.length() <= length ? text : Cuts.cut(text, length);
    }

    /**
     * What is shown of a value, without what encloses it. The ellipsis and the
     * count are not part of the content, since where they are shown depends on
     * how the value is shown.
     *
     * @param content
     *         The function that adds the content to a paragraph. If items were
     *         left out, the content ends with a separator, so that an ellipsis
     *         can follow it.
     * @param omitted
     *         The number of characters or items left out.
     */
    record Shown(Consumer<Paragraph.Builder> content, int omitted) {
    }
}
