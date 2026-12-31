package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CriterionTest {

    // -------------------------------------------------------------------------
    // atLeast
    // -------------------------------------------------------------------------

    @Test
    void givenCount_whenAtLeast_thenVerbAgreesWithCount() {
        assertEquals("at least 0 pass", Criterion.atLeast(0).expected().toString());
        assertEquals("at least 1 passes", Criterion.atLeast(1).expected().toString());
        assertEquals("at least 2 pass", Criterion.atLeast(2).expected().toString());
    }

    // -------------------------------------------------------------------------
    // moreThanHalf
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7 })
    void givenTotal_whenMoreThanHalf_thenMetOnlyByMoreThanHalf(final int total) {
        for (int trues = 0; trues <= total; trues++) {

            final Tally tally = new Tally(trues, total - trues, 0);

            assertEquals(2 * trues > total, Criterion.moreThanHalf(total).isMet().test(tally));
        }
    }

    // -------------------------------------------------------------------------
    // fewerThanHalf
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 2, 3, 4, 5, 6, 7 })
    void givenTotal_whenFewerThanHalf_thenMetOnlyByFewerThanHalf(final int total) {
        for (int trues = 0; trues <= total; trues++) {

            final Tally tally = new Tally(trues, total - trues, 0);

            assertEquals(2 * trues < total, Criterion.fewerThanHalf(total).isMet().test(tally));
        }
    }
}
