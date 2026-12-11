package net.eugenpaul.adventofcode.y2026.day11;

import static net.eugenpaul.adventofcode.helper.ConvertHelper.*;
import static net.eugenpaul.adventofcode.helper.MatrixHelper.*;
import static net.eugenpaul.adventofcode.helper.MathHelper.*;
import static net.eugenpaul.adventofcode.helper.StringConverter.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.eugenpaul.adventofcode.helper.SolutionTemplate;

public class Day11 extends SolutionTemplate {

    @Getter
    private long totalScore;
    @Getter
    private long totalScore2;

    @NoArgsConstructor
    @AllArgsConstructor
    private static class Range {
        Long from = Long.MIN_VALUE;
        Long to = Long.MAX_VALUE;

        public void add(Long v) {
            from = add(from, v);
            to = add(to, v);
        }

        private Long add(Long a, Long b) {
            if (a == Long.MIN_VALUE) {
                return Long.MIN_VALUE;
            }

            if (a == Long.MAX_VALUE) {
                return Long.MAX_VALUE;
            }

            try {
                return Math.addExact(a, b);
            } catch (ArithmeticException e) {
                if (b > 0) {
                    return Long.MAX_VALUE;
                }
                return Long.MIN_VALUE;
            }
        }

        public void sub(Long v) {
            Long s = from;
            from = sub(v, to);
            to = sub(v, s);
        }

        private Long sub(Long a, Long b) {
            if (b == Long.MAX_VALUE) {
                return Long.MAX_VALUE;
            }
            if (b == Long.MIN_VALUE) {
                return Long.MIN_VALUE;
            }

            try {
                return Math.subtractExact(a, b);
            } catch (ArithmeticException e) {
                if (b > 0) {
                    return Long.MIN_VALUE;
                }
                return Long.MAX_VALUE;
            }
        }

        public Range copy() {
            return new Range(from, to);
        }
    }

    private static class Instruction {

        private Long gt = Long.MIN_VALUE;
        private Long st = Long.MAX_VALUE;

        private boolean add;

        private Long value;

        public Long compute(Long acc) {
            if (acc <= gt || acc >= st) {
                return acc;
            }

            if (add) {
                return acc + value;
            }
            return value - acc;
        }

        public List<Range> reverse(List<Range> in) {
            List<Range> response = new LinkedList<>();

            if (gt == Long.MIN_VALUE && st == Long.MAX_VALUE) {
                for (var cur : in) {
                    if (add) {
                        cur.add(-value);
                    } else {
                        cur.sub(value);
                    }
                    response.add(cur);
                }
            }

            if (st != Long.MAX_VALUE) {
                List<Range> rangesA = getGET(in, st);

                List<Range> rangesB = in.stream().map(d -> d.copy()).toList();
                for (var rb : rangesB) {
                    if (add) {
                        rb.add(-value);
                    } else {
                        rb.sub(value);
                    }
                }

                rangesB = getST(rangesB, st);

                rangesB.addAll(rangesA);

                response = Instruction.merge(rangesB);
            }

            if (gt != Long.MIN_VALUE) {
                List<Range> rangesA = getSET(in, gt);

                List<Range> rangesB = in.stream().map(d -> d.copy()).toList();
                for (var rb : rangesB) {
                    if (add) {
                        rb.add(-value);
                    } else {
                        rb.sub(value);
                    }
                }
                rangesB = getGT(rangesB, gt);

                rangesB.addAll(rangesA);

                response = Instruction.merge(rangesB);
            }

            return response;
        }

        private static List<Range> getGT(List<Range> in, Long v) {
            List<Range> response = new LinkedList<>();

            for (var i : in) {
                if (i.to <= v) {
                    continue;
                }

                if (i.from <= v) {
                    response.add(new Range(v + 1, i.to));
                    continue;
                }

                response.add(new Range(i.from, i.to));
            }

            return response;
        }

        private static List<Range> getGET(List<Range> in, Long v) {
            List<Range> response = new LinkedList<>();

            for (var i : in) {
                if (i.to < v) {
                    continue;
                }

                if (i.from < v) {
                    response.add(new Range(v, i.to));
                    continue;
                }

                response.add(new Range(i.from, i.to));
            }

            return response;
        }

        private static List<Range> getST(List<Range> in, Long v) {
            List<Range> response = new LinkedList<>();

            for (var i : in) {
                if (i.from >= v) {
                    continue;
                }

                if (i.to >= v) {
                    response.add(new Range(i.from, v - 1));
                    continue;
                }

                response.add(new Range(i.from, i.to));
            }

            return response;
        }

        private static List<Range> getSET(List<Range> in, Long v) {
            List<Range> response = new LinkedList<>();

            for (var i : in) {
                if (i.from > v) {
                    continue;
                }

                if (i.to > v) {
                    response.add(new Range(i.from, v));
                    continue;
                }

                response.add(new Range(i.from, i.to));
            }

            return response;
        }

        public static List<Range> merge(List<Range> a) {
            if (a.isEmpty()) {
                return Collections.emptyList();
            }

            List<Range> response = new ArrayList<>();
            var aSorted = a.stream()//
                    .sorted((v1, v2) -> Long.compare(v1.from, v2.from))//
                    .toList();

            Range current = aSorted.get(0);
            for (var r : aSorted) {
                if (current.to < r.from - 1) {
                    // if (current.to < r.from) {
                    response.add(current);
                    current = r;
                } else {
                    current = new Range(current.from, Math.max(current.to, r.to));
                }
            }
            response.add(current);
            return response;
        }

        public static Instruction fromString(String in) {
            var splits = in.split(" ");
            Instruction response = new Instruction();
            response.add = splits[3].equals("+");
            if (response.add) {
                response.value = Long.parseLong(splits[4]);
            } else {
                response.value = Long.parseLong(splits[2]);
            }

            if (splits.length == 9) {
                if (splits[7].equals(">")) {
                    response.gt = Long.parseLong(splits[8]);
                } else {
                    response.st = Long.parseLong(splits[8]);
                }
            }

            return response;
        }
    }

    public static void main(String[] args) {
        Day11 puzzle = new Day11();
        puzzle.doPuzzleFromFile("y2026/day11/puzzle1.txt");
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

        List<Instruction> inst = eventData.stream()//
                .map(Instruction::fromString)//
                .toList();

        response = 2026;
        for (var i : inst) {
            response = i.compute(response);
        }

        logger.log(Level.INFO, "Solution 1 " + response);
        return response;
    }

    public long doPuzzle2(List<String> eventData) {
        long response = 0;

        List<Instruction> inst = eventData.stream()//
                .map(Instruction::fromString)//
                .toList();

        List<Range> start = new ArrayList<>();
        start.add(new Range(2026L, 2026L));

        for (int i = inst.size() - 1; i >= 0; i--) {
            var in = inst.get(i);
            start = in.reverse(start);
        }

        response = start.stream().mapToLong(d -> d.to - d.from + 1).sum();

        logger.log(Level.INFO, "Solution 2 " + response);
        return response;
    }
}
