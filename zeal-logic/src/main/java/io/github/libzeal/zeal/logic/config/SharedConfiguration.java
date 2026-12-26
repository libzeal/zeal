package io.github.libzeal.zeal.logic.config;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

final class SharedConfiguration {

    static final SharedConfiguration INSTANCE = new SharedConfiguration(ExternalZealConfiguration.read());

    private final ExternalZealConfiguration external;
    private ZealConfiguration code = ZealConfiguration.defaults();
    private volatile ZealConfiguration current;

    SharedConfiguration(final ExternalZealConfiguration external) {
        this.external = external;
        this.current = external.applyTo(code);
    }

    ZealConfiguration current() {
        return current;
    }

    synchronized void update(final UnaryOperator<ZealConfiguration> change) {

        final ZealConfiguration changed = requireNonNull(change.apply(code));
        final ZealConfiguration result = external.applyTo(changed);

        code = changed;
        current = result;
    }
}
