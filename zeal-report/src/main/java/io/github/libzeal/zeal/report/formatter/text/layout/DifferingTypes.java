package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Sequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A utility class that adds types to expected and actual values that look the
 * same. For example, if {@code 1} is compared to {@code 1L}, the report would
 * otherwise state that {@code 1} was expected, but was {@code 1}.
 *
 * @author Justin Albano
 */
final class DifferingTypes {

    private DifferingTypes() {
    }

    /**
     * Adds types to the values of a description that differ in type from those
     * of another description that looks the same. For example:
     * <ul>
     * <li>{@code 1} and {@code 1L}: {@code 1 (Integer)}</li> <li>A list and a
     * set of {@code 1}: {@code [1] (List)}</li> <li>Lists of {@code 1} and
     * {@code 1L}: {@code [1 (Integer)]}</li>
     * </ul>
     * <p>
     * The elements of sequences, the entries of maps, and the values of phrases
     * are compared by position. Lists, sets, and maps are named by their
     * interface, since different implementations can be equal. The full name of
     * a type is used if the simple names are the same or the type is anonymous.
     *
     * @param description
     *         The description to add types to.
     * @param other
     *         The description that looks the same.
     *
     * @return The description with its differing types added, or an equal
     * description if there are none.
     */
    static Description addedTo(final Description description, final Description other) {

        if (description instanceof final ConditionName name) {
            return addedTo(name.phrase(), other);
        }

        if (other instanceof final ConditionName otherName) {
            return addedTo(description, otherName.phrase());
        }

        if (description instanceof final Phrase phrase) {
            return other instanceof final Phrase otherPhrase ? addedTo(phrase, otherPhrase) : phrase;
        }

        final Class<?> type = typeOf(description);

        if (type == null) {
            return description;
        }

        final String name = nameOf(type);

        if (other instanceof Description.Null) {
            return withType(description, name);
        }

        final Class<?> otherType = typeOf(other);

        if (otherType == null) {
            return description;
        }

        if (!name.equals(nameOf(otherType))) {
            return withType(description, name);
        }

        if (description instanceof final Sequence sequence && other instanceof final Sequence otherSequence) {
            return addedTo(sequence, otherSequence);
        }

        if (description instanceof final Description.Map map && other instanceof final Description.Map otherMap) {
            return addedTo(map, otherMap);
        }

        return type == otherType ? description : withType(description, type.getName());
    }

    private static Phrase addedTo(final Phrase phrase, final Phrase other) {

        final List<Phrase.Part> parts = phrase.parts();
        final List<Phrase.Part> others = other.parts();

        if (parts.size() != others.size()) {
            return phrase;
        }

        Phrase typed = new Phrase(List.of());

        for (int i = 0; i < parts.size(); i++) {
            typed = switch (parts.get(i)) {
                case Phrase.Literal(final String text) -> typed.literal(text);
                case Phrase.Value(final Description value) ->
                        typed.append(others.get(i) instanceof Phrase.Value(
                                final Description otherValue
                        ) ?
                                addedTo(value, otherValue) :
                                value);
            };
        }

        return typed;
    }

    private static Sequence addedTo(final Sequence sequence, final Sequence other) {

        final List<Description> elements = new ArrayList<>(sequence.elements());
        final int compared = Math.min(elements.size(), other.elements().size());

        for (int i = 0; i < compared; i++) {
            elements.set(i, addedTo(elements.get(i), other.elements().get(i)));
        }

        return new Sequence(elements, sequence.omitted(), sequence.type());
    }

    private static Description.Map addedTo(final Description.Map map, final Description.Map other) {

        final List<Description.Map.Entry> entries = new ArrayList<>(map.entries());
        final int compared = Math.min(entries.size(), other.entries().size());

        for (int i = 0; i < compared; i++) {

            final Description.Map.Entry entry = entries.get(i);
            final Description.Map.Entry otherEntry = other.entries().get(i);

            entries.set(
                    i, new Description.Map.Entry(
                            addedTo(entry.key(), otherEntry.key()),
                            addedTo(entry.value(), otherEntry.value())
                    )
            );
        }

        return new Description.Map(entries, map.omitted(), map.type());
    }

    private static Phrase withType(final Description description, final String type) {
        return new Phrase(List.of(new Phrase.Value(description), new Phrase.Value(Description.of(" (" + type + ")"))));
    }

    /**
     * Obtains the type of the value that was described.
     *
     * @param description
     *         The description.
     *
     * @return The type, or {@code null} if the description has none, such as a
     * secret.
     */
    private static @Nullable Class<?> typeOf(final Description description) {
        return switch (description) {
            case final Description.Text text -> text.type();
            case final Sequence sequence -> sequence.type();
            case final Description.Map map -> map.type();
            case final Description.Diff ignored -> String.class;
            case final Description.Null ignored -> null;
            case final Description.Secret ignored -> null;
            case final Phrase ignored -> null;
            case final ConditionName ignored -> null;
            case final Description.Negated ignored -> null;
        };
    }

    private static String nameOf(final Class<?> type) {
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
