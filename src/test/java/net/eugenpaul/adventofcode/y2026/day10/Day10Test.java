package net.eugenpaul.adventofcode.y2026.day10;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day10Test {

    @Test
    void testTest2026Day10_1() {
        Day10 event = new Day10();
        assertEquals(48384, event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day10/test_puzzle.txt")));
    }

    @Test
    void testTest2026Day10_2() {
        Day10 event = new Day10();
        assertEquals(21 * 16 * 34, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day10/test_puzzle.txt")));
    }

    @Test
    void testSolution2026Day10() {
        Day10 event = new Day10();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day10/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        // assertEquals(42378592256L, event.getTotalScore());
        // assertEquals(0, event.getTotalScore2());
    }
}
