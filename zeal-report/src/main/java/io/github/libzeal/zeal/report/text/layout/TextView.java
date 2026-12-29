package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import io.github.libzeal.zeal.report.text.block.Run;

import static java.util.Objects.requireNonNull;

final class TextView extends CountedView {

    private final String text;
    private final int omitted;
    private final boolean isFixed;

    private TextView(final String text, final int omitted, final boolean isFixed, final Enclosure enclosure) {
        super(enclosure, null);
        this.text = requireNonNull(text);
        this.omitted = omitted;
        this.isFixed = isFixed;
    }

    static TextView of(final String text, final int omitted, final Enclosure enclosure) {
        return new TextView(text, omitted, false, enclosure);
    }

    static TextView fixed(final String text, final Enclosure enclosure) {
        return new TextView(text, 0, true, enclosure);
    }

    @Override
    Shown shown(final int length) {

        final String kept = isFixed ? text : kept(text, length);

        return new Shown(paragraph -> paragraph.add(Run.text(kept)), omitted + text.length() - kept.length());
    }
}
