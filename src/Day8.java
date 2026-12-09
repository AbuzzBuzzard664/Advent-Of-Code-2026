import java.util.*;

public class Day8 implements IDay {

    @Override
    public String part_1(String input) {
        List<String> parsedInput = parse_input(get_lines(input));
        // since puzzle works at a first index = 1 system, 
        // passwordStart = passwordStart-1
        int passwordStart = Integer.parseInt(parsedInput.get(1)) - 1;
        int passwordLength = Integer.parseInt(parsedInput.get(2));
        String password = extend(parsedInput.get(0), passwordStart + passwordLength);
        return password.substring(passwordStart, passwordLength + passwordStart);
    }

    private String extend(String seed, int minLength) {
        StringBuilder sb = new StringBuilder(seed);
        int step = 1;
        while (sb.length() < minLength) {
            String slice = sb.substring(step - 1, step * 2 - 1);
            sb.append(new StringBuilder(slice).reverse());
            step++;
        }
        return sb.toString();
    }  

    private List<String> parse_input(List<String> lines) {
        List<String> res = new ArrayList<>();
        res.add(lines.get(0).split("\\s+")[1].trim());
        res.add(lines.get(1).split("\\s+")[2].trim());
        res.add(lines.get(2).split("\\s+")[2].trim());
        return res;
    }

    @Override
    public String part_2(String input) {
        List<String> parsedInput = parse_input(get_lines(input));
        long passwordStart = Long.parseLong(parsedInput.get(1)) - 1l + 100_000_000_000_000l;
        int passwordLength = Integer.parseInt(parsedInput.get(2));
        return extend2(parsedInput.get(0), passwordStart, passwordLength);
    }

    private String extend2(String seed, long passwordStart, int passwordLength) {
        StringBuilder sb = new StringBuilder(passwordLength);
        for(int i = 0; i < passwordLength; i++) {
            sb.append(charAtIndex(seed, passwordStart + i));
        }
        return sb.toString();
    }

    private char charAtIndex(String seed, long idx) {
        long baseLen = seed.length();

        /*
            step 1 appends 1, step 2 appends 2, step 3 appends 3, ..., step (s-1) appends s-1
            sum of steps is s(s-1)/2
            sum of steps after is s(s+1)/2
            subtracting length of base seed from idx = k, 
            where s(s-1)/2 < k < s(s+1)/2
            k is the 0th based postion of idx.
        */
        while (idx >= baseLen) {
            long k = idx - baseLen;

            //set s(s-1)/2 = k, s = (1 +- sqrt(1 + 8 * k))/2 
            //quadratic formula
            long s = (long) Math.floor((1.0 + Math.sqrt(1.0 + 8.0 * k))/2.0);
            
            // start of the step is s(s-1)/2 + length of the seed. 
            long stepStart = baseLen + s * (s - 1) / 2;

            //subtracting idx from the stepstart gives the offset, [0..s-1],
            //which is how far into step s's chuck we are in.
            long offset = idx - stepStart;
            //the slice goes from (s-1, 2s-2), so the end is 2s-2
            long sliceEnd = 2 * s - 2;
            //instead of reversing the chunk, just get idx from -offset from the other end
            idx = sliceEnd - offset;
        }
        return seed.charAt((int) idx);
    }
}