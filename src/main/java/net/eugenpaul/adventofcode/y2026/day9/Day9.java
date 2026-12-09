package net.eugenpaul.adventofcode.y2026.day9;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.MapOfSimplePos;
import net.eugenpaul.adventofcode.helper.SimplePos;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;
import net.eugenpaul.adventofcode.helper.UnionSetsByRank;

public class Day9 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    public static void main(String[] args) {
        Day9 puzzle = new Day9();
        puzzle.doPuzzleFromFile("y2026/day9/puzzle1.txt");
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

        char[][] mm = toCharArray(eventData);

        while (step(mm)) {
            // for (int y = 0; y < mm.length; y++) {
            // for (int x = 0; x < mm[0].length; x++) {
            // System.out.print("" + mm[y][x]);
            // }
            // System.out.println("");
            // }
            // System.out.println("---------------------------------------");
        }
        // for (int y = 0; y < mm.length; y++) {
        // for (int x = 0; x < mm[0].length; x++) {
        // System.out.print("" + mm[y][x]);
        // }
        // System.out.println("");
        // }
        // System.out.println("---------------------------------------");

        response = getCost(mm);

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private long getCost(char[][] mm) {
        long response = 0;
        for (int y = 0; y < mm.length; y++) {
            for (int x = 0; x < mm[0].length; x++) {
                long factor = 1 + 1000 * x + y;

                long add = switch (mm[y][x]) {
                case '|' -> factor * 2;
                case '-' -> factor * 3;
                case 'F' -> factor * 5;
                case '7' -> factor * 7;
                case 'L' -> factor * 11;
                case 'J' -> factor * 13;
                default -> 0;
                };

                response += add;
            }
        }
        return response;
    }

    private boolean step(char[][] mm) {
        boolean stepDone = false;
        for (int y = 0; y < mm.length; y++) {
            for (int x = 0; x < mm[0].length; x++) {
                if (mm[y][x] != '.') {
                    continue;
                }

                boolean mTop = mustTop(mm, x, y);
                boolean mRight = mustRight(mm, x, y);
                boolean mLeft = mustLeft(mm, x, y);
                boolean mBottom = mustBottom(mm, x, y);

                boolean cTop = canTop(mm, x, y);
                boolean cRight = canRight(mm, x, y);
                boolean cLeft = canLeft(mm, x, y);
                boolean cBottom = canBottom(mm, x, y);

                if (!cLeft && !cRight) {
                    mm[y][x] = '|';
                    stepDone = true;
                }
                if (mTop && mBottom) {
                    mm[y][x] = '|';
                    stepDone = true;
                }

                if (!cTop && !cBottom) {
                    mm[y][x] = '-';
                    stepDone = true;
                }
                if (mLeft && mRight) {
                    mm[y][x] = '-';
                    stepDone = true;
                }

                if (!cTop && !cLeft) {
                    mm[y][x] = 'F';
                    stepDone = true;
                }
                if (mRight && mBottom) {
                    mm[y][x] = 'F';
                    stepDone = true;
                }

                if (!cTop && !cRight) {
                    mm[y][x] = '7';
                    stepDone = true;
                }
                if (mLeft && mBottom) {
                    mm[y][x] = '7';
                    stepDone = true;
                }

                if (!cBottom && !cLeft) {
                    mm[y][x] = 'L';
                    stepDone = true;
                }
                if (mTop && mRight) {
                    mm[y][x] = 'L';
                    stepDone = true;
                }

                if (!cBottom && !cRight) {
                    mm[y][x] = 'J';
                    stepDone = true;
                }
                if (mTop && mLeft) {
                    mm[y][x] = 'J';
                    stepDone = true;
                }
            }
        }

        return stepDone;
    }

    private boolean mustTop(char[][] mm, int x, int y) {
        if (y == 0)
            return false;
        return mm[y - 1][x] == '|' || mm[y - 1][x] == 'F' || mm[y - 1][x] == '7';
    }

    private boolean canTop(char[][] mm, int x, int y) {
        if (y == 0)
            return false;
        return mm[y - 1][x] == '|' || mm[y - 1][x] == 'F' || mm[y - 1][x] == '7' || mm[y - 1][x] == '.';
    }

    private boolean mustRight(char[][] mm, int x, int y) {
        if (x == mm[0].length - 1)
            return false;
        return mm[y][x + 1] == '-' || mm[y][x + 1] == '7' || mm[y][x + 1] == 'J';
    }

    private boolean canRight(char[][] mm, int x, int y) {
        if (x == mm[0].length - 1)
            return false;
        return mm[y][x + 1] == '-' || mm[y][x + 1] == '7' || mm[y][x + 1] == 'J' || mm[y][x + 1] == '.';
    }

    private boolean mustLeft(char[][] mm, int x, int y) {
        if (x == 0)
            return false;
        return mm[y][x - 1] == '-' || mm[y][x - 1] == 'F' || mm[y][x - 1] == 'L';
    }

    private boolean canLeft(char[][] mm, int x, int y) {
        if (x == 0)
            return false;
        return mm[y][x - 1] == '-' || mm[y][x - 1] == 'F' || mm[y][x - 1] == 'L' || mm[y][x - 1] == '.';
    }

    private boolean mustBottom(char[][] mm, int x, int y) {
        if (y == mm.length - 1)
            return false;
        return mm[y + 1][x] == '|' || mm[y + 1][x] == 'J' || mm[y + 1][x] == 'L';
    }

    private boolean canBottom(char[][] mm, int x, int y) {
        if (y == mm.length - 1)
            return false;
        return mm[y + 1][x] == '|' || mm[y + 1][x] == 'J' || mm[y + 1][x] == 'L' || mm[y + 1][x] == '.';
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        char[][] mm = toCharArray(eventData);

        while (step(mm)) {
        }

        long cntObs = 0;
        for (int y = 0; y < mm.length; y++) {
            for (int x = 0; x < mm[0].length; x++) {
                if (mm[y][x] == '#') {
                    cntObs++;
                }
            }
        }

        for (int y = 0; y < mm.length; y++) {
            for (int x = 0; x < mm[0].length; x++) {
                System.out.print("" + mm[y][x]);
            }
            System.out.println("");
        }
        System.out.println("---------------------------------------");

        complete(mm, cntObs);

        response = getCost(mm);

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private boolean complete(char[][] mm, long cntObs) {
        for (int y = 0; y < mm.length; y++) {
            for (int x = 0; x < mm[0].length; x++) {
                if (mm[y][x] != '.') {
                    continue;
                }

                List<SimplePos> dots = getDots(mm, x, y);
                // System.out.println("1");
                return fillAndCheck(mm, dots, cntObs);
            }
        }

        // do Full check
        return fullCheck(mm, cntObs);
    }

    private boolean preCheck(char[][] mm, long cntObs) {
        UnionSetsByRank uf = new UnionSetsByRank(mm.length * mm[0].length);
        for (int y = 0; y < mm.length; y++) {
            for (int x = 0; x < mm[0].length; x++) {
                if (mm[y][x] == '#') {
                    continue;
                }
                int cur = x + y * mm[0].length;

                if (mm[y][x] != '.') {
                    switch (mm[y][x]) {
                    case '|':
                        uf.union(cur, cur - mm.length);
                        uf.union(cur, cur + mm.length);
                        break;
                    case '-':
                        uf.union(cur, cur - 1);
                        uf.union(cur, cur + 1);
                        break;
                    case 'F':
                        uf.union(cur, cur + 1);
                        uf.union(cur, cur + mm.length);
                        break;
                    case '7':
                        uf.union(cur, cur - 1);
                        uf.union(cur, cur + mm.length);
                        break;
                    case 'L':
                        uf.union(cur, cur + 1);
                        uf.union(cur, cur - mm.length);
                        break;
                    case 'J':
                        uf.union(cur, cur - 1);
                        uf.union(cur, cur - mm.length);
                        break;
                    default:
                        break;
                    }
                } else {
                    boolean cTop = canTop(mm, x, y);
                    boolean cRight = canRight(mm, x, y);
                    boolean cLeft = canLeft(mm, x, y);
                    boolean cBottom = canBottom(mm, x, y);

                    if (cTop)
                        uf.union(cur, cur - mm.length);
                    if (cBottom)
                        uf.union(cur, cur + mm.length);
                    if (cLeft)
                        uf.union(cur, cur - 1);
                    if (cRight)
                        uf.union(cur, cur + 1);
                }
            }
        }
        return uf.getComponents() - cntObs == 1;
    }

    private boolean fullCheck(char[][] mm, long cntObs) {
        Set<SimplePos> seen = new HashSet<>();
        List<SimplePos> toCheck = new LinkedList<>();
        toCheck.add(new SimplePos(0, 0));

        while (!toCheck.isEmpty()) {
            var cur = toCheck.removeFirst();
            if (seen.contains(cur)) {
                continue;
            }

            if (cur.getY() == -1 || cur.getY() == mm.length || cur.getX() == -1 || cur.getX() == mm[0].length) {
                continue;
            }

            seen.add(cur);
            int x = cur.getX();
            int y = cur.getY();

            switch (mm[y][x]) {
            case '-':
                toCheck.add(new SimplePos(x + 1, y));
                toCheck.add(new SimplePos(x - 1, y));
                break;
            case '|':
                toCheck.add(new SimplePos(x, y + 1));
                toCheck.add(new SimplePos(x, y - 1));
                break;
            case 'F':
                toCheck.add(new SimplePos(x + 1, y));
                toCheck.add(new SimplePos(x, y + 1));
                break;
            case '7':
                toCheck.add(new SimplePos(x - 1, y));
                toCheck.add(new SimplePos(x, y + 1));
                break;
            case 'L':
                toCheck.add(new SimplePos(x + 1, y));
                toCheck.add(new SimplePos(x, y - 1));
                break;
            case 'J':
                toCheck.add(new SimplePos(x - 1, y));
                toCheck.add(new SimplePos(x, y - 1));
                break;
            default:
                break;
            }
        }

        // for (int y = 0; y < mm.length; y++) {
        // for (int x = 0; x < mm[0].length; x++) {
        // System.out.print("" + mm[y][x]);
        // }
        // System.out.println("");
        // }
        // System.out.println("---------------------------------------");

        // MapOfSimplePos.printList(MapOfSimplePos.mapToPrintList(seen));

        // System.out.println("---------------------------------------");

        return seen.size() == mm.length * mm[0].length - cntObs;
    }

    private boolean fillAndCheck(char[][] mm, List<SimplePos> pos, long cntObs) {
        if (pos.isEmpty()) {
            return preCheck(mm, cntObs) && complete(mm, cntObs);
        }

        var p = pos.removeFirst();
        int x = p.getX();
        int y = p.getY();

        boolean mTop = mustTop(mm, x, y);
        boolean mRight = mustRight(mm, x, y);
        boolean mLeft = mustLeft(mm, x, y);
        boolean mBottom = mustBottom(mm, x, y);

        boolean cTop = canTop(mm, x, y);
        boolean cRight = canRight(mm, x, y);
        boolean cLeft = canLeft(mm, x, y);
        boolean cBottom = canBottom(mm, x, y);

        if (cTop && cBottom && !mLeft && !mRight) {
            mm[y][x] = '|';
            if (fillAndCheck(mm, pos, cntObs))
                return true;
            mm[y][x] = '.';
        }
        if (cLeft && cRight && !mTop && !mBottom) {
            mm[y][x] = '-';
            if (fillAndCheck(mm, pos, cntObs))
                return true;
            mm[y][x] = '.';
        }
        if (cRight && cBottom && !mTop && !mLeft) {
            mm[y][x] = 'F';
            if (fillAndCheck(mm, pos, cntObs))
                return true;

            mm[y][x] = '.';
        }
        if (cLeft && cBottom && !mTop && !mRight) {
            mm[y][x] = '7';
            if (fillAndCheck(mm, pos, cntObs))
                return true;

            mm[y][x] = '.';
        }
        if (cRight && cTop && !mBottom && !mLeft) {
            mm[y][x] = 'L';
            if (fillAndCheck(mm, pos, cntObs))
                return true;

            mm[y][x] = '.';
        }
        if (cLeft && cTop && !mBottom && !mRight) {
            mm[y][x] = 'J';
            if (fillAndCheck(mm, pos, cntObs))
                return true;

            mm[y][x] = '.';
        }

        pos.addFirst(p);

        return false;
    }

    private List<SimplePos> getDots(char[][] mm, int x, int y) {
        List<SimplePos> response = new ArrayList<>();
        Set<SimplePos> seen = new HashSet<>();
        List<SimplePos> toCheck = new LinkedList<>();
        toCheck.add(new SimplePos(x, y));

        while (!toCheck.isEmpty()) {
            var cur = toCheck.removeFirst();
            if (seen.contains(cur)) {
                continue;
            }
            seen.add(cur);

            if (cur.getY() == -1 || cur.getY() == mm.length || cur.getX() == -1 || cur.getX() == mm[0].length) {
                continue;
            }

            if (mm[cur.getY()][cur.getX()] == '.') {
                response.add(new SimplePos(cur.getX(), cur.getY()));
                toCheck.add(new SimplePos(cur.getX() + 1, cur.getY()));
                toCheck.add(new SimplePos(cur.getX() - 1, cur.getY()));
                toCheck.add(new SimplePos(cur.getX(), cur.getY() + 1));
                toCheck.add(new SimplePos(cur.getX(), cur.getY() - 1));
            }
        }

        return response;
    }

}
