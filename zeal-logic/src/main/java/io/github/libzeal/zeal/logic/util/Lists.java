package io.github.libzeal.zeal.logic.util;

import java.util.ArrayList;
import java.util.List;

public final class Lists {

    private static final int MAXIMUM_CAPACITY = 10;

    private Lists() {
    }

    public static <T> List<T> sizedFor(final int count) {
        return new ArrayList<>(Math.min(count, MAXIMUM_CAPACITY));
    }
}
