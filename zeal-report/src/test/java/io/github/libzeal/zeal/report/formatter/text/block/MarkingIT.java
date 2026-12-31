package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Colors;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarkingIT {

    private static final Symbols SYMBOLS = role -> switch (role) {
        case ADDED -> new Symbols.Pair("{", "}");
        case DECISIVE -> new Symbols.Pair("<", ">");
        case HEADING -> new Symbols.Pair("", ":");
        case CAPTION -> new Symbols.Pair("~", "~");
        default -> Symbols.Pair.NONE;
    };

    // Shows the roles of each piece of text, such as ADDED(Frodo)
    private static final Colors ROLES = (roles, text) ->
            roles.stream().map(Role::name).collect(Collectors.joining("+")) + "(" + text + ")";

    private static String marked(final Block block, final int width) {
        return block.render(new Space(width, SYMBOLS)).toString();
    }

    private static String roles(final Block block, final int width) {
        return block.render(Space.of(width)).toText(ROLES);
    }

    // -------------------------------------------------------------------------
    // Paragraphs
    // -------------------------------------------------------------------------

    @Test
    void givenRunWithRole_whenRenderWithSymbols_thenSymbolsAroundText() {
        assertEquals("Bilbo {Baggins}", marked(Paragraph.of(Run.text("Bilbo "), Run.text("Baggins").as(Role.ADDED)), 40));
    }

    @Test
    void givenNoSymbols_whenRender_thenOnlyTextShown() {
        assertEquals("Baggins", Paragraph.of(Run.text("Baggins").as(Role.ADDED)).render(Space.of(40)).toString());
    }

    @Test
    void givenGroup_whenRenderWithSymbols_thenSymbolsAroundWholeGroupOnce() {

        final Run group = Run.group(List.of(Run.text("Merry"), Run.text(" and "), Run.text("Pippin")), Role.ADDED);

        assertEquals("{Merry and Pippin}", marked(Paragraph.of(group), 40));
    }

    @Test
    void givenEmptyGroup_whenRenderWithSymbols_thenOnlySymbolsShown() {
        assertEquals("a{}b", marked(Paragraph.of(Run.text("a"), Run.group(List.of(), Role.ADDED), Run.text("b")), 40));
    }

    @Test
    void givenMultipleRoles_whenRenderWithSymbols_thenSymbolsNested() {
        assertEquals("{<Sam>}", marked(Paragraph.of(Run.text("Sam").as(Role.DECISIVE, Role.ADDED)), 40));
    }

    @Test
    void givenGroupInParagraphWithRole_whenRenderWithSymbols_thenRolesOfBothApply() {

        final Paragraph paragraph = Paragraph.of(Run.group(List.of(Run.text("Sam")), Role.ADDED)).as(Role.DECISIVE);

        assertEquals("<{Sam}>", marked(paragraph, 40));
        assertEquals("ADDED+DECISIVE(Sam)", roles(paragraph, 40));
        assertEquals(
                "DECISIVE+SYMBOL(<)ADDED+DECISIVE+SYMBOL({)ADDED+DECISIVE(Sam)ADDED+DECISIVE+SYMBOL(})DECISIVE+SYMBOL(>)",
                paragraph.render(new Space(40, SYMBOLS)).toText(ROLES)
        );
    }

    @Test
    void givenSymbols_whenRender_thenCountedInWidth() {

        final Paragraph paragraph = Paragraph.of(Run.text("Frodo "), Run.whole("Sam").as(Role.ADDED));

        assertEquals("Frodo Sam", paragraph.render(Space.of(9)).toString());
        assertEquals("Frodo\n{Sam}", marked(paragraph, 9));
    }

    @Test
    void givenTextWrapped_whenToText_thenEachLineColoredOnItsOwn() {

        final Paragraph paragraph = Paragraph.of(Run.text("Not all those who wander").as(Role.ADDED));

        assertEquals("ADDED(Not all)\nADDED(those who)\nADDED(wander)", roles(paragraph, 10));
    }

    @Test
    void givenTextCut_whenRenderWithSymbols_thenClosingSymbolAndCaptionShown() {

        final Paragraph paragraph = Paragraph.of("Not all those who wander").as(Role.ADDED).maximumLines(1);

        assertEquals("{Not all...}\n~(+17 characters)~", marked(paragraph, 12));
        assertEquals("ADDED(Not all)...\nCAPTION((+17 characters))", roles(paragraph, 10));
    }

    @Test
    void givenItems_whenRenderWithSymbols_thenEachItemMarked() {

        final Paragraph names = Paragraph.builder()
                .addAll(List.of("Merry", "Pippin"), name -> Run.item(name).as(Role.ADDED), Run.separator(", "))
                .build();

        assertEquals("{Merry}, {Pippin}", marked(names, 40));
    }

    // -------------------------------------------------------------------------
    // Lines
    // -------------------------------------------------------------------------

    @Test
    void givenLine_whenRenderWithSymbols_thenPrefixTextAndSuffixMarked() {

        final Line line = Line.of(Run.text("Frodo").as(Role.DECISIVE))
                .prefix(Run.text("a").as(Role.ADDED), Run.text(" "))
                .suffix(Run.text(" "), Run.text("b").as(Role.ADDED));

        assertEquals("{a} <Frodo> {b}", marked(line, 40));
        assertEquals("ADDED(a) DECISIVE(Frodo) ADDED(b)", roles(line, 40));
    }

    @Test
    void givenLineTooLong_whenRenderWithSymbols_thenClosingSymbolAfterEllipsis() {
        assertEquals("<The Road...>", marked(Line.of(Run.text("The Road goes ever on").as(Role.DECISIVE)), 13));
    }

    @Test
    void givenLineCutBeforeSecondRun_whenToText_thenOnlyShownTextColored() {

        final Line line = Line.of(Run.text("The Road ").as(Role.ADDED), Run.text("goes ever on").as(Role.DECISIVE));

        assertEquals("ADDED(The R)...", roles(line, 8));
    }

    @Test
    void givenShorterLine_whenRender_thenUsedOnlyIfTextDoesNotFitWithSymbols() {

        final Block line = Line.of(Run.text("Samwise").as(Role.ADDED)).orElse(Line.of("Sam"));

        assertEquals("Samwise", line.render(Space.of(7)).toString());
        assertEquals("Sam", marked(line, 8));
        assertEquals("{Samwise}", marked(line, 9));
    }

    // -------------------------------------------------------------------------
    // Composed blocks
    // -------------------------------------------------------------------------

    @Test
    void givenHeading_whenRenderWithSymbols_thenRuleAsWideAsMarkedTitle() {
        assertEquals("Hobbits:\n--------", marked(Heading.of("Hobbits").ruleBelow(Rule.matching("-")), 40));
    }

    @Test
    void givenComposedBlocks_whenToText_thenRolesFollowText() {

        final Block table = Table.dividedBy(Divider.onlyFirstLine(" : ").as(Role.LABEL))
                .row(Table.Row.of(
                        Line.of(Run.text("Who").as(Role.LABEL)),
                        Paragraph.of(Run.text("Frodo "), Run.text("Baggins").as(Role.ADDED))
                ));

        assertEquals(
                "HEADING(Ring)\n  LABEL(Who : )Frodo\n        ADDED(Baggins)",
                roles(Section.of(Blocks.indented(2, table)).heading("Ring"), 15)
        );
        assertEquals(
                "Ring:\n  Who : Frodo\n        {Baggins}",
                marked(Section.of(Blocks.indented(2, table)).heading("Ring"), 17)
        );
    }

    @Test
    void givenStack_whenRenderWithSymbols_thenOnlyMarkedTextHasThem() {

        final Block stack = Blocks.stacked()
                .add(Line.of("Frodo"))
                .add(Line.of(Run.text("Sam").as(Role.ADDED)))
                .add(Line.of("Merry"));

        assertEquals("Frodo\n{Sam}\nMerry", marked(stack, 40));
        assertEquals("Frodo\nSam\nMerry", stack.render(Space.of(40)).toString());
    }

    @Test
    void givenBesideAndBounded_whenRenderWithSymbols_thenContentMarked() {

        final Block sam = Line.of(Run.text("Samwise").as(Role.ADDED));

        assertEquals("- {Samwise}", marked(Blocks.beside(Lines.of("- "), sam), 40));
        assertEquals("{Sam...}", marked(Blocks.bounded(4, 8, sam), 40));
        assertEquals("Fixed", marked(Blocks.fixed(Lines.of("Fixed")), 40));
    }

    @Test
    void givenMinimumWiderThanMaximum_whenBounded_thenExceptionThrown() {

        final Block content = Line.of("Sam");

        assertThrows(IllegalArgumentException.class, () -> Blocks.bounded(9, 8, content));
    }

    // -------------------------------------------------------------------------
    // Roles and colors
    // -------------------------------------------------------------------------

    @Test
    void givenNeighborsWithSameRoles_whenToText_thenColoredTogether() {

        final Line line = Line.of(Run.text("Fro").as(Role.ADDED), Run.text("do").as(Role.ADDED), Run.text("!").as(Role.REMOVED));

        assertEquals("ADDED(Frodo)REMOVED(!)", roles(line, 40));
    }

    @Test
    void whenRoles_thenOrderedAsDeclaredAndUnmodifiable() {

        final Set<Role> roles = Roles.of(Role.SYMBOL, Role.HEADING, Role.ADDED);

        assertEquals(List.of(Role.HEADING, Role.ADDED, Role.SYMBOL), List.copyOf(roles));
        assertEquals(Set.of(Role.HEADING, Role.ADDED, Role.SYMBOL), roles);
        assertThrows(UnsupportedOperationException.class, () -> roles.add(Role.LABEL));
    }

    @Test
    void givenAnyKindOfSet_whenJoin_thenOrderedAsDeclaredAndUnmodifiable() {

        final Set<Role> joined = Roles.join(Set.of(Role.SYMBOL), Set.of(Role.HEADING, Role.ADDED));

        assertEquals(List.of(Role.HEADING, Role.ADDED, Role.SYMBOL), List.copyOf(joined));
        assertThrows(UnsupportedOperationException.class, () -> joined.add(Role.LABEL));
    }

    @Test
    void givenEmptySet_whenJoin_thenOtherSetReused() {

        final Set<Role> roles = Roles.of(Role.HEADING);

        assertSame(roles, Roles.join(Roles.of(), roles));
        assertSame(roles, Roles.join(roles, Roles.of()));
    }

    @Test
    void givenAnyKindOfSet_whenDividerCreated_thenRolesUsed() {

        final Divider divider = new Divider(" | ", " | ", Set.of(Role.LABEL));

        assertEquals("aLABEL( | )b", roles(Table.dividedBy(divider).row("a", Line.of("b")), 40));
        assertEquals(divider, Divider.everyLine(" | ").as(Role.LABEL));
    }

    @Test
    void givenSymbolThatMustBeEscaped_whenRenderWithSymbols_thenExceptionThrown() {

        final Symbols symbols = role -> new Symbols.Pair("\n", "");
        final Line line = Line.of(Run.text("Sam").as(Role.ADDED));

        assertThrows(IllegalArgumentException.class, () -> line.render(new Space(40, symbols)));
    }

    @Test
    void givenLambda_whenRenderWithSymbols_thenSymbolsPassedOn() {

        final Block sam = Line.of(Run.text("Samwise").as(Role.ADDED));
        final Block indented = space -> sam.render(space.narrowedBy(2)).indent(2);

        assertEquals("  {Sam...}", marked(indented, 10));
    }
}
