package dev.rylex.gmaddons.client.tag;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ValueParserTest {

    @Test
    void edgesFollowCssShorthandOrder() {
        assertArrayEquals(new int[] {4, 4, 4, 4}, ValueParser.edges("4"));
        assertArrayEquals(new int[] {4, 8, 4, 8}, ValueParser.edges("4 8"));
        assertArrayEquals(new int[] {1, 2, 3, 2}, ValueParser.edges(" 1  2 3 "));
        assertArrayEquals(new int[] {1, 2, 3, 4}, ValueParser.edges("1 2 3 4"));
    }

    @Test
    void edgesRejectBadInput() {
        assertThrows(IllegalArgumentException.class, () -> ValueParser.edges(""));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.edges("4px"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.edges("-1"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.edges("1 2 3 4 5"));
    }

    @Test
    void hexColorAddsOpaqueAlphaToSixDigits() {
        assertEquals(0xFF55FFFF, ValueParser.hexColor("#55FFFF"));
        assertEquals(0x40000000, ValueParser.hexColor("#40000000"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.hexColor("#FFF"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.hexColor("#GG0000"));
    }

    @Test
    void lengthReadsPixelsAndPercentages() {
        assertEquals(new ValueParser.Length(80, false), ValueParser.length("80"));
        assertEquals(new ValueParser.Length(25, true), ValueParser.length(" 25% "));
        assertEquals(50, ValueParser.length("25%").resolve(200));
        assertEquals(80, ValueParser.length("80").resolve(200));
    }

    @Test
    void lengthRejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> ValueParser.length("80px"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.length("-5"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.length("150%"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.length(""));
    }

    @Test
    void slugMatchesGuideMeAnchors() {
        assertEquals("getting-started", ValueParser.slug("  Getting   Started "));
    }

    @Test
    void marginEdgesAcceptAuto() {
        int auto = ValueParser.AUTO;
        assertArrayEquals(new int[] {0, auto, 0, auto}, ValueParser.marginEdges("0 auto"));
        assertArrayEquals(new int[] {4, 2, 4, auto}, ValueParser.marginEdges("4 2 4 auto"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.edges("0 auto"));
    }

    @Test
    void gradientReadsDirectionAndStops() {
        assertEquals(new ValueParser.Gradient(false, List.of("#A", "#B")), ValueParser.gradient("#A #B"));
        assertEquals(
                new ValueParser.Gradient(true, List.of("#A", "#B", "#C")), ValueParser.gradient("to right #A #B #C"));
        assertEquals(new ValueParser.Gradient(false, List.of("#B", "#A")), ValueParser.gradient("to top #A #B"));
        assertEquals(new ValueParser.Gradient(true, List.of("#B", "#A")), ValueParser.gradient("to left #A #B"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.gradient("#A"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.gradient("to middle #A #B"));
    }

    @Test
    void backgroundSizeReadsKeywordsAndLengths() {
        assertEquals(
                ValueParser.SizeMode.COVER, ValueParser.backgroundSize("cover").mode());
        assertEquals(ValueParser.BackgroundSize.NATURAL, ValueParser.backgroundSize("auto"));
        ValueParser.BackgroundSize fixed = ValueParser.backgroundSize("32 50%");
        assertEquals(new ValueParser.Length(32, false), fixed.width());
        assertEquals(new ValueParser.Length(50, true), fixed.height());
        assertNull(ValueParser.backgroundSize("16").height());
        assertThrows(IllegalArgumentException.class, () -> ValueParser.backgroundSize("big"));
    }

    @Test
    void positionReadsKeywordsInEitherOrder() {
        assertArrayEquals(new float[] {0.5f, 0.5f}, ValueParser.position("center"), 0.001f);
        assertArrayEquals(new float[] {0f, 0f}, ValueParser.position("top left"), 0.001f);
        assertArrayEquals(new float[] {1f, 1f}, ValueParser.position("right bottom"), 0.001f);
        assertArrayEquals(new float[] {0.25f, 0.75f}, ValueParser.position("25% 75%"), 0.001f);
        assertArrayEquals(new float[] {0.5f, 0f}, ValueParser.position("top"), 0.001f);
        assertThrows(IllegalArgumentException.class, () -> ValueParser.position("left right"));
        assertThrows(IllegalArgumentException.class, () -> ValueParser.position("10"));
    }
}
