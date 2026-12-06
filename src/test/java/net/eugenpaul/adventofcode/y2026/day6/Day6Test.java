package net.eugenpaul.adventofcode.y2026.day6;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day6Test {

    @Test
    void testTest2026Day6_1() {
        Day6 event = new Day6();
        assertEquals(6, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day6/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day6_2() {
        Day6 event = new Day6();
        assertEquals("12,22", event.doPuzzle2Test(FileReaderHelper.readListStringFromFile("y2026/day6/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day6() {
        Day6 event = new Day6();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day6/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(1024, event.getTotalScore());
        assertEquals("34,52", event.getTotalScore2());
    }
}
