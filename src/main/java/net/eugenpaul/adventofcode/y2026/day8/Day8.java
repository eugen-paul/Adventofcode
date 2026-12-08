package net.eugenpaul.adventofcode.y2026.day8;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.List;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day8 extends SolutionTemplate {

    @Getter
    private String totalScore;
    @Getter
    private String totalScore2;

    public static void main(String[] args) {
        Day8 puzzle = new Day8();
        puzzle.doPuzzleFromFile("y2026/day8/puzzle1.txt");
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

    public String doPuzzle1(List<String> eventData) {
        String response = eventData.get(0).split(" ")[1];
        int start = Integer.parseInt(eventData.get(1).split(" ")[2]);
        int len = Integer.parseInt(eventData.get(2).split(" ")[2]);

        for (int i = 0; true; i++) {
            StringBuilder suffix = new StringBuilder(response.substring(i, i + i + 1));
            response = response + suffix.reverse();
            if (response.length() >= start + len) {
                break;
            }
        }

        response = response.substring(start - 1, start + len - 1);

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    public String doPuzzle2(List<String> eventData) {
        String response = "";
        String seed = eventData.get(0).split(" ")[1];
        long start = Integer.parseInt(eventData.get(1).split(" ")[2]) + 100_000_000_000_000L;
        int len = Integer.parseInt(eventData.get(2).split(" ")[2]);

        for (int i = 0; i < len; i++) {
            response += charAtPos(start + i - 1, seed.toCharArray());
        }

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private char charAtPos(long pos, char[] seed) {
        if (pos < seed.length) {
            return seed[(int) pos];
        }

        long ohneSeed = pos - seed.length;

        for (long n = 1; n < 1_000_000_000_000L; n++) {
            long s = (n + 1L) * n / 2L;
            if (s > ohneSeed) {
                long fullLen = s + seed.length;

                long posInWindow = n - (fullLen - pos);
                long prevPos = n + n - posInWindow - 1 - 1;
                return charAtPos(prevPos, seed);
            }
        }

        throw new IllegalArgumentException("OMG");
    }

}
