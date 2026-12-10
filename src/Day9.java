import java.util.*;

public class Day9 implements IDay {

    //my usual 2d coordinate class.
    private class Point {
        private final int x, y;

        public Point(int inx, int iny) {
            x = inx;
            y = iny;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        //did these so the dictionary would work
        @Override 
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Point p)) {
                return false;
            }
            return x == p.x && y == p.y;
        }

        //.equals requires hashcode. 
        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

    }

    //populates the Map<Point, Character> dictionary.
    private Map<Point,Character> parseGrid(List<String> input) {
        Map<Point,Character> grid = new HashMap<>();   
        for(int y = 0; y < input.size(); y++) {
            for(int x = 0; x < input.get(y).length(); x++) {
                char ch = input.get(y).charAt(x);
                grid.put(new Point(x,y), ch);
            }
        }
        return grid;
    }

    //gets the print time for the current grid  (1 + y + (1000 * x))
    private long getPrintTime(Map<Point,Character> grid) {
        long res = 0;
        for (Point p: grid.keySet()) {
            char tile = grid.get(p);    
            if (tile != '.' && tile != '#') {
                long posFactor = 1 + p.getY() + (1000 * p.getX());
                res += switch (tile) {
                    case '|' -> 2 * posFactor;
                    case '-' -> 3 * posFactor;
                    case 'F' -> 5 * posFactor;
                    case '7' -> 7 * posFactor;
                    case 'L' -> 11 * posFactor;
                    default -> 13 * posFactor;
                };
            }
        }
        return res;
    }

    //fills in '.' tiles until nothing else can be deduced
    //uses DSU in part 2 to avoid early loops
    private void propogate(Map<Point, Character> grid, boolean useSet){
        DisjointSet dsu = null;
        if (useSet) {
            //read online that disjoint sets are good for hamiltonian cycle finding.
            dsu = new DisjointSet(grid.keySet());
            for (Map.Entry<Point, Character> entry : grid.entrySet()) {
                connectNeighbors(grid, dsu, entry.getKey(), entry.getValue());
            }
        }

        boolean changed;
        do {
            changed = false;
            for (Point p : grid.keySet()) {
                if (grid.get(p) != '.') {
                    continue;
                }

                int x = p.getX();
                int y = p.getY();

                //all different directions 
                Point leftPt = new Point(x - 1, y);
                Point rightPt = new Point(x + 1, y);
                Point upPt = new Point(x, y - 1);
                Point downPt = new Point(x, y + 1);

                //out of bounds is still a wall, so '#' is fine
                char left = grid.getOrDefault(leftPt, '#');
                char right = grid.getOrDefault(rightPt, '#');
                char up = grid.getOrDefault(upPt, '#');
                char down = grid.getOrDefault(downPt, '#');

                //neigbour is a wall if '#' or facing away from direction
                boolean lblocked = "#J7|".contains(left + "");
                boolean rblocked = "#LF|".contains(right + "");
                boolean ublocked = "#JL-".contains(up + "");
                boolean dblocked = "#7F-".contains(down + "");
 
                //direction points into p
                boolean lconnect = "LF-".contains(left + "");
                boolean rconnect = "J7-".contains(right + "");
                boolean uconnect = "7F|".contains(up + "");
                boolean dconnect = "JL|".contains(down + "");

                //neigbour is empty or pointing into p
                boolean lfree = lconnect || left == '.';
                boolean rfree = rconnect || right == '.';
                boolean ufree = uconnect || up == '.';
                boolean dfree = dconnect || down == '.';

                if (useSet) {
                    //if p and neighbor are already connected, 
                    // linking them would close a loop early
                    lblocked = lblocked || (!lconnect && dsu.find(p).equals(dsu.find(leftPt)));
                    rblocked = rblocked || (!rconnect && dsu.find(p).equals(dsu.find(rightPt)));
                    ublocked = ublocked || (!uconnect && dsu.find(p).equals(dsu.find(upPt)));
                    dblocked = dblocked || (!dconnect && dsu.find(p).equals(dsu.find(downPt)));
                }

                char resolved = '.';

                //2 opposite sides blocked = straight pipe
                resolved = lblocked && rblocked ? '|' : resolved;
                resolved = ublocked && dblocked ? '-' : resolved;

                //2 adjacent sides blocked + remaining 2 open = corner pipe
                resolved = lblocked && ublocked && rfree && dfree ? 'F' : resolved;
                resolved = rblocked && ublocked && lfree && dfree ? '7' : resolved;
                resolved = lblocked && dblocked && rfree  && ufree ? 'L' : resolved;
                resolved = rblocked && dblocked && lfree && ufree ? 'J' : resolved;

                //2 incoming connections = pipe must join those two ends
                resolved = rconnect && dconnect ? 'F' : resolved;
                resolved = lconnect && dconnect ? '7' : resolved;
                resolved = rconnect && uconnect ? 'L' : resolved;
                resolved = lconnect && uconnect ? 'J' : resolved;
                resolved = uconnect && dconnect ? '|' : resolved;
                resolved = lconnect && rconnect ? '-' : resolved;

                if (resolved != '.') {
                    grid.put(p, resolved);
                    if (useSet) {
                        connectNeighbors(grid, dsu, p, resolved);
                    }
                    changed = true;
                }
            }
        } while (changed);
    }

    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);
        Map<Point, Character> grid = parseGrid(lines);
        //doesn't need DSU, so false
        propogate(grid, false);
        
        return getPrintTime(grid) + "";
    }

    /*
        Disjoint set (union-find) 
        tracks which grid cells belong to the same connected pipes.
    */
    private class DisjointSet { 
        private final Map<Point, Point> parent = new HashMap<>();
        private final Map<Point, Integer> rank = new HashMap<>();

        public DisjointSet(Collection<Point> points) {
            for (Point p: points) {
                parent.put(p, p);
                rank.put(p, 0);
            }
        }

        public Point find(Point i) {
            Point p = parent.get(i);
            if(!p.equals(i)) {
                p = find(p);
                parent.put(i,p);
            }
            return p;
        }

        public void union(Point i1, Point i2) {
            Point r1 = find(i1);
            Point r2 = find(i2);
            if(r1.equals(r2)) {
                return;
            }
            int num1 = rank.get(r1);
            int num2 = rank.get(r2);
            if (num1 < num2) {
                Point temp = r1;
                r1 = r2;
                r2 = temp;
            } else if (num1 == num2) {
                rank.put(r1, num1 + 1);
            }
            parent.put(r2, r1);
        }
    }

    // unions p with whichever 2 neighbors its pipe character opens towards
    private void connectNeighbors(Map<Point, Character> grid, DisjointSet dsu, Point p, char c) {
        int x = p.getX();
        int y = p.getY();
        Point left = new Point(x - 1, y);
        Point right = new Point(x + 1, y);
        Point up = new Point(x, y - 1);
        Point down = new Point(x, y + 1);

        if ("J7-".contains(c + "") && grid.containsKey(left)) {
            dsu.union(p, left);
        }
        if ("LF-".contains(c+"") && grid.containsKey(right)) {
            dsu.union(p, right);
        }
        if ("JL|".contains(c + "") && grid.containsKey(up)) {
            dsu.union(p, up);
        }
        if ("7F|".contains(c + "") && grid.containsKey(down)) {
            dsu.union(p, down);
        }
    }

    @Override
    public String part_2(String input) {
        List<String> lines = get_lines(input);
        Map<Point, Character> grid = parseGrid(lines);
        //requires DSU, so true.
        propogate(grid, true);
        
        return getPrintTime(grid) + "";
    }
}