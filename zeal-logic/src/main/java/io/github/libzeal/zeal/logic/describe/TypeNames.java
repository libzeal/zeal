package io.github.libzeal.zeal.logic.describe;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TypeNames {

    private TypeNames() {
    }

    public static String of(final Class<?> type) {
        // How a list, set, or map is implemented does not affect whether it is
        // equal to another
        if (List.class.isAssignableFrom(type)) {
            return "List";
        }

        if (Set.class.isAssignableFrom(type)) {
            return "Set";
        }

        if (Map.class.isAssignableFrom(type)) {
            return "Map";
        }

        return type.isAnonymousClass() ? type.getName() : type.getSimpleName();
    }
}
