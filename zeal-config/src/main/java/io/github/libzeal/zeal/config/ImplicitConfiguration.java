package io.github.libzeal.zeal.config;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

public final class ImplicitConfiguration<C> {

    private final UnaryOperator<C> external;
    private C code;
    private volatile C current;

    public ImplicitConfiguration(final C defaults, final UnaryOperator<C> external) {
        this.external = requireNonNull(external);
        this.code = requireNonNull(defaults);
        this.current = requireNonNull(external.apply(defaults));
    }

    public C current() {
        return current;
    }

    public synchronized void update(final UnaryOperator<C> change) {

        final C changed = requireNonNull(change.apply(code));
        final C result = requireNonNull(external.apply(changed));

        code = changed;
        current = result;
    }
}
