package io.github.libzeal.zeal.values.collection;

import java.util.ArrayList;

// Fails to look for any element
final class ThrowingList extends ArrayList<String> {

    @Override
    public boolean contains(final Object element) {
        throw new NullPointerException();
    }

    @Override
    public int indexOf(final Object element) {
        throw new NullPointerException();
    }

    @Override
    public int lastIndexOf(final Object element) {
        throw new NullPointerException();
    }
}
