package net.eugenpaul.adventofcode.y2026.day2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day2Test {

    @Test
    void testTest2026Day2_1() {
        Day2 event = new Day2();
        assertEquals(16, event.doPuzzle1(List.of("obbvb")));
        assertEquals(11, event.doPuzzle1(List.of("roygbv")));
        assertEquals(30, event.doPuzzle1(List.of("vbgyor")));
        assertEquals(35, event.doPuzzle1(List.of("vvvvvv")));
    }

    @Test
    void testTest2026Day2_2() {
        Day2 event = new Day2();
        assertEquals(32, event.doPuzzle2(List.of("rybryb")));
        assertEquals(33, event.doPuzzle2(List.of("vrvbvg")));
        assertEquals(55, event.doPuzzle2(List.of("groovyyoyo")));
        assertEquals(103, event.doPuzzle2(List.of("roygbvroygbvroygbv")));
    }

    @Test
    void testSolution2026Day2() {
        Day2 event = new Day2();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day2/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(3582, event.getTotalScore());
        assertEquals(5695, event.getTotalScore2());
    }
}
