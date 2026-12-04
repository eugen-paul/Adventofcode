package net.eugenpaul.adventofcode.y2026.day4;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day4 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    public static void main(String[] args) {
        Day4 puzzle = new Day4();
        puzzle.doPuzzleFromFile("y2026/day4/puzzle1.txt");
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
        long response = eventData.stream().mapToInt(this::cost).sum();

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private int cost(String code) {
        for (int i = 1; i < code.length(); i++) {
            String newCode = code.substring(0, i);
            if (isOk(newCode.toCharArray(), code)) {
                return i;
            }
        }
        return code.length();
    }

    private boolean isOk(char[] newCode, String oldCode) {
        for (int i = 0; i < oldCode.length(); i++) {
            char newChar = newCode[i % newCode.length];
            char oldChar = oldCode.charAt(i);
            if (newChar == oldChar) {
                continue;
            }

            if (newChar != '?' && oldChar != '?' && newChar != oldChar) {
                return false;
            }

            if (newChar == '?' && oldChar != '?' && newChar != oldChar) {
                newCode[i % newCode.length] = oldChar;
            }
        }
        return true;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = cost(eventData.stream().reduce("", (a, b) -> a + b));

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

}
