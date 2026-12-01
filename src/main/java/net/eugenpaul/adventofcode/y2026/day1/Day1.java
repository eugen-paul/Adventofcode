package net.eugenpaul.adventofcode.y2026.day1;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day1 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    @AllArgsConstructor
    private class Cnt {
        int data;
        int cnt;
    }

    public static void main(String[] args) {
        Day1 puzzle = new Day1();
        puzzle.doPuzzleFromFile("y2025/day1/puzzle1.txt");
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

        Map<Integer, Cnt> cnt = new HashMap<>();
        for (var d : eventData) {
            Integer key = Integer.valueOf(d);
            cnt.compute(key, (k, v) -> {
                if (v == null)
                    return new Cnt(k, 1);
                return new Cnt(k, v.cnt + 1);
            });
        }

        List<Cnt> max = cnt.values().stream()//
                .sorted((a, b) -> Integer.compare(a.cnt, b.cnt))//
                .toList();

        response = max.get(max.size() - 3).data //
                 * max.get(max.size() - 2).data //
                 * max.get(max.size() - 1).data;

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        Map<Integer, Cnt> cnt = new HashMap<>();
        for (var d : eventData) {
            Integer key = Integer.valueOf(d);
            cnt.compute(key, (k, v) -> {
                if (v == null)
                    return new Cnt(k, 1);
                return new Cnt(k, v.cnt + 1);
            });
        }

        List<Cnt> max = cnt.values().stream()//
                .sorted((a, b) -> Integer.compare(a.cnt, b.cnt))//
                .toList();

        response = max.get(0).data //
                 * max.get(1).data //
                 * max.get(2).data;

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

}
