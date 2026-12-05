package net.eugenpaul.adventofcode.y2026.day5;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

import lombok.Getter;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day5 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    private record Mem(int cnt, long number) {
    }

    private enum Func {
        APPEND, MULT, DIV, REPLACE, OCT, BKSP
    }

    private record Button(Func f, long a, long b) {
        public static Button parse(String d) {
            String dd = d.substring(1, d.length() - 1);
            if (Character.isDigit(dd.charAt(0)) && dd.length() == 1) {
                return new Button(Func.APPEND, Long.parseLong(dd), 0);
            }
            if (dd.charAt(0) == '*') {
                return new Button(Func.MULT, Long.parseLong(dd.substring(1)), 0);
            }
            if (dd.charAt(0) == '/') {
                return new Button(Func.DIV, Long.parseLong(dd.substring(1)), 0);
            }
            if (dd.charAt(1) == '-') {
                return new Button(Func.REPLACE, Long.parseLong(dd.substring(0, 1)), Long.parseLong(dd.substring(3, 4)));
            }
            if (dd.charAt(0) == 'o') {
                return new Button(Func.OCT, 0, 0);
            }
            if (dd.charAt(0) == 'b') {
                return new Button(Func.BKSP, 0, 0);
            }
            throw new IllegalArgumentException("OMG");
        }
    }

    public static void main(String[] args) {
        Day5 puzzle = new Day5();
        puzzle.doPuzzleFromFile("y2026/day5/puzzle1.txt");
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

        List<Button> buttons = new LinkedList<>();
        for (var ed : eventData.get(0).split(" ")) {
            buttons.add(Button.parse(ed));
        }

        Set<Mem> m = new HashSet<>();
        step(m, 3, 0, buttons);
        response = m.stream().map(d -> d.number).distinct().reduce(0L, (a, b) -> a + b);

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    private void step(Set<Mem> m, int step, long num, List<Button> buttons) {
        Mem mm = new Mem(step, num);
        if (m.contains(mm)) {
            return;
        }
        m.add(mm);

        if (step == 0) {
            return;
        }

        var next = getNext(num, buttons);
        for (var n : next) {
            step(m, step - 1, n, buttons);
        }
    }

    private Set<Long> getNext(long cur, List<Button> buttons) {
        Set<Long> resp = new HashSet<>();
        for (var b : buttons) {
            long v = switch (b.f) {
            case APPEND -> cur * 10 + b.a;
            case MULT -> cur * b.a;
            case DIV -> cur / b.a;
            case REPLACE -> {
                var tt = Long.toString(cur);
                yield Long.parseLong(tt.replace("" + b.a, "" + b.b));
            }
            case OCT -> Long.parseLong(Long.toOctalString(cur));
            case BKSP -> cur / 10;
            };
            resp.add(v);
        }
        return resp;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        List<Button> buttons = new LinkedList<>();
        for (var ed : eventData.get(0).split(" ")) {
            buttons.add(Button.parse(ed));
        }

        Set<Mem> m = new HashSet<>();
        step2(m, 0, 0, buttons);
        response = m.stream().map(d -> d.number).distinct().reduce(0L, (a, b) -> a + b);

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }

    private void step2(Set<Mem> m, int step, long num, List<Button> buttons) {
        Mem mm = new Mem(step, num);
        if (m.contains(mm)) {
            return;
        }

        if (num > 9999) {
            return;
        }

        if (step > 30) {
            return;
        }

        m.add(mm);

        var next = getNext(num, buttons);
        for (var n : next) {
            step2(m, step + 1, n, buttons);
        }
    }

}
