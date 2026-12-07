import java.util.*;

public class Day6 implements IDay {

    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);
        Map<Integer, Set<Integer>> adj = parseAdjList(lines);

        int n = (int) Math.round(Math.sqrt(adj.size()));
        int halfDst = n - 1;

        List<Integer> corners = new ArrayList<>();
        for(int node: adj.keySet()) {
            if (adj.get(node).size() == 2) {
                corners.add(node);
            }
        }

        List<Map<Integer, Integer>> dists = new ArrayList<>();
        for(int corner: corners) {
            dists.add(bfs(corner, adj));
        }


        for (int node : adj.keySet()) {
            if (dists.get(0).get(node) == halfDst && dists.get(1).get(node) == halfDst
             && dists.get(2).get(node) == halfDst && dists.get(3).get(node) == halfDst) {
                return node + "";
            }
        }
        return "0";
    }

    private Map<Integer, Set<Integer>> parseAdjList(List<String> lines) {
        Map<Integer, Set<Integer>> adj = new HashMap<>();
        for(String line: lines) {
            String[] parts = line.split("-");
            int temp = Integer.parseInt(parts[0].trim());
            adj.putIfAbsent(temp, new HashSet<>());
            for(String node: parts[1].split(",")) {
                int temp2 = Integer.parseInt(node.trim());
                adj.putIfAbsent(temp2, new HashSet<>());
                adj.get(temp).add(temp2);
                adj.get(temp2).add(temp);
            }
            
        }
        return adj;
    }

    private Map<Integer, Integer> bfs(int start, Map<Integer, Set<Integer>> adj) {
        Map<Integer, Integer> dist = new HashMap<>();
        Queue<Integer> queue = new LinkedList<>();
        dist.put(start, 0);
        queue.add(start);

        while(!queue.isEmpty()) {
            int curr = queue.poll();
            int d = dist.get(curr);
            for(int next : adj.get(curr)) {
                if (!dist.containsKey(next)) {
                    dist.put(next, d + 1);
                    queue.add(next);
                }
            }
        }
        
        return dist;
    }

    private class Matrix2x2 {
        public double a, b, c, d;
        public Matrix2x2(double ina, double inb, double inc, double ind) {
            a = ina;
            b = inb;
            c = inc;
            d = ind;
        }

        public Matrix2x2 inverse() {
            double det = a * d - b * c;
            return new Matrix2x2(d / det, -b / det, -c / det, a / det);
        }

        public Point multiply(Point p) {
            int nx = (int) Math.round(a * p.getX() + b * p.getY());
            int ny = (int) Math.round(c * p.getX() + d * p.getY());
            return new Point(nx, ny);
        }
    }
    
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
    }

    @Override
    public String part_2(String input) {
        List<String> lines = get_lines(input);
        Map<Integer, Set<Integer>> adj = parseAdjList(lines);

        int n = (int) Math.round(Math.sqrt(adj.size()));
        int halfDst = n - 1;

        int corner1 = -1;
        for (int node : adj.keySet()) {
            if (adj.get(node).size() == 2) {
                corner1 = node;
                break;
            }
        }
        Map<Integer, Integer> dist1 = bfs(corner1, adj);

        int corner3 = -1;
        for (int node : adj.keySet()) {
            if (adj.get(node).size() == 2 && dist1.get(node) == halfDst) {
                corner3 = node;
                break;
            }
        }
        Map<Integer, Integer> dist3 = bfs(corner3, adj);

        Map<Integer, Point> grid = new HashMap<>();
        for(int node: adj.keySet()) {
            int d1 = dist1.get(node);
            int d3 = dist3.get(node);
            int r = (d1 + d3 - halfDst) / 2;
            int c = d1 - r;
            grid.put(node, new Point(r, c));
        }

        Point p1 = grid.get(1);
        Point p2 = grid.get(2);
        Point p3 = grid.get(3);
        Point t1 = new Point(47, 30);
        Point t2 = new Point(29, 59);
        Point t3 = new Point(56, 35);

        Matrix2x2 M = new Matrix2x2(
            p2.getX() - p1.getX(), p2.getY() - p1.getY(),
            p3.getX() - p1.getX(), p3.getY() - p1.getY()
        );

        Matrix2x2 invM = M.inverse();

        Point ab = invM.multiply(new Point(t2.getX() - t1.getX(), t3.getX() - t1.getX()));
        Point de = invM.multiply(new Point(t2.getY() - t1.getY(), t3.getY() - t1.getY()));

        Point src = grid.get(2026);
        Point offset = new Point(src.getX() - p1.getX(), src.getY() - p1.getY());
        int ansx = t1.getX() + ab.getX() * offset.getX() + ab.getY() * offset.getY();
        int ansy = t1.getY() + de.getX() * offset.getX() + de.getY() * offset.getY();

        return ansx + "," + ansy;
    }
}