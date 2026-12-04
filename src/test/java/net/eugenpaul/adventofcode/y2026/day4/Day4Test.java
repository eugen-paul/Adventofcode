package net.eugenpaul.adventofcode.y2026.day4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day4Test {

    @Test
    void testTest2026Day4_1() {
        Day4 event = new Day4();
        assertEquals(16, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day4/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day4_2() {
        Day4 event = new Day4();
        assertEquals(16, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day4/test_puzzle2.txt")));
    }

    @Test
    void testSolution2026Day4() {
        Day4 event = new Day4();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day4/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(7964, event.getTotalScore());
        assertEquals(1579, event.getTotalScore2());
    }
}
