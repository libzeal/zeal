import org.jspecify.annotations.NullMarked;

@NullMarked
module zeal.config {

    requires static transitive org.jspecify;
    requires transitive zeal.logic;
    requires transitive zeal.report;

    exports io.github.libzeal.zeal.config;
}
