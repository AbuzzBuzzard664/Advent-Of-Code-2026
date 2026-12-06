import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day5 implements IDay {

    public class Button {
        private final String label;

        public Button(String label) {
            this.label = label;
        }

        public long press(long current) {
            if (label.equals("oct")) {
                return Long.parseLong(Long.toOctalString(current));
            } else if (label.equals("bksp")) {
                return current / 10;
            } else if (label.startsWith("*")) {
                return current * Long.parseLong(label.substring(1));
            } else if (label.startsWith("/")) {
                return current / Long.parseLong(label.substring(1));
            } else if (label.contains("->")) {
                String[] parts = label.split("->");
                String replaced = String.valueOf(current).replace(parts[0], parts[1]);
                return Long.parseLong(replaced);
            } else {
                if (current == 0) {
                    return Long.parseLong(label);
                }
                return Long.parseLong(current + label);
            }
        }
    }

    @Override
    public String part_1(String input) {
        List<Button> buttons = parseButtons(input);

        Set<Long> reachable = new HashSet<>();
        reachable.add(0L);

        Set<Long> curr = new HashSet<>();
        curr.add(0L);

        for (int step = 1; step <= 3; step++) {
            Set<Long> next = new HashSet<>();

            for (long val : curr) {
                for (Button btn : buttons) {
                    long nextVal = btn.press(val);
                    reachable.add(nextVal);
                    next.add(nextVal);
                }
            }
            curr = next;
        }

        long res = 0;
        for (long num : reachable) {
            res += num;
        }
        return res + "";
    }

    private List<Button> parseButtons(String input) {
        List<Button> buttons = new ArrayList<>();
        Matcher matcher = Pattern.compile("\\[(.*?)\\]").matcher(input);

        while (matcher.find()) {
            buttons.add(new Button(matcher.group(1).trim()));
        }
        return buttons;
    }

    @Override
    public String part_2(String input) {
        List<Button> buttons = parseButtons(input);

        Set<Long> visited = new HashSet<>();
        Queue<Long> queue = new ArrayDeque<>();

        visited.add(0L);
        queue.add(0L);

        while (!queue.isEmpty()) {
            long curr = queue.poll();

            for (Button btn : buttons) {
                long next = btn.press(curr);
                if (next <= 9999 && visited.add(next)) {
                    queue.add(next);
                }
            }
        }

        long res = 0;
        for (long num : visited) {
            res += num;
        }
        return res + "";
    }
}