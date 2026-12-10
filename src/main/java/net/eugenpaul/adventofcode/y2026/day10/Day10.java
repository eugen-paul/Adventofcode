package net.eugenpaul.adventofcode.y2026.day10;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.Direction;
import net.eugenpaul.adventofcode.helper.MapOfSimplePos;
import net.eugenpaul.adventofcode.helper.SimplePos;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day10 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    private static class Lab {
        Set<SimplePos> m = new HashSet<>();
        SimplePos start;
        SimplePos end;
        int row;
    }

    private static record WayPoint(SimplePos pos, int len) {
    }

    private static record WayPoint2(List<SimplePos> pos, int len) {
    }

    public static void main(String[] args) {
        Day10 puzzle = new Day10();
        puzzle.doPuzzleFromFile("y2026/day10/puzzle1.txt");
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

        List<Lab> labs = getLabs(new LinkedList<>(eventData));

        response = labs.stream().collect(//
                Collectors.toMap(//
                        d -> d.row, //
                        this::getPathLen, //
                        (a, b) -> a + b//
                ))//
                .values().stream().reduce(1L, (a, b) -> a * b);

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private long getPathLen(Lab lab) {
        HashSet<SimplePos> seen = new HashSet<>();
        List<WayPoint> toCheck = new LinkedList<>();
        toCheck.add(new WayPoint(lab.start, 0));

        SimplePos end = lab.end;
        while (!toCheck.isEmpty()) {
            var cur = toCheck.removeFirst();
            if (seen.contains(cur.pos)) {
                continue;
            }
            seen.add(cur.pos);
            if (cur.pos.equals(end)) {
                return cur.len;
            }

            for (var nb : cur.pos.getNeighbors(false)) {
                if (!lab.m.contains(nb)) {
                    toCheck.add(new WayPoint(nb, cur.len + 1));
                }
            }
        }
        throw new IllegalArgumentException("OMG");
    }

    private List<Lab> getLabs(List<String> eventData) {
        List<Lab> response = new ArrayList<>();

        List<List<String>> maps = new ArrayList<>();
        List<String> cur = new ArrayList<>();
        maps.add(cur);

        while (!eventData.isEmpty()) {
            String line = eventData.removeFirst();
            if (line.isBlank()) {
                cur = new ArrayList<>();
                maps.add(cur);
            } else {
                cur.add(line);
            }
        }

        int lId = 0;
        for (var mm : maps) {
            int len = -1;
            for (int i = 1; i < mm.get(0).length(); i++) {
                boolean ok = true;
                for (int y = 0; y < mm.size(); y++) {
                    if (mm.get(y).charAt(i) != '#') {
                        ok = false;
                        break;
                    }
                }
                if (ok) {
                    len = i;
                    break;
                }
            }

            for (int cnt = 0; cnt < mm.get(0).length() / len; cnt++) {
                Lab ll = new Lab();
                ll.row = lId;
                response.add(ll);

                for (int x = 0; x <= len; x++) {
                    for (int y = 0; y < mm.size(); y++) {
                        var curChar = mm.get(y).charAt(x + cnt * len);
                        if (curChar == '@') {
                            ll.start = new SimplePos(x, y);
                        } else if (curChar == 'S') {
                            ll.end = new SimplePos(x, y);
                        } else if (curChar == '#') {
                            ll.m.add(new SimplePos(x, y));
                        }
                    }
                }
            }

            lId++;
        }

        return response;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        List<Lab> labs = getLabs(new LinkedList<>(eventData));

        response = labs.stream()//
                .collect(//
                        Collectors.toMap(//
                                d -> d.row, //
                                d -> List.of(d), //
                                (a, b) -> Stream.concat(a.stream(), b.stream()).toList() //
                        )) //
                .values() //
                .stream() //
                .map(d -> getPathLen2(d)) //
                .reduce(1L, (a, b) -> a * b);

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private long rec(List<Lab> lab, List<SimplePos> pos, List<SimplePos> end, int cur, List<String> curPath) {
        if (cur > 27) {
            return 1000;
        }

        if (pos.equals(end)) {
            return cur;
        }

        long response = 1000;

        for (var d : Direction.values()) {
            List<SimplePos> next = new ArrayList<>(lab.size());
            boolean ok = false;
            for (int i = 0; i < lab.size(); i++) {
                Lab l = lab.get(i);
                var nextPos = pos.get(i).moveNew(d);
                if (!l.m.contains(nextPos)) {
                    next.add(nextPos);
                    ok = true;
                } else {
                    next.add(pos.get(i).copy());
                }
            }
            if (ok) {
                curPath.add(d.toString());
                response = Math.min(response, rec(lab, next, end, cur + 1, curPath));
                curPath.removeLast();
            }
        }

        return 1000;
    }

    private long getPathLen2(List<Lab> lab) {
        if (lab.get(0).row == 1) {
            List<SimplePos> pos = new ArrayList<>();
            for (int i = 0; i < lab.size(); i++) {
                pos.add(new SimplePos(1, 1));
            }
            long rr = rec(lab, pos, lab.stream().map(d -> d.end.copy()).toList(), 0, new LinkedList<>());
            System.out.println(rr);
            return rr;
        }
        // HashSet<String> seen = new HashSet<>();
        Map<String, Integer> seenMap = new HashMap<>();
        List<WayPoint2> toCheck = new LinkedList<>();
        var nextWp = new WayPoint2(lab.stream().map(d -> d.start.copy()).toList(), 0);
        toCheck.add(nextWp);
        List<SimplePos> end = lab.stream().map(d -> d.end.copy()).toList();

        // HashSet<String> seen2 = new HashSet<>();
        Map<String, Integer> seenMap2 = new HashMap<>();
        List<WayPoint2> toCheck2 = new LinkedList<>();
        var nextWp2 = new WayPoint2(lab.stream().map(d -> d.end.copy()).toList(), 0);
        toCheck2.add(nextWp2);
        List<SimplePos> end2 = lab.stream().map(d -> d.start.copy()).toList();

        while (!toCheck.isEmpty()/* || !toCheck2.isEmpty() */) {
            var cur = toCheck.removeFirst();
            String h = cur.pos.stream().map(d -> (d.getX() * 50 + d.getY()) + " ").reduce("", (a, b) -> a + b);

            // if (seenMap2.containsKey(h)) {
            // var ll = seenMap2.get(h);
            // System.out.println("1 -> " + (ll + cur.len));
            // return ll + cur.len;
            // }

            if (!seenMap.containsKey(h)) {
                // seen.add(h);
                seenMap.put(h, cur.len);
                if (cur.pos.equals(end)) {
                    System.out.println(cur.len);
                    return cur.len;
                }

                for (Direction d : Direction.values()) {
                    List<SimplePos> allNext = new ArrayList<>();
                    boolean bewegung = false;
                    for (int id = 0; id < lab.size(); id++) {
                        Lab curLab = lab.get(id);
                        SimplePos curPos = cur.pos.get(id);
                        SimplePos nextPos = curPos.moveNew(d);
                        if (curLab.m.contains(nextPos)) {
                            nextPos = curPos;
                        } else {
                            bewegung = true;
                        }
                        allNext.add(nextPos);
                    }
                    if (bewegung) {
                        toCheck.add(new WayPoint2(allNext, cur.len + 1));
                    }
                }
            }

            // if(toCheck2.isEmpty()){
            // continue;
            // }
            // var cur2 = toCheck2.removeFirst();
            // if(cur2.len > 2){
            // toCheck2.clear();
            // continue;
            // }
            // String h2 = cur2.pos.stream().map(d -> d.getX() + "," + d.getY() + " ").reduce("", (a, b) -> a + b);
            // if (seenMap.containsKey(h2)) {
            // var ll = seenMap.get(h2);
            // System.out.println("2 -> " + (ll + cur2.len));
            // return ll + cur2.len;
            // }

            // if (!seenMap2.containsKey(h2)) {
            // // seenMap2.add(h2);
            // seenMap2.put(h2, cur2.len);
            // if (cur2.pos.equals(end2)) {
            // return cur2.len;
            // }

            // for (Direction lastDir : Direction.values()) {
            // List<List<SimplePos>> allNext = new ArrayList<>();
            // boolean bewegungOk = true;
            // for (int id = 0; id < lab.size() && bewegungOk; id++) {
            // Lab curLab = lab.get(id);
            // SimplePos curPos = cur2.pos.get(id);
            // SimplePos prevPos = curPos.moveNew(lastDir.reverse());
            // SimplePos nextPos = curPos.moveNew(lastDir);

            // if(curLab.m.contains(prevPos) && !curLab.m.contains(nextPos)){
            // //nicht moegliche Bewegung, da ich nicht auf next bin und prev nicht auf der map ist
            // bewegungOk = false;
            // break;
            // }

            // if (curLab.m.contains(prevPos)) {
            // // letzte Bewegung hat nicht stattgefunden, weil prev ist nicht auf der Map
            // allNext.add(List.of(curPos));
            // } else if (!curLab.m.contains(nextPos)) {
            // // letzte Bewegung hat stattgefunden, sonst waere ich auf nextPos
            // allNext.add(List.of(prevPos));
            // } else {
            // // beim letzten Zug war ich entweder auf cur oder auf prev
            // allNext.add(List.of(curPos, prevPos));
            // }
            // }
            // if(bewegungOk){
            // // System.out.println("321");
            // List<List<SimplePos>> toAdd = new LinkedList<>();
            // toAdd.add(new LinkedList<>());

            // for(var np: allNext){
            // if(np.size() == 1){
            // for(var ta: toAdd){
            // ta.add(np.getFirst().copy());
            // }
            // }

            // if(np.size() == 2){
            // List<List<SimplePos>> toAddCopy = new ArrayList<>();
            // for(var ta: toAdd){
            // toAddCopy.add(new LinkedList<>(ta));
            // }

            // for(var ta: toAdd){
            // ta.add(np.getFirst().copy());
            // }
            // for(var ta: toAddCopy){
            // ta.add(np.get(1).copy());
            // }

            // toAdd.addAll(toAddCopy);
            // }
            // }
            // for(var ta: toAdd){
            // String hn = ta.stream().map(d -> d.getX() + "," + d.getY() + " ").reduce("", (a, b) -> a + b);
            // if(!seenMap2.containsKey(hn)){
            // toCheck2.add(new WayPoint2(ta, cur2.len + 1));
            // }
            // }
            // }
            // // System.out.println("123");
            // // toCheck2.add(new WayPoint2(allNext, cur2.len + 1));
            // }
            // }

        }
        throw new IllegalArgumentException("OMG");
    }

    private long getPathLen2a(List<Lab> lab) {
        HashSet<String> seen = new HashSet<>();
        List<WayPoint2> toCheck = new LinkedList<>();

        var nextWp = new WayPoint2(lab.stream().map(d -> d.start.copy()).toList(), 0);
        toCheck.add(nextWp);

        List<SimplePos> end = lab.stream().map(d -> d.end.copy()).toList();

        while (!toCheck.isEmpty()) {
            var cur = toCheck.removeFirst();
            String h = cur.pos.stream().map(d -> d.getX() + "," + d.getY() + " ").reduce("", (a, b) -> a + b);
            if (seen.contains(h)) {
                continue;
            }

            seen.add(h);
            if (cur.pos.equals(end)) {
                return cur.len;
            }

            for (Direction d : Direction.values()) {
                List<SimplePos> allNext = new ArrayList<>();
                for (int id = 0; id < lab.size(); id++) {
                    Lab curLab = lab.get(id);
                    SimplePos curPos = cur.pos.get(id);
                    SimplePos nextPos = curPos.moveNew(d);
                    if (curLab.m.contains(nextPos)) {
                        nextPos = curPos;
                    }
                    allNext.add(nextPos);
                }

                String hNext = allNext.stream().map(p -> p.getX() + "," + p.getY() + " ").reduce("", (a, b) -> a + b);
                if (seen.contains(hNext)) {
                    continue;
                }

                toCheck.add(new WayPoint2(allNext, cur.len + 1));
            }

        }
        throw new IllegalArgumentException("OMG");
    }

}
