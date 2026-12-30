import org.jspecify.annotations.NullMarked;

@NullMarked
module zeal.config {

    requires static transitive org.jspecify;

    exports io.github.libzeal.zeal.config;
}
