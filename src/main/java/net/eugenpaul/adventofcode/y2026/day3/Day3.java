package net.eugenpaul.adventofcode.y2026.day3;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.List;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day3 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    public static void main(String[] args) {
        Day3 puzzle = new Day3();
        puzzle.doPuzzleFromFile("y2026/day3/puzzle1.txt");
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

        for (int y = 0; y < eventData.size(); y++) {
            for (int x = 0; x < eventData.get(0).length(); x++) {
                if (eventData.get(y).charAt(x) != '#') {
                    continue;
                }
                for (int d = 1; x + d < eventData.get(0).length() && y + d < eventData.size(); d++) {
                    if (isSquare(x, y, d, eventData)) {
                        response++;
                    }
                }
            }
        }
        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private boolean isSquare(int x, int y, int d, List<String> eventData) {
        return eventData.get(y + d).charAt(x) == '#' //
                && eventData.get(y).charAt(x + d) == '#' //
                && eventData.get(y + d).charAt(x + d) == '#';
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        for (int y = 0; y < eventData.size(); y++) {
            for (int x = 0; x < eventData.get(0).length(); x++) {
                if (eventData.get(y).charAt(x) != '#') {
                    continue;
                }
                for (int d1 = 1; x + d1 < eventData.get(0).length(); d1++) {
                    for (int d2 = 0; y + d2 < eventData.size(); d2++) {
                        // try {
                            if (isSquare(x, y, d1, d2, eventData)) {
                                response++;
                            }
                        // } catch (Exception e) {
                        //     // ignore
                        // }
                    }
                }
            }
        }

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private boolean isSquare(int x, int y, int d1, int d2, List<String> eventData) {
        return y + d2 < eventData.size() && x + d1 < eventData.get(0).length() //
                && y + d2 + d1 < eventData.size() && x + d1 - d2 < eventData.get(0).length() && x + d1 - d2 >= 0//
                && y + d1 < eventData.size() && x - d2 < eventData.get(0).length() && x - d2 >= 0//

                && eventData.get(y + d2).charAt(x + d1) == '#' //
                && eventData.get(y + d2 + d1).charAt(x + d1 - d2) == '#' //
                && eventData.get(y + d1).charAt(x - d2) == '#';
    }

}
