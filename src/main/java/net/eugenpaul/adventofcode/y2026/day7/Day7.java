package net.eugenpaul.adventofcode.y2026.day7;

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
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.logging.Level;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.eugenpaul.adventofcode.helper.SimplePos;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;
import net.eugenpaul.adventofcode.helper.UnionFind;

public class Day7 extends SolutionTemplate {

    @Getter
    private String totalScore;
    @Getter
    private String totalScore2;

    private enum InstType {
        POINT, DIFF, BETWEEN, NEXT;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @EqualsAndHashCode
    private static class Instruction {
        InstType type;
        SimplePos point;
        String a;
        String b;

        public static Instruction fromString(String in) {
            if (in.startsWith("at")) {
                return new Instruction(InstType.POINT, SimplePos.fromData(in.split(" ")[1], ","), null, null);
            }

            if (in.startsWith("between")) {
                return new Instruction(InstType.BETWEEN, null, in.split(" ")[1], in.split(" ")[3]);
            }

            return new Instruction(InstType.DIFF, SimplePos.fromData(in.split(" ")[0], ","), in.split(" ")[2], null);
        }

    }

    private static class Line {
        private List<String> points = new ArrayList<>();

        private static Line fromABC(String a, String b, String c) {
            Line resp = new Line();
            resp.points.add(a);
            resp.points.add(c);
            resp.points.add(b);
            return resp;
        }

        public String last() {
            return points.getLast();
        }

        public String preLast() {
            return points.get(points.size() - 2);
        }

        public String first() {
            return points.get(0);
        }

        public String second() {
            return points.get(1);
        }

        public void addAfter(Line l) {
            points.add(l.points.getLast());
        }

        public void addPre(Line l) {
            points.add(0, l.points.get(0));
        }

    }

    public static void main(String[] args) {
        Day7 puzzle = new Day7();
        puzzle.doPuzzleFromFile("y2026/day7/puzzle1.txt");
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
        String response = "0";

        Map<String, SimplePos> mm = new HashMap<>();
        Map<String, Instruction> inst = new HashMap<>();

        for (var d : eventData) {
            var splits = d.split(" is ");
            inst.put(splits[0], Instruction.fromString(splits[1]));
        }

        var pp = getPos("SHOVEL", mm, inst);

        response = pp.getX() + "," + pp.getY();

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private SimplePos getPos(String point, Map<String, SimplePos> mm, Map<String, Instruction> inst) {
        if (mm.containsKey(point)) {
            return mm.get(point);
        }

        var i = inst.get(point);

        SimplePos p = switch (i.type) {
        case POINT -> i.point;
        case DIFF -> i.point.addNew(getPos(i.a, mm, inst));
        case BETWEEN -> {
            var a = getPos(i.a, mm, inst);
            var b = getPos(i.b, mm, inst);
            yield new SimplePos((a.getX() + b.getX()) / 2, (a.getY() + b.getY()) / 2);
        }
        default -> throw new IllegalArgumentException();
        };

        mm.put(point, p);

        return p;
    }

    public String doPuzzle2_a(List<String> eventData) {
        String response = "0";

        Map<String, List<Instruction>> inst = new TreeMap<>();

        List<Line> allSmallLines = new LinkedList<>();

        Map<String, List<String>> betweens = new HashMap<>();
        Map<String, List<String>> betweens2 = new HashMap<>();
        Map<String, Set<String>> sames = new TreeMap<>();

        for (var d : eventData) {
            var splits = d.split(" is ");
            Instruction i = Instruction.fromString(splits[1]);

            inst.computeIfAbsent(splits[0], k -> new ArrayList<>()).add(i);

            if (i.type == InstType.POINT) {
                sames.computeIfAbsent(splits[0], k -> new HashSet<>()).add(splits[0]);
            }

            if (i.type == InstType.DIFF) {
                sames.computeIfAbsent(splits[0], k -> new HashSet<>()).add(splits[0]);
                sames.computeIfAbsent(i.a, k -> new HashSet<>()).add(i.a);

                String otherK = i.a;
                String otherFrom = splits[0];

                Instruction i2 = new Instruction(//
                        InstType.DIFF, //
                        new SimplePos(i.point.getX() * -1, i.point.getY() * -1), //
                        otherFrom, //
                        null//
                );

                inst.computeIfAbsent(otherK, k -> new ArrayList<>()).add(i2);
            }

            if (i.type == InstType.BETWEEN) {
                sames.computeIfAbsent(splits[0], k -> new HashSet<>()).add(splits[0]);
                sames.computeIfAbsent(i.a, k -> new HashSet<>()).add(i.a);
                sames.computeIfAbsent(i.b, k -> new HashSet<>()).add(i.b);

                String a = i.a;
                String b = i.b;
                String c = splits[0];

                allSmallLines.add(Line.fromABC(a, b, c));
                allSmallLines.add(Line.fromABC(b, a, c));

                betweens.computeIfAbsent(c, k -> new ArrayList<>()).add(a + " " + b);

                betweens2.computeIfAbsent(a + " " + b, k -> new ArrayList<>()).add(c);
                betweens2.computeIfAbsent(b + " " + a, k -> new ArrayList<>()).add(c);

                Instruction i1 = new Instruction(InstType.NEXT, null, b, c);
                inst.compute(a, (k, v) -> {
                    if (v == null)
                        v = new ArrayList<>();
                    v.add(i1);
                    return v;
                });

                Instruction i2 = new Instruction(InstType.NEXT, null, a, c);
                inst.compute(b, (k, v) -> {
                    if (v == null)
                        v = new ArrayList<>();
                    v.add(i2);
                    return v;
                });
            }
        }

        // var pp = getPos2("X", mm, inst, new HashSet<>());

        // while (pp == null) {
        // mm.entrySet().removeIf(e -> e.getValue() == null);

        // pp = getPos2("X", mm, inst, new HashSet<>());
        // }

        // response = pp.getX() + "," + pp.getY();

        for (var bb : betweens.entrySet()) {
            // if (bb.getKey().equals("HJPBV")) {
            // System.out.println("1");
            // }
            // if (bb.getKey().equals("SDBS")) {
            // System.out.println("1");
            // }
            var v = bb.getValue();
            var a = v.get(0).split(" ")[0];
            var b = v.get(0).split(" ")[1];
            for (var tt : v) {
                var ta = tt.split(" ")[0];
                var tb = tt.split(" ")[1];

                if (a.equals(ta)) {
                    addsame(sames, b, tb);
                }

                if (a.equals(tb)) {
                    addsame(sames, b, ta);
                }

                if (b.equals(ta)) {
                    addsame(sames, a, tb);
                }

                if (b.equals(tb)) {
                    addsame(sames, a, ta);
                }
            }
        }

        for (var e : betweens2.entrySet()) {
            if (e.getValue().size() > 1) {
                addsame(sames, e.getValue().get(0), e.getValue().get(1));
            }
            if (e.getValue().size() > 2) {
                throw new IllegalArgumentException("TODO");
                // addsame(sames, e.getValue().get(0), e.getValue().get(2));
                // addsame(sames, e.getValue().get(1), e.getValue().get(2));
            }
        }

        // var tttt1 = sames.get("MFTHWK");
        // var tttt2 = sames.get("VS");
        // var tttt3 = sames.get("HRMNK");

        for (var i : inst.entrySet()) {
            // if(i.getKey().equals("BS")){
            // System.out.println(13243);
            // }
            var dd = i.getValue().stream().filter(d -> d.type == InstType.DIFF).toList();

            if (dd.size() == 2 && dd.get(0).point.equals(dd.get(1).point)) {
                addsame(sames, dd.get(0).a, dd.get(1).a);
            }

            if (dd.size() == 3) {
                if (dd.get(0).point.equals(dd.get(1).point)) {
                    addsame(sames, dd.get(0).a, dd.get(1).a);
                }
                if (dd.get(1).point.equals(dd.get(2).point)) {
                    addsame(sames, dd.get(1).a, dd.get(2).a);
                }
                if (dd.get(0).point.equals(dd.get(2).point)) {
                    addsame(sames, dd.get(0).a, dd.get(2).a);
                }
            }

            if (dd.size() > 3) {
                throw new IllegalArgumentException("TODO");
            }
        }

        for (var i : inst.entrySet()) {
            var dd = i.getValue().stream().filter(d -> d.type == InstType.DIFF).toList();

        }

        var tttt1 = sames.get("MFTHWK");
        var tttt2 = sames.get("VS");
        var tttt3 = sames.get("HRMNK");

        for (var bb : betweens.entrySet()) {
            var v = bb.getValue();
            var a = v.get(0).split(" ")[0];
            var b = v.get(0).split(" ")[1];
            if (sames.get(bb.getKey()).contains(a)) {
                System.out.println("ka");
            }
            if (sames.get(bb.getKey()).contains(b)) {
                System.out.println("kb");
            }
            if (sames.get(a).contains(b)) {
                System.out.println("ab");
            }
        }

        if (sames.containsKey("VWVF")) {
            var vv = sames.get("VWVF");
            System.out.println("1");
        }

        var pp = getP(inst, allSmallLines, sames);
        response = pp.getX() + "," + pp.getY();

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private void addsame(Map<String, Set<String>> sames, String a, String b) {
        Set<String> s = new HashSet<>();
        s.add(a);
        s.add(b);

        var al = sames.get(a);
        if (al != null) {
            s.addAll(al);
        }

        var bl = sames.get(b);
        if (bl != null) {
            s.addAll(bl);
        }

        for (var old : new HashSet<>(s)) {
            if (sames.containsKey(old)) {
                s.addAll(sames.get(old));
            }
        }

        for (var k : s) {
            sames.put(k, new HashSet<>(s));
        }
    }

    private SimplePos getP(Map<String, List<Instruction>> inst, List<Line> allSmallLines, Map<String, Set<String>> sames) {

        Map<String, SimplePos> loc = new TreeMap<>();
        for (var e : inst.entrySet()) {
            String k = e.getKey();
            List<Instruction> i = e.getValue();
            for (var in : i) {
                if (in.type == InstType.POINT) {
                    loc.put(k, in.point);
                    break;
                }
            }
        }

        List<Line> allSmallLinesV2 = new ArrayList<>();
        for (var l : allSmallLines) {
            var p0 = sames.get(l.points.get(0)).stream().sorted().findFirst().orElseThrow();
            var p1 = sames.get(l.points.get(1)).stream().sorted().findFirst().orElseThrow();
            var p2 = sames.get(l.points.get(2)).stream().sorted().findFirst().orElseThrow();

            var ll = new Line();
            ll.points.add(p0);
            ll.points.add(p1);
            ll.points.add(p2);

            allSmallLinesV2.add(ll);
        }
        allSmallLines = allSmallLinesV2;

        List<Line> lines = new ArrayList<>();
        while (!allSmallLines.isEmpty()) {
            Line cur = allSmallLines.removeFirst();

            boolean found;
            do {
                found = false;
                Line after = allSmallLines.stream().filter(l -> cur.preLast().equals(l.first()) && cur.last().equals(l.second())).findFirst().orElse(null);
                if (after != null) {
                    cur.addAfter(after);
                    allSmallLines.remove(after);
                    found = true;
                }

                Line pre = allSmallLines.stream().filter(l -> cur.first().equals(l.preLast()) && cur.second().equals(l.last())).findFirst().orElse(null);
                if (pre != null) {
                    cur.addPre(pre);
                    allSmallLines.remove(pre);
                    found = true;
                }
            } while (found);
            if (cur.points.size() > 3) {
                lines.add(cur);
            }
        }

        for (var ll : lines) {
            if (ll.points.size() != 4) {
                System.out.println("size != 4");
            }
        }

        // inst.entrySet().removeIf(e -> loc.containsKey(e.getKey()));

        // loc.remove("BBDPN");
        // loc.remove("BDB");
        // loc.remove("BDDBQ");
        // loc.remove("BFG"); //????
        // loc.remove("BFMT");
        // loc.remove("BGNNS");
        // loc.remove("BGQBCW");
        // loc.remove("BP"); //??

        for (var e : inst.entrySet()) {
            for (var iii : e.getValue()) {
                if (iii.type != InstType.DIFF) {
                    continue;
                }
                for (var iii2 : e.getValue()) {
                    if (iii2.type == InstType.BETWEEN && (iii2.a.equals(iii.a) || iii2.b.equals(iii.a))) {
                        System.out.println("OMG");
                    }
                    if (iii2.type == InstType.NEXT && (iii2.a.equals(iii.a) || iii2.b.equals(iii.a))) {
                        System.out.println("OMG");
                    }
                }
            }
        }

        while (!loc.containsKey("X")) {
            doDiff(loc, inst);
            // inst.entrySet().removeIf(e -> loc.containsKey(e.getKey()));
            doBetween(loc, inst);
            // inst.entrySet().removeIf(e -> loc.containsKey(e.getKey()));
            doNext(loc, inst);
            // inst.entrySet().removeIf(e -> loc.containsKey(e.getKey()));
            doSames(loc, sames);
            inst.entrySet().removeIf(e -> loc.containsKey(e.getKey()));
            // doLines(loc, inst, lines);
            // inst.entrySet().removeIf(e -> loc.containsKey(e.getKey()));
            // System.out.println(loc.get("PS"));
        }

        return loc.get("X");
    }

    private void doDiff(Map<String, SimplePos> loc, Map<String, List<Instruction>> inst) {
        for (var e : inst.entrySet()) {
            String k = e.getKey();
            List<Instruction> i = e.getValue();
            for (var in : i) {
                if (in.type == InstType.DIFF && loc.containsKey(in.a)) {
                    loc.put(k, loc.get(in.a).addNew(in.point));
                    break;
                }
            }
        }
    }

    private void doBetween(Map<String, SimplePos> loc, Map<String, List<Instruction>> inst) {
        for (var e : inst.entrySet()) {
            String k = e.getKey();
            List<Instruction> i = e.getValue();
            for (var in : i) {
                if (in.type == InstType.BETWEEN && loc.containsKey(in.a) && loc.containsKey(in.b)) {
                    var a = loc.get(in.a);
                    var b = loc.get(in.b);
                    loc.put(k, new SimplePos((a.getX() + b.getX()) / 2, (a.getY() + b.getY()) / 2));
                    break;
                }
            }
        }
    }

    private void doNext(Map<String, SimplePos> loc, Map<String, List<Instruction>> inst) {
        for (var e : inst.entrySet()) {
            String k = e.getKey();
            List<Instruction> i = e.getValue();
            for (var in : i) {
                if (in.type == InstType.NEXT && loc.containsKey(in.a) && loc.containsKey(in.b)) {
                    var a = loc.get(in.a);
                    var b = loc.get(in.b);
                    loc.put(k, new SimplePos(b.getX() * 2 - a.getX(), b.getY() * 2 - a.getY()));
                    break;
                }
            }
        }
    }

    private void doSames(Map<String, SimplePos> loc, Map<String, Set<String>> sames) {
        for (var e : sames.entrySet()) {
            String k = e.getKey();
            if (loc.containsKey(k)) {
                var s = e.getValue();
                for (var ee : s) {
                    loc.put(ee, loc.get(k));
                }
            }
        }
    }

    private void doLines(Map<String, SimplePos> loc, Map<String, List<Instruction>> inst, List<Line> lines) {
        for (var line : lines) {
            boolean foundFirst = loc.containsKey(line.first());
            SimplePos ff = loc.get(line.first());
            boolean foundLast = loc.containsKey(line.last());
            SimplePos ll = loc.get(line.last());

            if (foundFirst && foundLast) {
                var f = line.first();
                var l = line.last();

                var posf = loc.get(f);
                var posl = loc.get(l);

                var deltaX = (posl.getX() - posf.getX()) / 3;
                var deltaY = (posl.getY() - posf.getY()) / 3;

                loc.put(line.second(), new SimplePos(posf.getX() + deltaX, posf.getY() + deltaY));
                loc.put(line.preLast(), new SimplePos(posf.getX() + 2 * deltaX, posf.getY() + 2 * deltaY));

                lines.remove(line);
                break;
            }
        }
    }

    // private SimplePos getPos2(String point, Map<String, SimplePos> mm, Map<String, List<Instruction>> inst, Set<String> seen) {
    // if (mm.containsKey(point)) {
    // return mm.get(point);
    // }

    // if (seen.contains(point)) {
    // return null;
    // }

    // // System.out.println(point);

    // seen.add(point);

    // var i = inst.get(point);

    // SimplePos p = null;

    // for (var in : i) {
    // p = switch (in.type) {
    // case POINT -> in.point;
    // case DIFF -> {
    // var a = getPos2(in.a, mm, inst, seen);
    // if (a != null) {
    // yield in.point.addNew(getPos2(in.a, mm, inst, seen));
    // }
    // yield null;
    // }
    // case BETWEEN -> {
    // var a = getPos2(in.a, mm, inst, seen);
    // var b = getPos2(in.b, mm, inst, seen);
    // if (a != null && b != null) {
    // yield new SimplePos((a.getX() + b.getX()) / 2, (a.getY() + b.getY()) / 2);
    // }
    // yield null;
    // }
    // case NEXT -> {
    // var p1 = getPos2(in.a, mm, inst, seen);
    // var p2 = getPos2(in.b, mm, inst, seen);
    // if (p1 != null && p2 != null) {
    // var d = new SimplePos(//
    // p2.getX() - (p1.getX() - p2.getX()), //
    // p2.getY() - (p1.getY() - p2.getY()) //
    // );
    // yield d;
    // }
    // yield null;
    // }
    // };

    // if (p != null) {
    // break;
    // }
    // }

    // seen.remove(point);
    // if (p != null) {
    // mm.put(point, p);
    // }

    // return p;
    // }

    public String doPuzzle2(List<String> eventData) {

        Set<String> allPointsSet = new HashSet<>();

        Map<String, Set<Instruction>> allInstructions = new TreeMap<>();

        for (var data : eventData) {
            String point = data.split(" is ")[0];
            String pointInstr = data.split(" is ")[1];
            Instruction i = Instruction.fromString(pointInstr);
            allInstructions.computeIfAbsent(point, k -> new HashSet<>()).add(i);

            if (i.type == InstType.DIFF) {
                String otherPoint = i.a;
                String otherFrom = point;

                Instruction otherInst = new Instruction(//
                        InstType.DIFF, //
                        new SimplePos(i.point.getX() * -1, i.point.getY() * -1), //
                        otherFrom, //
                        null//
                );
                allInstructions.computeIfAbsent(otherPoint, k -> new HashSet<>()).add(otherInst);
            }

            allPointsSet.add(point);
            if (i.a != null)
                allPointsSet.add(i.a);
            if (i.b != null)
                allPointsSet.add(i.b);
        }

        UnionFind uf = new UnionFind(allPointsSet.size());
        List<String> allPoints = allPointsSet.stream().toList();

        Map<String, Set<Instruction>> allInstructionsDistinct = reduce(uf, allPoints, allInstructions);

        // for (var instEntry : allInstructionsDistinct.entrySet()) {
        // for (var inst : instEntry.getValue()) {
        // if (inst.type != InstType.BETWEEN) {
        // continue;
        // }
        // int cId = uf.find(allPoints.indexOf(instEntry.getKey()));
        // int aId = uf.find(allPoints.indexOf(inst.a));
        // int bId = uf.find(allPoints.indexOf(inst.b));

        // if(cId == aId){
        // System.out.println("CA");
        // }
        // if(aId == bId){
        // System.out.println("AB");
        // }
        // if(cId == bId){
        // System.out.println("CB");
        // }
        // }
        // }

        // System.out.println(uf.find(allPoints.indexOf("QNBVHN")));
        // System.out.println(uf.find(allPoints.indexOf("BQV")));
        // System.out.println(uf.find(allPoints.indexOf("KG")));
        // System.out.println(uf.find(allPoints.indexOf("SH")));

        // System.out.println(uf.find(allPoints.indexOf("PP")));
        // System.out.println(uf.find(allPoints.indexOf("BQV")));
        // System.out.println(uf.find(allPoints.indexOf("SD")));
        // System.out.println(uf.find(allPoints.indexOf("VFN")));
        // System.out.println(uf.find(allPoints.indexOf("QPPW")));

        Map<String, SimplePos> loc = new TreeMap<>();

        /**
         * OMG. After spending a very long time examining the output of this function, I realized that additional relationships between the points can be defined. 
         *   GWKNQQ[-] is between KHFJ[-] and KKFKMP[-] --
         *   GWKNQQ[-] is between WNG[-] and NSMTRQ[-]   |
         *   GWKNQQ[-] is between MFDRG[-] and RK[-]     |
         *   GWKNQQ[-] is between PB[-] and JK[-]        |
         *                                               |
         *   KHFJ[-] is -166,190 from HVGWP[-]  <--------+  --+
         *   KKFKMP[-] is -166,190 from BNNF[-] <--------+  --|
         *                                                    |
         *   GQTJW[-] is between BNNF[-] and HVGWP[-]  <------+
         * 
         *   If GWKNQQ lies between KHFJ and KKFKMP, 
         *   and both points are equidistant (-166,190) from HVGWP and BNNF, 
         *   and GQTJW lies between HVGWP and BNNF, 
         *   then GWKNQQ is also equidistant (-166,190) from GQTJW.
         */
        // printInst(allInstructionsDistinct, loc);

        addVerschiebung(allInstructionsDistinct);

        for (var instr : allInstructionsDistinct.entrySet()) {
            String curKey = instr.getKey();
            for (var curInst : instr.getValue()) {
                if (curInst.type == InstType.POINT) {
                    loc.put(curKey, curInst.point.copy());
                }
            }
        }

        while (!loc.containsKey("SHOVEL")) {
            doDiff2(loc, allInstructionsDistinct);
            doBetweens2(loc, allInstructionsDistinct);
        }

        var p = loc.get("SHOVEL");

        logger.log(Level.INFO, "Solution 1 " + p.getX() + "," + p.getY());

        Set<String> allXs = new HashSet<>();
        int xParent = uf.find(allPoints.indexOf("X"));
        for(int i = 0; i < allPoints.size(); i++){
            int curParent = uf.find(i);
            if(curParent == xParent){
                allXs.add(allPoints.get(i));
            }
        }

        while (loc.keySet().stream().noneMatch(k -> allXs.contains(k))) {
            doDiff2(loc, allInstructionsDistinct);
            doBetweens2(loc, allInstructionsDistinct);
            // allInstructionsDistinct.entrySet().removeIf(e -> loc.containsKey(e.getKey()));
        }

        p = loc.entrySet().stream().filter(k -> allXs.contains(k.getKey())).findAny().orElseThrow().getValue();

        logger.log(Level.INFO, "Solution 2 " + p.getX() + "," + p.getY());

        return p.getX() + "," + p.getY();
    }

    private void printInst(Map<String, Set<Instruction>> allInstructionsDistinct, Map<String, SimplePos> loc) {
        for (var instEntry : allInstructionsDistinct.entrySet()) {
            for (var inst : instEntry.getValue()) {
                switch (inst.type) {
                case POINT:
                    System.out.println(instEntry.getKey() + status(loc, instEntry.getKey()) + " is at " + inst.point.getX() + "," + inst.point.getY());
                    break;
                case DIFF:
                    System.out.println(instEntry.getKey() + status(loc, instEntry.getKey()) + " is " + inst.point.getX() + "," + inst.point.getY() + " from "
                            + inst.a + status(loc, inst.a));
                    break;
                case BETWEEN:
                    System.out.println(instEntry.getKey() + status(loc, instEntry.getKey()) + " is between " + inst.a + status(loc, inst.a) + " and " + inst.b
                            + status(loc, inst.b));
                    break;
                default:
                    break;
                }
            }
        }
    }

    private String status(Map<String, SimplePos> loc, String key) {
        return Optional.ofNullable(loc.get(key)).map(k -> "[x]").orElse("[-]");
    }

    private void addVerschiebung(Map<String, Set<Instruction>> allInstructions) {
        Map<String, String> bb = new TreeMap<>();

        for (var pointEntry : allInstructions.entrySet()) {
            for (var inst : pointEntry.getValue()) {
                if (inst.type != InstType.BETWEEN) {
                    continue;
                }
                bb.put(inst.a + " " + inst.b, pointEntry.getKey());
                bb.put(inst.b + " " + inst.a, pointEntry.getKey());
            }
        }

        Map<String, Set<Instruction>> toAdd = new HashMap<>();

        for (var pointEntry : allInstructions.entrySet()) {
            for (var inst : pointEntry.getValue()) {
                if (inst.type != InstType.BETWEEN) {
                    continue;
                }

                if (!allInstructions.containsKey(inst.a) || !allInstructions.containsKey(inst.b)) {
                    continue;
                }
                var v1 = allInstructions.get(inst.a).stream().filter(i -> i.type == InstType.DIFF).findFirst().orElse(null);
                var v2 = allInstructions.get(inst.b).stream().filter(i -> i.type == InstType.DIFF).findFirst().orElse(null);
                if (v1 == null || v2 == null || !v1.point.equals(v2.point)) {
                    continue;
                }

                if (!bb.containsKey(v1.a + " " + v2.a)) {
                    continue;
                }

                toAdd.computeIfAbsent(pointEntry.getKey(), k -> new HashSet<>())
                        .add(new Instruction(InstType.DIFF, v1.point.copy(), bb.get(v1.a + " " + v2.a), null));
                toAdd.computeIfAbsent(bb.get(v1.a + " " + v2.a), k -> new HashSet<>())
                        .add(new Instruction(InstType.DIFF, v1.point.multNew(-1), pointEntry.getKey(), null));
            }
        }

        for (var addEntry : toAdd.entrySet()) {
            for (var inst : addEntry.getValue()) {
                allInstructions.computeIfAbsent(addEntry.getKey(), k -> new HashSet<>()).add(inst);
            }
        }

        System.out.println(123);
    }

    private Map<String, Set<Instruction>> reduce(UnionFind uf, List<String> allPoints, Map<String, Set<Instruction>> allInstructions) {
        Map<String, String> bb = new TreeMap<>();

        for (var pointEntry : allInstructions.entrySet()) {
            // check betweens
            var instAsList = pointEntry.getValue().stream().toList();
            for (int i = 0; i < instAsList.size(); i++) {
                var instA = instAsList.get(i);
                if (instA.type != InstType.BETWEEN) {
                    continue;
                }
                for (int k = i + 1; k < instAsList.size(); k++) {
                    var instB = instAsList.get(k);
                    if (instB.type != InstType.BETWEEN) {
                        continue;
                    }
                    if (instA.a.equals(instB.a)) {
                        uf.union(allPoints.indexOf(instA.b), allPoints.indexOf(instB.b));
                    }
                    if (instA.a.equals(instB.b)) {
                        uf.union(allPoints.indexOf(instA.b), allPoints.indexOf(instB.a));
                    }
                    if (instA.b.equals(instB.a)) {
                        uf.union(allPoints.indexOf(instA.a), allPoints.indexOf(instB.b));
                    }
                    if (instA.b.equals(instB.b)) {
                        uf.union(allPoints.indexOf(instA.a), allPoints.indexOf(instB.a));
                    }
                }
            }

            // check betweens v2
            for (int i = 0; i < instAsList.size(); i++) {
                var instA = instAsList.get(i);
                if (instA.type != InstType.BETWEEN) {
                    continue;
                }
                String keyBB = instA.a + " " + instA.b;
                if (bb.containsKey(keyBB)) {
                    uf.union(allPoints.indexOf(pointEntry.getKey()), allPoints.indexOf(bb.get(keyBB)));
                } else {
                    bb.put(keyBB, pointEntry.getKey());
                }

                String keyBBRev = instA.b + " " + instA.a;
                if (bb.containsKey(keyBBRev)) {
                    uf.union(allPoints.indexOf(pointEntry.getKey()), allPoints.indexOf(bb.get(keyBBRev)));
                } else {
                    bb.put(keyBBRev, pointEntry.getKey());
                }
            }

            // check froms
            for (int i = 0; i < instAsList.size(); i++) {
                var instA = instAsList.get(i);
                if (instA.type != InstType.DIFF) {
                    continue;
                }
                for (int k = i + 1; k < instAsList.size(); k++) {
                    var instB = instAsList.get(k);
                    if (instB.type != InstType.DIFF) {
                        continue;
                    }
                    if (instA.point.equals(instB.point)) {
                        uf.union(allPoints.indexOf(instA.a), allPoints.indexOf(instB.a));
                    }
                }
            }
        }

        // System.out.println(uf.find(allPoints.indexOf("WVCN")));
        // System.out.println(uf.find(allPoints.indexOf("NBFWH")));
        // System.out.println(uf.find(allPoints.indexOf("KTSGJD")));

        // System.out.println(" ");
        // System.out.println(uf.find(allPoints.indexOf("BQV")));
        // System.out.println(uf.find(allPoints.indexOf("KG")));
        // System.out.println(uf.find(allPoints.indexOf("QNBVHN")));

        // System.out.println(" ");
        // System.out.println(uf.find(allPoints.indexOf("MFTHWK")));
        // System.out.println(uf.find(allPoints.indexOf("VS")));
        // System.out.println(uf.find(allPoints.indexOf("HRMNK")));

        // System.out.println(" ");
        // System.out.println(uf.find(allPoints.indexOf("DCVGV")));
        // System.out.println(uf.find(allPoints.indexOf("NJTPKW")));
        // System.out.println(uf.find(allPoints.indexOf("HRMNK")));

        Map<String, Set<Instruction>> allInstructionsDistinct = new TreeMap<>();
        for (var instr : allInstructions.entrySet()) {
            String oldKey = instr.getKey();
            String newKey = allPoints.get(uf.find(allPoints.indexOf(oldKey)));

            for (var oldInstr : instr.getValue()) {
                var newInstr = new Instruction(//
                        oldInstr.type, //
                        (oldInstr.point == null) ? null : oldInstr.point.copy(), //
                        (oldInstr.a == null) ? null : allPoints.get(uf.find(allPoints.indexOf(oldInstr.a))), //
                        (oldInstr.b == null) ? null : allPoints.get(uf.find(allPoints.indexOf(oldInstr.b))) //
                );

                // if (newInstr.type == InstType.POINT) {
                // loc.put(newKey, newInstr.point.copy());
                // }
                allInstructionsDistinct.computeIfAbsent(newKey, k -> new HashSet<>()).add(newInstr);
            }
        }

        return allInstructionsDistinct;
    }

    private void doDiff2(Map<String, SimplePos> loc, Map<String, Set<Instruction>> allInstructionsDistinct) {
        for (var e : allInstructionsDistinct.entrySet()) {
            for (var i : e.getValue()) {
                if (i.type == InstType.DIFF && loc.containsKey(i.a)) {
                    var p = loc.get(i.a);
                    loc.put(e.getKey(), p.addNew(i.point));
                }
            }
        }
    }

    private void doBetweens2(Map<String, SimplePos> loc, Map<String, Set<Instruction>> allInstructionsDistinct) {
        for (var e : allInstructionsDistinct.entrySet()) {
            for (var i : e.getValue()) {
                if (i.type != InstType.BETWEEN) {
                    continue;
                }

                var pA = loc.get(i.a);
                var pB = loc.get(i.b);
                var pC = loc.get(e.getKey());

                if (pA != null && pB != null) {
                    loc.put(//
                            e.getKey(), //
                            new SimplePos(//
                                    (pA.getX() + pB.getX()) / 2, //
                                    (pA.getY() + pB.getY()) / 2//
                            ));
                }

                if (pA != null && pC != null) {
                    SimplePos d = new SimplePos(pC.getX() - pA.getX(), pC.getY() - pA.getY());
                    loc.put(i.b, pC.addNew(d));
                }

                if (pB != null && pC != null) {
                    SimplePos d = new SimplePos(pC.getX() - pB.getX(), pC.getY() - pB.getY());
                    loc.put(i.a, pC.addNew(d));
                }
            }
        }
    }
}
