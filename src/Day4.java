import java.util.*;

public class Day4 implements IDay {

    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);
        int res = 0;
        for(String line: lines) {
            res += minInstructions(line);    
        }
        return res + "";
    }

    private int minInstructions(String seq) {
        for(int p = 1; p <= seq.length(); p++) {
            if (isValidPeriod(seq, p)) {
                return p;
            }
        }
        return seq.length();
    }

    private boolean isValidPeriod(String seq, int p) {
        for(int i = 0; i < p; i++) {
            char expected = '?';
            for(int j = i; j < seq.length(); j += p) {
                char c = seq.charAt(j);
                if (c != '?') {
                    if(expected == '?') {
                        expected = c; 
                    } else if (c != expected) {
                        return false; 
                    }
                }
            }
        }
        return true;
    }

    @Override
    public String part_2(String input) {
        String line = input.replaceAll("\\s+", "").trim();
        return minInstructions(line) + "";
    }
}