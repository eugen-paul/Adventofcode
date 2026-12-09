package net.eugenpaul.adventofcode.y2026.day7;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day7Test {

    @Test
    void testTest2026Day7_1() {
        Day7 event = new Day7();
        assertEquals("10185,13797", event.doPuzzle1(FileReaderHelper.readListStringFromFile("y2026/day7/test_puzzle.txt")));
    }

    // @Test
    // void testTest2026Day7_2() {
    //     Day7 event = new Day7();
    //     assertEquals(0, event.doPuzzle2(FileReaderHelper.readListStringFromFile("y2026/day7/test_puzzle.txt")));
    // }

    @Test
    void testSolution2026Day7() {
        Day7 event = new Day7();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day7/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals("10044,11358", event.getTotalScore());
        assertEquals("10292,14807", event.getTotalScore2());
    }
}