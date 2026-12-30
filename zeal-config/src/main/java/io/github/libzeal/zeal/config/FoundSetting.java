package io.github.libzeal.zeal.config;

import java.util.List;

/**
 * The values that were found for an external setting.
 *
 * @param handler
 *         Applies one of the values.
 * @param values
 *         The values in the order that they are tried, which is empty if the
 *         setting was not made.
 * @param <C>
 *         The type of the configuration that the setting changes.
 *
 * @author Justin Albano
 */
record FoundSetting<C>(SettingHandler<C> handler, List<Value> values) {

    /**
     * A value that was found.
     *
     * @param name
     *         The name of the JVM property or environment variable.
     * @param text
     *         The text that it is set to.
     */
    record Value(String name, String text) {
    }
}
