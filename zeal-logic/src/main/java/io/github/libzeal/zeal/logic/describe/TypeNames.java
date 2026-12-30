package io.github.libzeal.zeal.logic.describe;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A utility class that names types in reports, such as when two values look the
 * same, but have different types.
 *
 * @author Justin Albano
 */
public final class TypeNames {

    private TypeNames() {
    }

    /**
     * Obtains the name of a type to show in a report. Lists, sets, and maps are
     * named by their interface, since different implementations can be equal.
     * An anonymous type has no simple name, so its full name is used. Any other
     * type is named by its simple name.
     *
     * @param type
     *         The type.
     *
     * @return The name of the type.
     */
    public static String of(final Class<?> type) {

        // How a list, set, or map is implemented does not affect whether it is
        // equal to another
        if (List.class.isAssignableFrom(type)) {
            return "List";
        }
        else if (Set.class.isAssignableFrom(type)) {
            return "Set";
        }
        else if (Map.class.isAssignableFrom(type)) {
            return "Map";
        }
        else if (type.isAnonymousClass()) {
            return type.getName();
        }
        else {
            return type.getSimpleName();
        }
    }
}
