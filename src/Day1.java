import java.util.*;

public class Day1 implements IDay {

    @Override
    public Number part_1(String input) {
        List<String> lines = get_lines(input);
        Map<String, Integer> frequencies = new HashMap<>();
        
        for(String line: lines) {
            if (frequencies.containsKey(line.trim())) {
                frequencies.put(line.trim(), frequencies.get(line.trim()) + 1);
            } else {
                frequencies.put(line.trim(), 1);
            }
        }
        int res = 1;
        for(int i = 0; i < 3; i++) {
            int mapFreq = Collections.max(frequencies.values());
            for(String key: frequencies.keySet()) {
                if (frequencies.get(key) == mapFreq) {
                    res *= Integer.parseInt(key);
                    frequencies.remove(key);
                    break;
                }
            }
        }
        return res; 
    }

    @Override
    public Number part_2(String input) {
        List<String> lines = get_lines(input);
        Map<String, Integer> frequencies = new HashMap<>();
        
        for(String line: lines) {
            if (frequencies.containsKey(line.trim())) {
                frequencies.put(line.trim(), frequencies.get(line.trim()) + 1);
            } else {
                frequencies.put(line.trim(), 1);
            }
        }
        int res = 1;
        for(int i = 0; i < 3; i++) {
            int mapFreq = Collections.min(frequencies.values());
            for(String key: frequencies.keySet()) {
                if (frequencies.get(key) == mapFreq) {
                    res *= Integer.parseInt(key);
                    frequencies.remove(key);
                    break;
                }
            }
        }
        return res; 
    }
}