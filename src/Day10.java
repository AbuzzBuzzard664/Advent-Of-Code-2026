import java.util.*;

public class Day10 implements IDay {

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

    private class State {
        private final Point p;
        private final int dist;

        public State(Point inp, int indist) {
            p = inp;
            dist = indist;
        }

        public Point getPoint() {
            return p;
        }

        public int getDist() {
            return dist;
        }
    }

    private class Grid {
        private final char[][] grid;
        private final List<Point> robots = new ArrayList<>();
        private final List<Point> ends = new ArrayList<>();

        public Grid(List<String> lines) {
            this.grid = new char[lines.size()][lines.get(0).length()];
            for(int y = 0; y < this.grid.length; y++) {
                this.grid[y] = lines.get(y).toCharArray();
            }

            for(int y = 1; y < grid.length - 1; y++) {
                for(int x = 1; x < grid[y].length - 1; x++) {
                    if(grid[y][x] == '@') {
                        robots.add(new Point(x, y));
                    }
                    if (grid[y][x] == 'S') {
                        ends.add(new Point(x, y));
                    }
                }
            }
        } 

        public long solve() {
            long res = 0;
            for(Point r: robots) {
                res += BFS(r);
            }
            return res;
        }

        private int BFS (Point r) {
            int[] dx = new int[]{0, 1, 0, -1};
            int[] dy = new int[]{-1, 0, 1, 0};

            Queue<State> frontier = new ArrayDeque<>();
            Set<Point> visited = new HashSet<>();
            frontier.add(new State(r, 0));

            while(!frontier.isEmpty()) {
                State curr = frontier.poll();
                Point p = curr.getPoint();

                if (ends.contains(p)) {
                    return curr.getDist();
                }
                if (!visited.add(p)) {
                    continue;
                }
                
                for(int d = 0; d < 4; d++) {
                    Point temp = new Point(p.getX() + dx[d], p.getY() + dy[d]);
                    if (temp.getX() >= 0 && temp.getY() >= 0 && temp.getX() < grid[0].length && temp.getY() < grid.length && grid[temp.getY()][temp.getX()] != '#') {
                        frontier.add(new State(temp, curr.dist + 1));
                    }
                }
            }
            return -1;
        }

        private int heuristic(List<Point> positions) {
            int maxDist = 0;
            for (Point r : positions) {
                int best = Integer.MAX_VALUE;
                for (Point s : ends) {
                    best = Math.min(best, Math.abs(r.getX() - s.getX()) + Math.abs(r.getY() - s.getY()));
                }
                maxDist = Math.max(maxDist, best);
            }
            return maxDist;
        }

        public int solvePart2() {
            int[] dx = {0, 1, 0, -1};
            int[] dy = {-1, 0, 1, 0};

            Set<Point> shelterSet = new HashSet<>(ends);

            Queue<State2> frontier = new PriorityQueue<>(Comparator.comparingInt(State2::getF));
            Map<List<Point>, Integer> bestDist = new HashMap<>();

            List<Point> start = List.copyOf(robots);
            frontier.add(new State2(start, 0, heuristic(start)));
            bestDist.put(start, 0);

            while (!frontier.isEmpty()) {
                State2 curr = frontier.poll();
                int dist = curr.getDist();

                if (dist > bestDist.getOrDefault(curr.getPoints(), Integer.MAX_VALUE)) {
                    continue;
                }
                if (shelterSet.containsAll(curr.getPoints())) {
                    return dist;
                }

                for (int d = 0; d < 4; d++) {
                    List<Point> next = new ArrayList<>(curr.getPoints().size());
                    for (Point r : curr.getPoints()) {
                        int nx = r.getX() + dx[d];
                        int ny = r.getY() + dy[d];
                        if (nx >= 0 && ny >= 0 && nx < grid[0].length && ny < grid.length
                                && grid[ny][nx] != '#') {
                            next.add(new Point(nx, ny));
                        } else {
                            next.add(r);
                        }
                    }

                    List<Point> immutableNext = List.copyOf(next);
                    int nextDist = dist + 1;
                    if (nextDist < bestDist.getOrDefault(immutableNext, Integer.MAX_VALUE)) {
                        bestDist.put(immutableNext, nextDist);
                        frontier.add(new State2(immutableNext, nextDist, nextDist + heuristic(immutableNext)));
                    }
                }
            }
            return -1;
        }
    }


    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);
        List<String> temp = new ArrayList<>();
        List<Grid> grids = new ArrayList<>();
        for(String line: lines) {
            if(!line.isEmpty()) {
                temp.add(line);
            } else {
                grids.add(new Grid(temp));
                temp = new ArrayList<>();
            }
        }
        grids.add(new Grid(temp));

        long res = 1;
        for(Grid g: grids) {
            res *= g.solve();
        }
        return res + "";
    }

    private class State2 {
        private final List<Point> p;
        private final int dist, f;

        public State2(List<Point> inp, int indist, int inf) {
            p = inp;
            dist = indist;
            f = inf;
        }

        public List<Point> getPoints() {
            return p;
        }

        public int getDist() {
            return dist;
        }

        public int getF() {
            return f;
        }
    }

    @Override
    public String part_2(String input) {
        List<String> lines = get_lines(input);
        List<String> temp = new ArrayList<>();
        List<Grid> grids = new ArrayList<>();
        for(String line: lines) {
            if(!line.isEmpty()) {
                temp.add(line);
            } else {
                grids.add(new Grid(temp));
                temp = new ArrayList<>();
            }
        }
        grids.add(new Grid(temp));

        long res = 1;
        for(Grid g: grids) {
            res *= g.solvePart2();
        }
        return res + "";
    }
}