package net.eugenpaul.adventofcode.y2026.day12;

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
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.Direction;
import net.eugenpaul.adventofcode.helper.SimplePos;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day12 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    private record WayPoint(SimplePos pos, long cost) {
    }

    private record H(int recursionsLeft, String roomName, Direction fromDir, Direction toDir) {
    }

    private static class Room {
        private String name;
        private Map<SimplePos, String> recursive = new HashMap<>();
        private Set<SimplePos> mundane = new HashSet<>();
        private int size;
        private Map<String, Long> waysCosts;
    }

    public static void main(String[] args) {
        Day12 puzzle = new Day12();
        puzzle.doPuzzleFromFile("y2026/day12/puzzle1.txt");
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
        int size = 0;

        Map<String, Room> rooms = new TreeMap<>();
        Room cur = new Room();
        int state = 0;
        int y = 0;
        for (var d : eventData) {
            if (d.isBlank()) {
                state++;
                y = 0;
                if (state == 4) {
                    size = cur.size;
                    cur.waysCosts = getWaysCosts(cur.mundane, cur.size);
                    rooms.put(cur.name, cur);
                    cur = new Room();
                    state = 0;
                }
                continue;
            }
            if (d.startsWith("Room")) {
                cur.name = d.split("\"")[1];
            }

            if (state == 1) {
                cur.size = d.length();
                for (int x = 0; x < d.length(); x++) {
                    cur.recursive.put(new SimplePos(x, y), d.charAt(x) + "");
                }
                y++;
            }
            if (state == 2) {
                for (int x = 0; x < d.length(); x++) {
                    if (d.charAt(x) == '#') {
                        cur.mundane.add(new SimplePos(x, y));
                    }
                }
                y++;
            }
        }
        cur.waysCosts = getWaysCosts(cur.mundane, cur.size);
        rooms.put(cur.name, cur);

        hh.clear();

        response = getCost(9, "T", Direction.W, Direction.E, size, rooms) - 1;

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private Map<H, Long> hh = new HashMap<>();

    private Long getCost(int recursionsLeft, String roomName, Direction fromDir, Direction toDir, int size, Map<String, Room> rooms) {
        var hash = new H(recursionsLeft, roomName, fromDir, toDir);

        var vv = hh.get(hash);
        if (vv != null) {
            return vv;
        }

        if (recursionsLeft == 0) {
            var r = rooms.get(roomName);
            var key = fromDir.toString() + toDir.toString();
            var val = r.waysCosts.getOrDefault(key, Long.MAX_VALUE);
            return val;
        }

        Room curRoom = rooms.get(roomName);

        var startPosition = switch (fromDir) {
        case W -> new SimplePos(0, size);
        case N -> new SimplePos(size, 0);
        case E -> new SimplePos(size * 2, size);
        case S -> new SimplePos(size, size * 2);
        };

        var endPosition = switch (toDir) {
        case W -> new SimplePos(0, size);
        case N -> new SimplePos(size, 0);
        case E -> new SimplePos(size * 2, size);
        case S -> new SimplePos(size, size * 2);
        };

        Set<SimplePos> seen = new HashSet<>();
        PriorityQueue<WayPoint> toChech = new PriorityQueue<>((a, b) -> Long.compare(a.cost, b.cost));
        toChech.add(new WayPoint(startPosition, 0));

        Long cost = Long.MAX_VALUE;
        while (!toChech.isEmpty()) {
            var cur = toChech.poll();
            if (seen.contains(cur.pos)) {
                continue;
            }
            seen.add(cur.pos);

            if (cur.pos.equals(endPosition)) {
                cost = cur.cost;
                break;
            }

            for (var dirFirstStep : Direction.values()) {
                if (cur.pos.getY() % 2 == 0 && dirFirstStep != Direction.N && dirFirstStep != Direction.S) {
                    continue;
                }
                if (cur.pos.getX() % 2 == 0 && dirFirstStep != Direction.W && dirFirstStep != Direction.E) {
                    continue;
                }

                var nb = cur.pos.moveNew(dirFirstStep);
                if (nb.getX() < 0 || nb.getX() >= size * 2 + 1 || nb.getY() < 0 || nb.getY() >= size * 2 + 1) {
                    continue;
                }
                var nbPosOnMap = new SimplePos(nb.getX() / 2, nb.getY() / 2);

                List<Direction> dirAllSecondSteps = new ArrayList<>();
                dirAllSecondSteps.add(dirFirstStep);
                switch (dirFirstStep) {
                case W, E:
                    dirAllSecondSteps.add(Direction.N);
                    dirAllSecondSteps.add(Direction.S);
                    break;
                case N, S:
                    dirAllSecondSteps.add(Direction.W);
                    dirAllSecondSteps.add(Direction.E);
                    break;
                default:
                    break;
                }

                for (var dirSecondStep : dirAllSecondSteps) {
                    Long nbCost = getCost(//
                            recursionsLeft - 1, //
                            curRoom.recursive.get(nbPosOnMap), //
                            dirFirstStep.reverse(), //
                            dirSecondStep, //
                            size, //
                            rooms //
                    );

                    if (nbCost != Long.MAX_VALUE) {
                        var wp = new WayPoint(nb.moveNew(dirSecondStep), cur.cost + nbCost);
                        toChech.add(wp);
                    }
                }
            }
        }

        hh.put(hash, cost);

        return cost;
    }

    private Map<String, Long> getWaysCosts(Set<SimplePos> m, int size) {

        Map<String, Long> response = new TreeMap<>();

        for (Direction from : Direction.values()) {
            for (Direction to : Direction.values()) {
                if (from == to) {
                    continue;
                }

                var start = switch (from) {
                case W -> new SimplePos(0, size / 2);
                case N -> new SimplePos(size / 2, 0);
                case E -> new SimplePos(size - 1, size / 2);
                case S -> new SimplePos(size / 2, size - 1);
                };

                var end = switch (to) {
                case W -> new SimplePos(0, size / 2);
                case N -> new SimplePos(size / 2, 0);
                case E -> new SimplePos(size - 1, size / 2);
                case S -> new SimplePos(size / 2, size - 1);
                };

                Set<SimplePos> seen = new HashSet<>();
                List<WayPoint> toChech = new LinkedList<>();
                toChech.add(new WayPoint(start, 0));

                Long cost = null;

                while (!toChech.isEmpty()) {
                    var cur = toChech.removeFirst();
                    if (seen.contains(cur.pos)) {
                        continue;
                    }
                    seen.add(cur.pos);

                    if (cur.pos.equals(end)) {
                        cost = cur.cost;
                        break;
                    }

                    for (var nb : cur.pos.getNeighbors(false)) {
                        if (nb.getX() < 0 || nb.getX() >= size || nb.getY() < 0 || nb.getY() >= size) {
                            continue;
                        }

                        if (m.contains(nb)) {
                            continue;
                        }

                        var nextWay = new WayPoint(nb, cur.cost + 1);
                        toChech.add(nextWay);
                    }
                }

                if (cost != null) {
                    response.put(from.toString() + to.toString(), cost + 1);
                }
            }
        }

        return response;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

}
