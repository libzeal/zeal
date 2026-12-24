package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.Expression;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.test.NamedExpressions.f;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.t;

public final class Combinations {

    private Combinations() {}

    public interface CombinationTest {
        void test(List<Expression> children, int trueCount);
    }

    // Runs the test for every combination of true and false children, from no
    // children up to the supplied maximum number of children
    public static void forEachCombination(final int maximumChildren, final CombinationTest test) {

        for (int size = 0; size <= maximumChildren; size++) {
            for (int mask = 0; mask < (1 << size); mask++) {

                final List<Expression> children = new ArrayList<>();

                for (int index = 0; index < size; index++) {
                    final String name = "c" + index;
                    children.add((mask & (1 << index)) != 0 ? t(name) : f(name));
                }

                test.test(children, Integer.bitCount(mask));
            }
        }
    }
}
