package net.eugenpaul.adventofcode.y2026.day1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day1Test {

    @Test
    void testTest2026Day1_1() {
        Day1 event = new Day1();
        assertEquals(186276, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day1/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day1_2() {
        Day1 event = new Day1();
        assertEquals(193050, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day1/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day1() {
        Day1 event = new Day1();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day1/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(16309368L, event.getTotalScore());
        assertEquals(60294190L, event.getTotalScore2());
    }
}
