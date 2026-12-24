package io.github.libzeal.zeal.values;

public final class Secrets {

    private Secrets() {
    }

    public static <V extends ObjectValue<?, V>> V secret(final V value) {

        value.markSecret();

        return value;
    }
}
