package net.eugenpaul.adventofcode.y2026.day3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.eugenpaul.adventofcode.helper.FileReaderHelper;

class Day3Test {

    @Test
    void testTest2026Day3_1() {
        Day3 event = new Day3();
        assertEquals(1, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#...#
.....
.....
.....
#...#
""")));
        assertEquals(1, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
.#..#
.....
.....
.#..#
.....
""")));
        assertEquals(1, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
.....
.....
.##..
.##..
.....
""")));
        assertEquals(1, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#.###
.##.#
##.##
.#.#.
.##.#
""")));
        assertEquals(2, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#..#
.##.
.##.
#..#
""")));
        assertEquals(2, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#...#
.....
..#.#
.....
#.#.#
""")));
        assertEquals(2, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#...#..
.......
..#...#
.......
#...#..
.......
..#...#
""")));
        assertEquals(5, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#.#.#
.....
#.#.#
.....
#.#.#
""")));
        assertEquals(30, event.doPuzzle1(FileReaderHelper.readInputToList(
"""
#####
#####
#####
#####
#####
""")));
    }

    @Test
    void testTest2026Day3_2() {
        Day3 event = new Day3();
        assertEquals(1, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
#...#
.....
.....
.....
#...#
""")));
        assertEquals(1, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
.#...
....#
.....
#....
...#.
""")));
        assertEquals(1, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
..#..
.....
#...#
.....
..#..
""")));
        assertEquals(1, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
....#..
.......
#......
.......
......#
.......
..#....
""")));
        assertEquals(6, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
""")));
        assertEquals(6, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
""")));
        assertEquals(5, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
#.###
.##.#
##.##
.#.#.
.##.#
""")));
        assertEquals(196, event.doPuzzle2(FileReaderHelper.readInputToList(
"""
#######
#######
#######
#######
#######
#######
#######
""")));
    }

    @Test
    void testSolution2026Day3() {
        Day3 event = new Day3();

        List<String> eventData = FileReaderHelper.readListStringFromFile("y2026/Day3/puzzle1.txt");
        assertTrue(event.doPuzzleFromData(eventData));

        assertEquals(377, event.getTotalScore());
        assertEquals(1773, event.getTotalScore2());
    }
}
