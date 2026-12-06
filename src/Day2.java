
public class Day2 implements IDay {

    @Override
    public String part_1(String input) {
        String repeating = "roygbv";
        int index = 0;
        int res = 0;
        for(char c: input.trim().toCharArray()) {
            if (Character.isLetter(c)) {
                index = (index + 1) % 6;
                res++;
                while(repeating.charAt(index) != c) {
                    index = (index + 1) % 6;
                    res++;
                }
            }
        }  
        return res + "";
    }

    @Override
    public String part_2(String input) {
        String repeating = "roygbv";
        int[] counts = new int[6];
        int totalChars = 0;

        for (char c : input.trim().toCharArray()) {
            int idx = repeating.indexOf(c);
            if (idx != -1) {
                counts[idx]++;
                totalChars++;
            }
        }

        int curr = 0; 
        int res = 0;

        for (int step = 0; step < totalChars; step++) {
            for (int dist = 6; dist >= 1; dist--) {
                int next = (curr + dist) % 6;
                if (counts[next] > 0) {
                    counts[next]--;
                    curr = next;
                    res += dist;
                    break;
                }
            }
        }

        return res + "";
    }
}