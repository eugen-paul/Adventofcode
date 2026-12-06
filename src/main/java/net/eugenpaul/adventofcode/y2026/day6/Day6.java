package net.eugenpaul.adventofcode.y2026.day6;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SimplePos;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day6 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private String totalScore2;

    private record P(int next, int len) {
    }

    public static void main(String[] args) {
        Day6 puzzle = new Day6();
        puzzle.doPuzzleFromFile("y2026/day6/puzzle1.txt");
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

        Map<Integer, Set<Integer>> mm = getMm(eventData);

        List<Integer> ecke = mm.entrySet().stream().filter(d -> d.getValue().size() == 2).map(d -> d.getKey()).toList();

        int wh = (int) Math.sqrt(mm.size());

        int dist = (wh / 2) * 2;

        for (var p : mm.keySet()) {
            if (ecke.stream().allMatch(e -> getLen(mm, e, p) == dist)) {
                response = p;
                break;
            }
        }

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private Map<Integer, Set<Integer>> getMm(List<String> eventData) {
        Map<Integer, Set<Integer>> mm = new HashMap<>();
        for (var d : eventData) {
            Integer from = Integer.parseInt(d.split("-")[0]);
            List<Integer> toList = Arrays.stream(d.split("-")[1].split(",")).map(Integer::parseInt).toList();
            for (var t : toList) {
                mm.compute(from, (k, v) -> {
                    if (v == null)
                        v = new HashSet<>();
                    v.add(t);
                    return v;
                });

                mm.compute(t, (k, v) -> {
                    if (v == null)
                        v = new HashSet<>();
                    v.add(from);
                    return v;
                });
            }
        }
        return mm;
    }

    private int getLen(Map<Integer, Set<Integer>> mm, int from, int to) {
        if (from == to) {
            return 0;
        }

        Set<Integer> seen = new HashSet<>();
        seen.add(from);

        List<P> next = new LinkedList<>();
        for (var t : mm.get(from)) {
            next.add(new P(t, 1));
        }

        while (!next.isEmpty()) {
            var n = next.removeFirst();
            if (n.next == to) {
                return n.len;
            }
            if (seen.contains(n.next)) {
                continue;
            }
            seen.add(n.next);
            for (var t : mm.get(n.next)) {
                next.add(new P(t, n.len + 1));
            }

        }

        throw new IllegalStateException("NOT FOUND!!!!");
    }

    public String doPuzzle2Test(List<String> eventData) {
        String response = "";

        Map<Integer, Set<Integer>> mm = getMm(eventData);

        var l1 = getLen(mm, 1, 7);
        var l2 = getLen(mm, 2, 7);
        var l3 = getLen(mm, 3, 7);

        Set<SimplePos> p1 = getAllPointOfDist(new SimplePos(11, 20), l1);
        Set<SimplePos> p2 = getAllPointOfDist(new SimplePos(10, 22), l2);
        Set<SimplePos> p3 = getAllPointOfDist(new SimplePos(12, 20), l3);

        p1.removeIf(p -> !p2.contains(p));
        p1.removeIf(p -> !p3.contains(p));

        response = p1.stream().findAny().map(d -> d.getX() + "," + d.getY()).orElseThrow();

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    public String doPuzzle2(List<String> eventData) {
        String response = "0";

        Map<Integer, Set<Integer>> mm = getMm(eventData);

        List<Integer> ecken = mm.entrySet().stream().filter(d -> d.getValue().size() == 2).map(d -> d.getKey()).toList();

        SimplePos eckeObenLinks = getEckeObenLinks(mm, ecken);

        Set<SimplePos> p2026 = getPosiblePos(mm, 2026);

        var l4 = getLen(mm, ecken.get(2), 2026);
        Set<SimplePos> p4 = getAllPointOfDist(eckeObenLinks, l4);

        p2026.removeIf(p -> !p4.contains(p));

        response = p2026.stream().findAny().map(d -> d.getX() + "," + d.getY()).orElseThrow();

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private SimplePos getEckeObenLinks(Map<Integer, Set<Integer>> mm, List<Integer> ecken) {
        Set<SimplePos> ecke0 = getPosiblePos(mm, ecken.get(0));
        Set<SimplePos> ecke1 = getPosiblePos(mm, ecken.get(1));
        Set<SimplePos> ecke2 = getPosiblePos(mm, ecken.get(2));
        Set<SimplePos> ecke3 = getPosiblePos(mm, ecken.get(3));

        List<Set<SimplePos>> eckenNachMinX = new LinkedList<>(List.of(ecke0, ecke1, ecke2, ecke3));
        eckenNachMinX.sort(Comparator.comparingInt(ecke -> ecke.stream().mapToInt(SimplePos::getX).min().orElseThrow()));

        Set<SimplePos> inSet1 = eckenNachMinX.get(0);
        Set<SimplePos> inSet2 = eckenNachMinX.get(1);

        int wh = (int) Math.sqrt(mm.size());

        for (var p1 : inSet1) {
            for (var p2 : inSet2) {
                if (Math.abs(p2.getY() - p1.getY()) == wh - 1 && p2.getX() == p1.getX()) {
                    return p1.getY() < p2.getY() ? p1 : p2;
                }
            }
        }

        throw new IllegalArgumentException(":/");
    }

    private Set<SimplePos> getPosiblePos(Map<Integer, Set<Integer>> mm, Integer point) {
        var distTo1 = getLen(mm, point, 1);
        var distTo2 = getLen(mm, point, 2);
        var distTo3 = getLen(mm, point, 3);

        Set<SimplePos> pointsFrom1 = getAllPointOfDist(new SimplePos(47, 30), distTo1);
        Set<SimplePos> pointsFrom2 = getAllPointOfDist(new SimplePos(29, 59), distTo2);
        Set<SimplePos> pointsFrom3 = getAllPointOfDist(new SimplePos(56, 35), distTo3);

        pointsFrom1.removeIf(p -> !pointsFrom2.contains(p));
        pointsFrom1.removeIf(p -> !pointsFrom3.contains(p));

        return pointsFrom1;
    }

    private Set<SimplePos> getAllPointOfDist(SimplePos from, int len) {
        Set<SimplePos> resposne = new HashSet<>();
        for (int i = 0; i <= len; i++) {
            resposne.add(from.addNew(new SimplePos(i, len - i)));
            resposne.add(from.addNew(new SimplePos(i, -len + i)));
            resposne.add(from.addNew(new SimplePos(-i, len - i)));
            resposne.add(from.addNew(new SimplePos(-i, -len + i)));
        }
        return resposne;
    }
}
