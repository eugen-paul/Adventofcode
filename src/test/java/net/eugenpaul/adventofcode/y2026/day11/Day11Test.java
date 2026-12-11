package net.eugenpaul.adventofcode.y2026.day11;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day11Test {

    @Test
    void testTest2026Day11_1() {
        Day11 event = new Day11();
        assertEquals(3545, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day11/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day11_2() {
        Day11 event = new Day11();
        assertEquals(40, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day11/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day11() {
        Day11 event = new Day11();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day11/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(49492139L, event.getTotalScore());
        assertEquals(190619905590320L, event.getTotalScore2());
    }
}
