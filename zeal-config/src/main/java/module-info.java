import org.jspecify.annotations.NullMarked;

/**
 * Module containing the configuration of Zeal, including the settings that are
 * read from environment variables and JVM properties.
 *
 * @author Justin Albano
 */
@NullMarked
module zeal.config {

    requires static transitive org.jspecify;
    requires transitive zeal.logic;
    requires transitive zeal.report;

    exports io.github.libzeal.zeal.config;
}
