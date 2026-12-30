package io.github.libzeal.zeal.logic.util;

import java.util.ArrayList;
import java.util.List;

// TODO Review generated documentation

/**
 * A utility class that creates lists.
 *
 * @author Justin Albano
 */
public final class Lists {

    private static final int MAXIMUM_CAPACITY = 10;

    private Lists() {
    }

    // TODO Review generated documentation

    /**
     * Creates an empty list that has room for a small number of elements, which
     * uses less memory than a list with the default size. A list for many
     * elements starts with the default size and grows as needed, since it may
     * not be filled, such as when most children of a group are skipped.
     *
     * @param count
     *         The number of elements that are expected.
     * @param <T>
     *         The type of the elements.
     *
     * @return A new list that can be changed.
     */
    public static <T> List<T> sizedFor(final int count) {
        return new ArrayList<>(Math.min(count, MAXIMUM_CAPACITY));
    }
}
