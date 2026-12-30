import org.jspecify.annotations.NullMarked;

/**
 * Module containing the assertions used to evaluate Zeal values and their
 * configuration, including the settings that are read from environment
 * variables and JVM properties.
 *
 * @author Justin Albano
 */
@NullMarked
module zeal.assertion {

    requires static transitive org.jspecify;
    requires transitive zeal.config;
    requires transitive zeal.logic;
    requires transitive zeal.report;

    exports io.github.libzeal.zeal.assertion;
    exports io.github.libzeal.zeal.assertion.config;
    exports io.github.libzeal.zeal.assertion.error;
}