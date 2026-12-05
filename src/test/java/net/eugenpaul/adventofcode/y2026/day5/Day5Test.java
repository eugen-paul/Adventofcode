package net.eugenpaul.adventofcode.y2026.day5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day5Test {

    @Test
    void testTest2026Day5_1() {
        Day5 event = new Day5();
        assertEquals(4268, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day5/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day5_2() {
        Day5 event = new Day5();
        assertEquals(35332647, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day5/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day5() {
        Day5 event = new Day5();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day5/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(25836, event.getTotalScore());
        assertEquals(38417765, event.getTotalScore2());
    }
}
