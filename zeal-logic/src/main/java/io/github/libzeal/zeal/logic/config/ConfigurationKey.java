package io.github.libzeal.zeal.logic.config;

/**
 * A setting that can be changed from outside the code. Each one has a JVM
 * property and an environment variable. For example, the maximum line width can
 * be set using either of the following:
 * <pre>{@code
 * java -Dzeal.text-formatter.maximum-line-width=100 ...
 * export ZEAL_TEXT_FORMATTER_MAXIMUM_LINE_WIDTH=100
 * }</pre>
 * See {@link ZealConfiguration} for the order of precedence and how JVM
 * properties, environment variables, and other forms of settings are combined
 * to form the resulting configuration. See {@link ConfigurationKeys} for a
 * complete list of every setting.
 *
 * @author Justin Albano
 */
public sealed interface ConfigurationKey permits
        ConfigurationKeys.Evaluation,
        ConfigurationKeys.Output,
        ConfigurationKeys.TextFormatter {

    /**
     * Obtains the name of the JVM property.
     *
     * @return The name of the JVM property.
     */
    String property();

    /**
     * Obtains the name of the environment variable.
     *
     * @return The name of the environment variable.
     */
    String variable();
}
