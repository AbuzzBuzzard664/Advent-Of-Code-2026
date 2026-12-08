import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day7 implements IDay {
    /*
        got to add comments to this one from the shear amount of code that i've run and debugged :(
        i don't like simultaneous equations (or regex)
    */
    

    /*
    easy 2d coordinate class
    */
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

    /*
        pain
        a regex pattern that matches all the required numbers/points in the given input
    */
    private static final Pattern PATTERN = Pattern.compile(
       "^([A-Z]+) is (?:" +
        "at (-?\\d+),(-?\\d+)|" +
        "([+-]\\d+),([+-]\\d+) from ([A-Z]+)|" +
        "between ([A-Z]+) and ([A-Z]+)" +
        ")$"
    );

    @Override
    public String part_1(String input) {
        List<String> lines = get_lines(input);

        // we can ignore duplicated for part1, since they don't matter
        Map<String, String> rules = new HashMap<>();
        for(String line: lines) {
            String target = line.split(" ", 2)[0];
            rules.put(target, line);
        }

        Map<String, Point> grid = new HashMap<>();


        //finds shovel
        Point res = getPoint("SHOVEL", rules, grid);
        return res.getX() + "," + res.getY();
    }

    private Point getPoint(String target, Map<String, String> rules, Map<String, Point> grid) {
        //first checks if the target is already in the grid (cache check)
        if (grid.containsKey(target)){
            return grid.get(target);
        }

        //then applies the regex to get the groups
        String line = rules.get(target);
        Matcher m = PATTERN.matcher(line);
        if (!m.matches()) {
            return null;
        }

        Point coords;
        if (m.group(2) != null) {
            //if group(2) != null, it means that the rule is a (target is at x,y)
            int x = Integer.parseInt(m.group(2));
            int y = Integer.parseInt(m.group(3));
            coords = new Point(x, y);
        } else if (m.group(4) != null) {
            //if group(4) != null, it means the rull is a (target is dx,dy from ref)
            Point ref = getPoint(m.group(6), rules, grid);
            int dx = Integer.parseInt(m.group(4));
            int dy = Integer.parseInt(m.group(5));
            coords = new Point(ref.getX() + dx, ref.getY() + dy);
        } else {
            //else, rule matches (target is between p1 and p2)
            Point p1 = getPoint(m.group(7), rules, grid);
            Point p2 = getPoint(m.group(8), rules, grid);
            coords = new Point((p1.getX() + p2.getX())/2,(p1.getY() + p2.getY())/2);
        }
        grid.put(target, coords);
        return coords;
    }

    /*
        assigns location names to a unique column for the matrix
    */
    private int getVarId(String name, Map<String, Integer> varIds) {
        if (!varIds.containsKey(name)) {
            varIds.put(name, varIds.size());
        }
        return varIds.get(name);
    }


    /*
        gaussian elimination, return sorted value for column 0 ("X")
    */
    private int solveForX(List<double[]> eqs, int numVars) {
        double[][] matrix = eqs.toArray((new double[eqs.size()][]));
        
        int r = 0; //cur piv row 
        for(int c = 0; c < numVars && r < eqs.size(); c++) {
            //find row with largest value in column c to pivot around
            int piv = r;
            for(int i = r + 1; i < eqs.size(); i++) {
                if(Math.abs(matrix[i][c]) > Math.abs(matrix[piv][c])) {
                    piv = i;
                }
            }
            //if column is all 0's, variable is unconstrained
            if(Math.abs(matrix[piv][c]) < 1e-9) {
                continue;
            }
            //swap pivot row into row r
            double[] temp = matrix[r];
            matrix[r] = matrix[piv];
            matrix[piv] = temp;

            //divide pivot row so leading entry becomes 1
            double div = matrix[r][c];
            for(int i = c; i <= numVars; i++) {
                matrix[r][i] /= div;
            }

            //zeros out column c in every other row
            for(int i = 0; i < eqs.size(); i++) {
                if (i != r && Math.abs(matrix[i][c]) > 1e-9) {
                    double fact = matrix[i][c];
                    for(int j = c; j <= numVars; j++) {
                        matrix[i][j] -= fact * matrix[r][j];
                    }
                }
            }
            r++;
        }

        //"X" was registered as column 0, row 0 now holds X = answer
        return (int) Math.round(matrix[0][numVars]);
    }

    @Override
    public String part_2(String input) {
        List<String> lines = get_lines(input);

        //uses a list instead of a map so duplicate rules are kept (not deleted)
        List<Matcher> rules = new ArrayList<>();
        Map<String, Integer> varIds = new HashMap<>();

        //registers "X" first, so has to be column 0
        getVarId("X", varIds);
        
        //Matches all strings and assigns all locations a column id.
        for(String line: lines) {
            Matcher m = PATTERN.matcher(line.trim());
            if (m.matches()) {
                rules.add(m);
                getVarId(m.group(1), varIds);
                
                if (m.group(6) != null) {
                    getVarId(m.group(6), varIds);
                }

                if (m.group(7) != null) {
                    getVarId(m.group(7), varIds);
                }

                if (m.group(8) != null) {
                    getVarId(m.group(8), varIds);
                }
            }
        }

        // 2 seperate systems for simultaneous equations, since x and y don't interact
        List<double[]> eqsX = new ArrayList<>();
        List<double[]> eqsY = new ArrayList<>();

        for(Matcher m: rules) {
            int loc = getVarId(m.group(1), varIds);
            double[] rowX = new double[varIds.size() + 1];
            double[] rowY = new double[varIds.size() + 1];

            if (m.group(2) != null) {
                // loc is at x,y. loc = x
                rowX[loc] = 1;
                rowX[varIds.size()] = Double.parseDouble(m.group(2));

                rowY[loc] = 1;
                rowY[varIds.size()] = Double.parseDouble(m.group(3));                
            
            } else if (m.group(4) != null) {
                //loc is dx,dy from loc2, loc - loc2 = dx
                int loc2 = getVarId(m.group(6), varIds);
                rowX[loc] = 1;
                rowX[loc2] = -1;
                rowX[varIds.size()] = Double.parseDouble(m.group(4));

                rowY[loc] = 1;
                rowY[loc2] = -1;
                rowY[varIds.size()] = Double.parseDouble(m.group(5));
            } else {
                //loc is between loc1 and loc2, 2loc - loc1 - loc2 = 0
                int loc1 = getVarId(m.group(7), varIds);
                int loc2 = getVarId(m.group(8), varIds);
                rowX[loc] = 2;
                rowX[loc1] = -1;
                rowX[loc2] = -1;

                rowY[loc] = 2;
                rowY[loc1] = -1;
                rowY[loc2] = -1;
            }

            eqsX.add(rowX);
            eqsY.add(rowY);
        }

        //solves both matrices independantly to get coordinate x,y for "X"
        Point res = new Point(
            solveForX(eqsX, varIds.size()),
            solveForX(eqsY, varIds.size())
        );        
        return res.getX() + "," + res.getY();
    }
}