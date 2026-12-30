package io.github.libzeal.zeal.config;

@FunctionalInterface
public interface SettingsHandler<C> {

    C handle(C configuration, String value);
}
