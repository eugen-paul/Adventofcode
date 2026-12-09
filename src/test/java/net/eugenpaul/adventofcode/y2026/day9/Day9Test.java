package net.eugenpaul.adventofcode.y2026.day9;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day9Test {

    @Test
    void testTest2026Day9_1() {
        Day9 event = new Day9();
        assertEquals(290521, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day9/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day9_2() {
        Day9 event = new Day9();
        assertEquals(662985L, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day9/test_puzzle.txt")));
        assertEquals(2663193L, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day9/test_puzzle2.txt")));
    }

    @Test
    void testSolution2026Day9() {
        Day9 event = new Day9();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day9/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(7906715229L, event.getTotalScore());
        assertEquals(8701865606L, event.getTotalScore2());
    }
}
