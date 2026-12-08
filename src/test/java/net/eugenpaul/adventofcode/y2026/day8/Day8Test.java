package net.eugenpaul.adventofcode.y2026.day8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day8Test {

    @Test
    void testTest2026Day8_1() {
        Day8 event = new Day8();
        assertEquals("dceacbed", event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day8/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day8_2() {
        Day8 event = new Day8();
        assertEquals("edebcaac", event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day8/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day8() {
        Day8 event = new Day8();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day8/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals("jbcdhvdfvbcdfnjb", event.getTotalScore());
        assertEquals("fdhvnjbbvfnjbcdh", event.getTotalScore2());
    }
}
