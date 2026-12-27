package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;

public interface Theme {

    Symbols symbols();

    Colors colors();

    static Theme plain() {
        return PlainTheme.INSTANCE;
    }

    static Theme color() {
        return ColorTheme.INSTANCE;
    }

    default String display(final Block report, final int width) {
        return report
                .mark(symbols())
                .render(width)
                .toText(colors());
    }
}
