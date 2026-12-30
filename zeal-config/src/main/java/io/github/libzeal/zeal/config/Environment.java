package io.github.libzeal.zeal.config;

import org.jspecify.annotations.Nullable;

public interface Environment {

    static Environment system() {
        return new SystemEnvironment();
    }

    @Nullable String property(String name);

    @Nullable String variable(String name);

    void warn(String warning);
}
