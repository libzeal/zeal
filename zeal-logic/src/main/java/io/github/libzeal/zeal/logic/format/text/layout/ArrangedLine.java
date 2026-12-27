package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.List;

record ArrangedLine(String text, List<Span> spans) {

    ArrangedLine(final String text) {
        this(text, List.of());
    }

    int width() {
        return text.length();
    }

    ArrangedLine beside(final int column, final ArrangedLine right) {

        final String padding = " ".repeat(Math.max(0, column - text.length()));

        final String left = text + padding;

        return new ArrangedLine(left + right.text, Span.join(spans, right.spans, left.length()));
    }

    ArrangedLine indentedBy(final String indent) {
        return new ArrangedLine(indent + text, Span.moved(spans, indent.length()));
    }

    void colorTo(final StringBuilder colored, final Colors colors) {

        int position = 0;

        for (int i = 0; i < spans.size(); i++) {

            final Span first = spans.get(i);
            int end = first.end();

            // Neighbors with the same roles are colored as one
            while (i + 1 < spans.size() && spans.get(i + 1).continues(first.roles(), end)) {
                i++;
                end = spans.get(i).end();
            }

            colored.append(text, position, first.start())
                    .append(colors.color(first.roles(), text.substring(first.start(), end)));
            position = end;
        }

        colored.append(text, position, text.length());
    }
}
