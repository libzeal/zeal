package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.BaseValue;
import org.jspecify.annotations.Nullable;

/**
 * The abstract base class for all {@link Enum} values. This base class should
 * be extended when creating values for any specialized enums.
 *
 * @param <T>
 *         The type of the enum.
 * @param <B>
 *         The type of the subclass. This type is an example of the
 *         <a href="https://stackoverflow.com/q/4173254/2403253">Curiously
 *         Recurring Template Pattern (CRTP)</a>. For more information, see
 *         {@link BaseValue}.
 *
 * @author Justin Albano
 */
public abstract class BaseEnumValue<T extends Enum<T>, B extends BaseEnumValue<T, B>>
        extends BaseValue<T, B>
        implements ComparableLike<T, B> {

    /**
     * Creates an object expression with the supplied subject. This constructor
     * uses a default name for the expression.
     *
     * @param subject
     *         The subject of the expression.
     */
    protected BaseEnumValue(final @Nullable T subject) {
        this(subject, "Enum value");
    }

    /**
     * Creates an object expression with the supplied subject and name.
     *
     * @param subject
     *         The subject of the expression.
     * @param name
     *         The name of the expression.
     */
    protected BaseEnumValue(final @Nullable T subject, final String name) {
        super(subject, name);
    }

    /**
     * Checks if the ordinal of the subject matches the supplied value.
     *
     * @param ordinal
     *         The ordinal to test the subject against.
     *
     * @return This value (fluent interface).
     */
    public B ordinalIs(final int ordinal) {
        return append(ordinalCondition(ordinal));
    }

    /**
     * Checks if the ordinal of the subject does not match the supplied value.
     *
     * @param ordinal
     *         The ordinal to test the subject against.
     *
     * @return This value (fluent interface).
     */
    public B ordinalIsNot(final int ordinal) {
        return append(
                ordinalCondition(ordinal)
                        .negated(
                                ConditionName.of("ordinalIsNot", ordinal)
                        )
        );
    }

    private Condition<T> ordinalCondition(final int ordinal) {
        return observing(Enum::ordinal)
                .passesIf(o -> o == ordinal)
                .name(ConditionName.of("ordinalIs", ordinal))
                .expectedValue(ordinal)
                .build();
    }

    /**
     * Checks if the name of the subject matches the supplied value.
     *
     * @param name
     *         The name to test the subject against.
     *
     * @return This value (fluent interface).
     */
    public B nameIs(final String name) {
        return append(nameCondition(name));
    }

    /**
     * Checks if the name of the subject does not match the supplied value.
     *
     * @param name
     *         The name to test the subject against.
     *
     * @return This value (fluent interface).
     */
    public B nameIsNot(final String name) {
        return append(
                nameCondition(name)
                        .negated(
                                ConditionName.of("nameIsNot", name)
                        )
        );
    }

    private Condition<T> nameCondition(final String name) {
        return observing(Enum::name)
                .passesIf(n -> n.equals(name))
                .name(ConditionName.of("nameIs", name))
                .expectedValue(name)
                .build();
    }

    /**
     * Checks if the name of the subject matches the supplied value, ignoring
     * case.
     *
     * @param name
     *         The name to test the subject against.
     *
     * @return This value (fluent interface).
     */
    public B caseInsensitiveNameIs(final String name) {
        return append(caseInsensitiveNameCondition(name));
    }

    /**
     * Checks if the name of the subject does not match the supplied value,
     * ignoring case.
     *
     * @param name
     *         The name to test the subject against.
     *
     * @return This value (fluent interface).
     */
    public B caseInsensitiveNameIsNot(final String name) {
        return append(
                caseInsensitiveNameCondition(name)
                        .negated(
                                ConditionName.of("caseInsensitiveNameIsNot", name)
                        )
        );
    }

    private Condition<T> caseInsensitiveNameCondition(final String name) {
        return observing(Enum::name)
                .passesIf(n -> n.equalsIgnoreCase(name))
                .name(ConditionName.of("caseInsensitiveNameIs", name))
                .expected(Statement.of("caseInsensitive[").value(name).literal("]"))
                .build();
    }
}