package net.eugenpaul.adventofcode.y2026.day12;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day12Test {

    @Test
    void testTest2026Day12_1() {
        Day12 event = new Day12();
        assertEquals(0, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day12/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day12_2() {
        Day12 event = new Day12();
        assertEquals(0, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day12/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day12() {
        Day12 event = new Day12();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day12/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(0, event.getTotalScore());
        //assertEquals(0, event.getTotalScore2());
    }
}
