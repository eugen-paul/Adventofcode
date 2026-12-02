package net.eugenpaul.adventofcode.y2026.day2;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;
import net.eugenpaul.adventofcode.helper.StringConverter;

public class Day2 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    public static void main(String[] args) {
        Day2 puzzle = new Day2();
        puzzle.doPuzzleFromFile("y2026/day2/puzzle1.txt");
    }

    @Override
    public boolean doEvent(String eventData) {
        return doEvent(List.of(eventData));
    }

    @Override
    public boolean doEvent(List<String> eventData) {
        totalScore = doPuzzle1(eventData);
        totalScore2 = doPuzzle2(eventData);
        return true;
    }

    public long doPuzzle1(List<String> eventData) {
        long response = 0;

        int pos = 0;
        char[] road = "roygbv".toCharArray();
        char cur = road[pos];

        for (char c : eventData.get(0).toCharArray()) {
            do {
                pos = (pos + 1) % 6;
                cur = road[pos];
                response++;
            } while (cur != c);
        }

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        var newRoad = StringConverter.toCharStream(eventData.get(0))//
                .sorted((a, b) -> {
                    return "oygbvr".indexOf(b) - "oygbvr".indexOf(a);
                })//
                .toList();

        int pos = 0;
        char[] road = "roygbv".toCharArray();
        char cur = road[pos];

        for (char c : newRoad) {
            do {
                pos = (pos + 1) % 6;
                cur = road[pos];
                response++;
            } while (cur != c);
        }

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

}
