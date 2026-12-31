package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class StatementTest {

    private static final List<Integer> MANY = IntStream.range(0, 100).boxed().toList();

    private static void assertDescribedAs(final Description expected, final Statement statement) {
        assertEquals(expected, statement.describe(Capture.FULL));
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenCreateOrAdd_thenExceptionThrown() {

        final Statement statement = Statement.of("Frodo");

        assertThrows(NullPointerException.class, () -> Statement.of((String) null));
        assertThrows(NullPointerException.class, () -> Statement.of((Description) null));
        assertThrows(NullPointerException.class, () -> statement.literal(null));
        assertThrows(NullPointerException.class, () -> statement.append(null));
    }

    // -------------------------------------------------------------------------
    // describe
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenDescribe_thenPhrase() {
        assertDescribedAs(Phrase.of("Frodo"), Statement.of("Frodo"));
    }

    @Test
    void givenSingleValue_whenDescribe_thenValueDescribedAlone() {
        assertDescribedAs(Description.of(List.of("Frodo", "Sam")), Statement.ofValue(List.of("Frodo", "Sam")));
        assertDescribedAs(Description.of(null), Statement.ofValue(null));
    }

    @Test
    void givenSingleDescription_whenDescribe_thenDescriptionUsedAsIs() {

        final Description description = Description.of(MANY);

        assertSame(description, Statement.of(description).describe(Capture.FULL));
        assertSame(description, Statement.of(description).describe(Capture.SUMMARY));
    }

    @Test
    void givenTextAndValues_whenDescribe_thenPiecesInOrder() {
        assertDescribedAs(
                Phrase.ofValue("Gollum").literal(" is not one of ").value(List.of("Frodo", "Sam")).literal(" or ").value(null),
                Statement.ofValue("Gollum").literal(" is not one of ").value(List.of("Frodo", "Sam")).literal(" or ").value(null)
        );
    }

    @Test
    void givenText_whenDescribeAgain_thenSameDescription() {

        final Statement statement = Statement.of("Frodo");

        assertEquals(Phrase.of("Frodo"), statement.describe(Capture.SUMMARY));
        assertEquals(Phrase.of("Frodo"), statement.describe(Capture.FULL));
        assertEquals(Phrase.of("Frodo").literal(" and Sam"), statement.literal(" and Sam").describe(Capture.FULL));
    }

    @Test
    void givenManyElements_whenDescribe_thenCapturedAsRequested() {

        final Statement statement = Statement.of("values = ").append(Statement.ofValue(MANY));

        assertEquals(Phrase.of("values = ").append(Description.of(MANY)), statement.describe(Capture.FULL));
        assertEquals(Phrase.of("values = ").append(Description.summaryOf(MANY)), statement.describe(Capture.SUMMARY));
    }

    @Test
    void givenValueChanged_whenDescribe_thenDescriptionCreatedBeforeIsUnchanged() {

        final List<String> hobbits = new ArrayList<>(List.of("Frodo"));
        final Statement statement = Statement.ofValue(hobbits);
        final Description before = statement.describe(Capture.FULL);

        hobbits.add("Sam");

        assertEquals("[Frodo]", before.toString());
        assertEquals("[Frodo, Sam]", statement.describe(Capture.FULL).toString());
    }

    @Test
    void givenThousandsOfPieces_whenDescribe_thenAllPiecesDescribed() {

        Statement statement = Statement.of("");

        for (int i = 0; i < 50_000; i++) {
            statement = statement.value(i);
        }

        assertEquals(50_001, ((Phrase) statement.describe(Capture.FULL)).fragments().size());
    }

    // -------------------------------------------------------------------------
    // literal
    // -------------------------------------------------------------------------

    @Test
    void givenConditionNameAtStart_whenLiteral_thenAddedAfterFragmentsOfName() {
        assertDescribedAs(
                ConditionName.of("includes", "Frodo").phrase().literal(" once"),
                Statement.of(ConditionName.of("includes", "Frodo")).literal(" once")
        );
    }

    // -------------------------------------------------------------------------
    // value
    // -------------------------------------------------------------------------

    @Test
    void givenSharedStart_whenValue_thenOriginalUnchanged() {

        final Statement start = Statement.of("Found ");
        final Statement frodo = start.value("Frodo");
        final Statement sam = start.value("Sam");

        assertDescribedAs(Phrase.of("Found "), start);
        assertDescribedAs(Phrase.of("Found ").value("Frodo"), frodo);
        assertDescribedAs(Phrase.of("Found ").value("Sam"), sam);
    }

    // -------------------------------------------------------------------------
    // append
    // -------------------------------------------------------------------------

    @Test
    void givenStatements_whenAppend_thenPiecesAddedIndividually() {
        assertDescribedAs(
                Phrase.of("Found ").value("Frodo").literal(" in ").value("the Shire"),
                Statement.of("Found ")
                        .append(Statement.ofValue("Frodo").literal(" in "))
                        .append(Statement.ofValue("the Shire"))
        );
    }

    @Test
    void givenStatementOfDescription_whenAppend_thenDescriptionUsedAsIs() {

        final Description description = Description.of(MANY);
        final Statement statement = Statement.of("values = ").append(Statement.of(description));

        assertEquals(Phrase.of("values = ").append(description), statement.describe(Capture.SUMMARY));
    }

    @Test
    void givenEmpty_whenAppend_thenNothingAdded() {
        assertDescribedAs(
                Phrase.of("Frodo").literal(" and Sam"),
                Statement.of("Frodo").append(Statement.empty()).literal(" and Sam")
        );
        assertEquals("", Statement.empty().describe(Capture.FULL).toString());
    }

    @Test
    void givenConditionNames_whenAppend_thenEveryFragmentAdded() {

        final List<ConditionName> names = List.of(
                ConditionName.of("isNotNull"),
                ConditionName.of("includes", "Frodo"),
                ConditionName.of("hasAtIndex", "Frodo", 2),
                new ConditionName("isAnyOf", List.of(Description.of(1), Description.of(2), Description.of(3)))
        );

        for (final ConditionName name : names) {
            assertDescribedAs(
                    Phrase.of("Checked ").append(name).literal(" once"),
                    Statement.of("Checked ").append(Statement.of(name)).literal(" once")
            );
        }
    }

    @Test
    void givenNestedPhrases_whenAppend_thenFragmentsAddedInOrder() {

        final Phrase nested = Phrase.of("Frodo has ").value(1).literal(" ring");
        final ConditionName name = ConditionName.of("hasAtIndex", "Frodo", 2);

        assertDescribedAs(
                Phrase.of("Since ").append(nested).literal(", ").append(name).value("Sam"),
                Statement.of("Since ")
                        .append(Statement.of(nested))
                        .literal(", ")
                        .append(Statement.of(name))
                        .value("Sam")
        );
    }
}
