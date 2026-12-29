package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.notation.Notation;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import io.github.libzeal.zeal.report.text.block.Block;
import io.github.libzeal.zeal.report.text.block.Paragraph;
import io.github.libzeal.zeal.report.text.theme.Role;

sealed interface ValueView permits CountedView, PhraseView {

    static ValueView of(final Description description) {
        return of(description, Enclosure.NONE);
    }

    private static ValueView of(final Description description, final Enclosure enclosure) {
        return switch (description) {
            case final Description.Null ignored ->
                    TextView.fixed(DescriptionText.of(description), enclosure);
            case final Description.Secret ignored ->
                    TextView.fixed(DescriptionText.of(description), enclosure);
            case final Description.Text text ->
                    TextView.of(text.captured(), text.omitted(), enclosure);
            case final Description.Diff diff ->
                    TextView.of(DiffExcerpt.of(diff, DiffExcerpt.DEFAULT_CONTEXT).text(), 0, enclosure);
            case final Description.Sequence sequence ->
                    ItemsView.of(sequence, enclosure);
            case final Description.Map map ->
                    ItemsView.of(map, enclosure);
            case final Description.Phrase phrase ->
                    new PhraseView(phrase, enclosure);
            case final Description.Negated negated ->
                    of(negated.negated(), enclosure.around(Notation.NEGATED));
        };
    }

    void addTo(Paragraph.Builder paragraph, int length);

    Block block(int maximumLines, Role... roles);
}
