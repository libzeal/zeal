import org.jspecify.annotations.NullMarked;

/**
 * Module containing the formatters that create reports of evaluations and
 * failed assertions.
 *
 * @author Justin Albano
 */
@NullMarked
module zeal.report {

    requires static transitive org.jspecify;
    requires transitive zeal.logic;

    exports io.github.libzeal.zeal.report;
    exports io.github.libzeal.zeal.report.describe;
    exports io.github.libzeal.zeal.report.json;
    exports io.github.libzeal.zeal.report.text;
    exports io.github.libzeal.zeal.report.text.block;
    exports io.github.libzeal.zeal.report.text.layout;
    exports io.github.libzeal.zeal.report.text.theme;
}
