import java.util.*;

public class Day11 implements IDay {

    private long runSoftware(List<String> lines, long num) {
        for(String line: lines) {
            String instruction = line;
            if (line.trim().contains(" if ")) {
                String[] split = line.split(" if ");
                instruction = split[0];
                String[] condParts = split[1].split("\\s+");
                long y = Long.parseLong(condParts[2].trim());
                if (condParts[1].equals("<") && num >= y) {
                    continue;
                }
                if (condParts[1].equals(">") && num <= y) {
                    continue;
                }
            }
            String rhs = instruction.split(" = ")[1];
            if (rhs.startsWith("acc +")) {
                long x = Long.parseLong(rhs.replace("acc + ", "").trim());
                num += x;
            } else if (rhs.endsWith("- acc")) {
                long x = Long.parseLong(rhs.replace(" - acc", "").trim());
                num = x - num;
            }

        }
        return num;
    }

    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);
        return runSoftware(lines, 2026L) + "";
    }

    private class Interval {
        private final long start, end;

        public Interval(long inStart, long inEnd) {
            start = inStart; 
            end = inEnd;
        }

        public boolean isEmpty() {
            return start >= end;
        }

        public long size() {
            return Math.max(0L, end - start);
        }

        public Interval intersect(long minInc, long maxExc) {
            return new Interval(Math.max(start, minInc), Math.min(end, maxExc));
        }

        public long getStart() {
            return start;
        }

        public long getEnd() {
            return end;
        }
    }

    private class Instruction {
        private boolean isAdd;
        private long x;
        private String condOp;
        private long y;

        public Instruction(String line) {
            String core = line;

            if (line.contains(" if ")) {
                String[] split = line.split(" if ");
                core = split[0];
                String[] condParts = split[1].trim().split("\\s+");
                condOp = condParts[1];
                y = Long.parseLong(condParts[2].trim());
            }

            String rhs = core.split(" = ")[1].trim();
            if (rhs.startsWith("acc +")) {
                isAdd = true;
                x = Long.parseLong(rhs.replace("acc +", "").trim());
            } else if (rhs.endsWith("- acc")) {
                isAdd = false;
                x = Long.parseLong(rhs.replace("- acc", "").trim());
            }
        }

        public List<Interval> invert(Interval out) {
            List<Interval> res = new ArrayList<>();
            Interval transformed = isAdd? new Interval(out.getStart() - x, out.getEnd() - x): new Interval(x - out.getEnd()  + 1, x - out.getStart() + 1);

            if (condOp == null) {
                res.add(transformed);
            } else if (condOp.equals("<")) {
                Interval taken = transformed.intersect(Long.MIN_VALUE/ 2, y);
                if (!taken.isEmpty()) {
                    res.add(taken);
                }

                Interval skipped = out.intersect(y, Long.MAX_VALUE / 2);
                if (!skipped.isEmpty()) {
                    res.add(skipped);
                } 
            } else if(condOp.equals(">")) {
                Interval taken = transformed.intersect(y + 1, Long.MAX_VALUE / 2);
                if (!taken.isEmpty()) {
                    res.add(taken);
                }

                Interval skipped = out.intersect(Long.MIN_VALUE / 2, y + 1);
                if (!skipped.isEmpty()) {
                    res.add(skipped);
                }
            }
            return res;
        }
    }

    private List<Interval> mergeIntervals(List<Interval> intervals) {
            if (intervals.isEmpty()) {
                return Collections.emptyList();
            }

            List<Interval> sorted = new ArrayList<>(intervals);
            sorted.sort(Comparator.comparingLong(Interval::getStart));

            List<Interval> merged = new ArrayList<>();
            Interval prev = sorted.get(0);

            for(int i = 1; i < sorted.size(); i++) {
                Interval curr = sorted.get(i);
                if (curr.getStart() <= prev.getEnd()) {
                    prev = new Interval(prev.getStart(), Math.max(prev.getEnd(), curr.getEnd()));
                } else {
                    merged.add(prev);
                    prev = curr;
                }
            }
            merged.add(prev);
            return merged;
        }

    @Override
    public String part_2(String input) {
        List<String> lines = get_lines(input);
        List<Instruction> program = new ArrayList<>();
        for(String line: lines) {
            program.add(new Instruction(line.trim()));
        }

        List<Interval> curr = List.of(new Interval (2026, 2027));

        for(int i = program.size() - 1; i >= 0; i--) {
            Instruction inst = program.get(i);
            List<Interval> next = new ArrayList<>();
            for(Interval itv: curr) {
                next.addAll(inst.invert(itv));
            }
            curr = mergeIntervals(next);
        }

        long total = 0;
        for(Interval i: curr) {
            total += i.size();
        }
        return total + "";
    }
}