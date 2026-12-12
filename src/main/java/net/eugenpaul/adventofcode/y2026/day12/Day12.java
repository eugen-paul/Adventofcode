package net.eugenpaul.adventofcode.y2026.day12;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.Direction;
import net.eugenpaul.adventofcode.helper.MapOfSimplePos;
import net.eugenpaul.adventofcode.helper.SimplePos;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day12 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    private record WayPoint(SimplePos pos, long cost) {
    }

    private record WayPointPart2(SimplePos pos, Direction fromDir, long cost) {
    }

    private record WayPointHash(SimplePos pos, Direction fromDir) {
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

        // MapOfSimplePos.printList(MapOfSimplePos.mapToPrintList(rooms.get("T").mundane));
        // System.out.println("------------------------------");
        // MapOfSimplePos.printList(MapOfSimplePos.mapToPrintList(rooms.get("t").mundane));
        // System.out.println("------------------------------");
        // MapOfSimplePos.printList(MapOfSimplePos.mapToPrintList(rooms.get("9").mundane));
        // System.out.println("------------------------------");
        // MapOfSimplePos.printList(MapOfSimplePos.mapToPrintList(rooms.get("2").mundane));

        // for (var r : rooms.entrySet()) {
        // System.out.println("Room " + r.getKey());
        // for (var w : r.getValue().waysCosts.entrySet()) {
        // if (w.getKey().startsWith("E")) {
        // System.out.print(w.getKey() + " " + w.getValue() + ", ");
        // }
        // }
        // System.out.println();
        // }

        // check rooms:

        // //step 1:
        // List<String> rooms1 = rooms.keySet().stream().toList();

        hh.clear();

        response = getCost(9, "T", Direction.W, Direction.E, 5, rooms) - 1;

        // for(var r: rooms1){
        // Map<String, Long> roomCosts1 = getRoomCosts(null, size, null);
        // }

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private Map<H, Long> hh = new HashMap<>();

    // private void checkRoom(Map<String, Room> allRooms, String room, int size) {
    // Map<SimplePos, Boolean> seen = new HashMap<>();
    // for (int y = 0; y < size * 2 + 1; y++) {
    // for (int x = 0; x < size * 2 + 1; x++) {
    // seen.put(new SimplePos(x, y), false);
    // }
    // }

    // List<SimplePos> toCheck = new LinkedList<>();
    // toCheck.add(new SimplePos(0, size / 2));
    // toCheck.add(new SimplePos(size / 2, 0));
    // toCheck.add(new SimplePos(size - 1, size / 2));
    // toCheck.add(new SimplePos(size / 2, size - 1));

    // while(!toCheck.isEmpty()){
    // var cur = toCheck.removeFirst();
    // var curHash = new SimplePos(cur.getX(), cur.getY());
    // if(seen.get(curHash).){

    // }
    // }
    // }

    private Long getCost(int recursionsLeft, String roomName, Direction fromDir, Direction toDir, int size, Map<String, Room> rooms) {
        var hash = new H(recursionsLeft, roomName, fromDir, toDir);

        var vv = hh.get(hash);
        if (vv != null) {
            return vv;
        }

        if (recursionsLeft == 0) {
            var r = rooms.get(roomName);
            var key = fromDir.toString() + toDir.toString();
            return r.waysCosts.get(key);
        }

        Room curRoom = rooms.get(roomName);

        // var start = switch (fromDir) {
        // case W -> new SimplePos(0, size / 2);
        // case N -> new SimplePos(size / 2, 0);
        // case E -> new SimplePos(size - 1, size / 2);
        // case S -> new SimplePos(size / 2, size - 1);
        // };

        var startPosition = switch (fromDir) {
        case W -> new SimplePos(0, size);
        case N -> new SimplePos(size, 0);
        case E -> new SimplePos(size * 2, size);
        case S -> new SimplePos(size, size * 2);
        };

        // var end = switch (toDir) {
        // case W -> new SimplePos(0, size / 2);
        // case N -> new SimplePos(size / 2, 0);
        // case E -> new SimplePos(size - 1, size / 2);
        // case S -> new SimplePos(size / 2, size - 1);
        // };

        // var end = switch (toDir) {
        // case W -> new SimplePos(-1, size / 2);
        // case N -> new SimplePos(size / 2, -1);
        // case E -> new SimplePos(size, size / 2);
        // case S -> new SimplePos(size / 2, size);
        // };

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

                    if (nbCost != null) {
                        var wp = new WayPoint(nb.moveNew(dirSecondStep), cur.cost + nbCost);
                        toChech.add(wp);
                    }
                }

            }
        }

        if (cost == null) {
            hh.put(hash, Long.MAX_VALUE);
        } else {
            hh.put(hash, cost);
        }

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

    private Map<String, Long> getRoomCosts(Map<SimplePos, String> m, int size, Map<String, Long> wayCosts) {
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
                PriorityQueue<WayPoint> toChech = new PriorityQueue<>((a, b) -> Long.compare(a.cost, b.cost));
                toChech.add(new WayPoint(start, 0));

                Long cost = null;

                while (!toChech.isEmpty()) {
                    var cur = toChech.poll();
                    if (seen.contains(cur.pos)) {
                        continue;
                    }
                    seen.add(cur.pos);

                    if (cur.pos.equals(end)) {
                        cost = cur.cost;
                        break;
                    }

                    for (var dir : Direction.values()) {
                        var nb = cur.pos.moveNew(dir);
                        if (nb.getX() < 0 || nb.getX() >= size || nb.getY() < 0 || nb.getY() >= size) {
                            continue;
                        }

                        if (m.containsKey(nb)) {
                            continue;
                        }

                        String wayCostKey = dir.reverse().toString() + dir.toString();
                        Long stepCost = wayCosts.get(wayCostKey);
                        if (stepCost == null) {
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
