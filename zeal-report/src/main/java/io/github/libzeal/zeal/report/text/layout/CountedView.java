package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Cuts;
import io.github.libzeal.zeal.report.notation.Notation;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import io.github.libzeal.zeal.report.text.block.Block;
import io.github.libzeal.zeal.report.text.block.Paragraph;
import io.github.libzeal.zeal.report.text.block.Run;
import io.github.libzeal.zeal.report.text.theme.Role;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

import static java.util.Objects.requireNonNull;

abstract sealed class CountedView implements ValueView permits TextView, ItemsView {

    private static final Run ELLIPSIS = Run.item(Notation.ellipsis());
    private static final Run SPACE = Run.separator(" ");

    private final Enclosure enclosure;
    private final @Nullable String unit;

    CountedView(final Enclosure enclosure, final @Nullable String unit) {
        this.enclosure = requireNonNull(enclosure);
        this.unit = unit;
    }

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

    static String kept(final String text, final int length) {
        return text.length() <= length ? text : Cuts.cut(text, length);
    }

    record Shown(Consumer<Paragraph.Builder> content, int omitted) {
    }
}
