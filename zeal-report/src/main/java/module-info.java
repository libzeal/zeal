import org.jspecify.annotations.NullMarked;

@NullMarked
module zeal.report {

    requires static transitive org.jspecify;
    requires transitive zeal.logic;

    exports io.github.libzeal.zeal.report;
    exports io.github.libzeal.zeal.report.text;
    exports io.github.libzeal.zeal.report.text.block;
    exports io.github.libzeal.zeal.report.text.layout;
    exports io.github.libzeal.zeal.report.text.theme;
}
