import org.jspecify.annotations.NullMarked;

/**
 * Module containing an SDK for settings that can be made both by code and
 * externally, using JVM properties and environment variables.
 *
 * @author Justin Albano
 */
@NullMarked
module zeal.config {

    requires static transitive org.jspecify;

    exports io.github.libzeal.zeal.config;
}
