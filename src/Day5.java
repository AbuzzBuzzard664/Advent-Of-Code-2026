import java.util.*;

public class Day5 implements IDay {

    @Override
    public String part_1(String input) {
        List<String> buttons = parseButtons(input);

        Set<Integer> reachable = new HashSet<>();
        reachable.add(0);

        Set<Integer> curr = new HashSet<>();
        curr.add(0);

        for (int step = 1; step <= 3; step++) {
            Set<Integer> next = new HashSet<>();

            for (int val : curr) {
                for (String btn : buttons) {
                    Integer nextVal = press(btn, val);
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

    private int press(String label, int current) {
            if (label.equals("oct")) {
                return Integer.parseInt(Integer.toOctalString(current));
            } else if (label.equals("bksp")) {
                return current / 10;
            } else if (label.startsWith("*")) {
                return current * Integer.parseInt(label.substring(1));
            } else if (label.startsWith("/")) {
                return current / Integer.parseInt(label.substring(1));
            } else if (label.contains("->")) {
                String[] parts = label.split("->");
                String replaced = String.valueOf(current).replace(parts[0], parts[1]);
                return Integer.parseInt(replaced);
            } else {
                if (current == 0) {
                    return Integer.parseInt(label);
                }
                return Integer.parseInt(current + label);
            }
        }

    private List<String> parseButtons(String input) {
        List<String> buttons = new ArrayList<>();
        String[] slices = input.split("\\s+");
        for (String slice: slices) {
            buttons.add(slice.substring(1, slice.length()-1));
        }
        return buttons;
    }

    @Override
    public String part_2(String input) {
        List<String> buttons = parseButtons(input);

        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new ArrayDeque<>();

        visited.add(0);
        queue.add(0);

        while (!queue.isEmpty()) {
            int curr = queue.poll();

            for (String btn : buttons) {
                int next = press(btn, curr);
                if (next <= 9999 && visited.add(next)) {
                    queue.add(next);
                }
            }
        }

        int res = 0;
        for (int num : visited) {
            res += num;
        }
        return res + "";
    }
}