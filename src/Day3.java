import java.util.*;

public class Day3 implements IDay {

    private boolean[][] getGrid(List<String> lines) {
        boolean[][] grid = new boolean[lines.size()][lines.get(0).length()];
        for(int y = 0; y < lines.size(); y++) {
            for(int x = 0; x < lines.get(y).length(); x++) {
                grid[y][x] = (lines.get(y).charAt(x) == '#');
            }
        }
        return grid;
    }

    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);
        boolean[][] grid = getGrid(lines);
        int squares = 0;

        for(int y = 0; y < grid.length; y++) {
            for(int x = 0; x < grid[0].length; x++) {
                if (grid[y][x]) {
                    for(int n = 1; n + x< grid[0].length && n + y < grid.length; n++) {
                        int nx = x + n;
                        int ny = y + n;
                        if (inBounds(nx, ny, grid[0].length, grid.length)) {
                            int[] xs = {nx, x, nx};
                            int[] ys = {y, ny, ny};
                            squares += isSquare(xs, ys, grid)? 1: 0;
                        }
                    }
                }
            }
        }
        return squares + "";
    }

    private boolean inBounds(int x, int y, int xsize, int ysize) {
        return x >=0 && y >= 0 && x < xsize && y < ysize;
    }

    private boolean isSquare(int[] xs, int[] ys, boolean[][] grid) {
        if (xs.length != 3) {
            return false;   
        }
        
        for(int i = 0; i < xs.length; i++) {
            if (!grid[ys[i]][xs[i]]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String part_2(String input) {
        List<String> lines = get_lines(input);
        boolean[][] grid = getGrid(lines);
        int squares = 0;

        for(int y = 0; y < grid.length; y++) {
            for(int x = 0; x < grid[y].length; x++) {
                if (grid[y][x]) {

                    for(int dy = 0; dy < grid.length; dy++) {
                        for(int dx = 1; dx < grid[0].length; dx++) {
                            int[] xs = {x + dx, x + dx - dy, x - dy};
                            int[] ys = {y + dy, y + dx + dy, y + dx};
                            if(inBounds(xs[0], ys[0], grid[0].length, grid.length)
                            && inBounds(xs[1], ys[1], grid[0].length, grid.length)
                            && inBounds(xs[2], ys[2], grid[0].length, grid.length)) {
                                squares += isSquare(xs, ys, grid)? 1: 0;
                            }
                        }
                    } 
                }
            }
        }
        return squares + "";
    }
}