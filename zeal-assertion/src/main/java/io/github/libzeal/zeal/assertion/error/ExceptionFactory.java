package io.github.libzeal.zeal.assertion.error;

@FunctionalInterface
public interface ExceptionFactory<E extends Throwable> {

    E create(String report);
}
