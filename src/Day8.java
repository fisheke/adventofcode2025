import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public class Day8 {

    public static void main(String[] args) {
        long startTime = System.nanoTime();

        // Read input (coordinates x,y,z per line)
        List<String> lines = readInputFromFile("/day8.2.input");
        List<Point3D> points = parsePoints(lines);

        System.out.println("Day 8 – Grow a single circuit by closest pairs");
        System.out.println("Points: " + points.size());

        if (points.isEmpty()) {
            System.out.println("No points provided.");
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            System.out.println("\nExecution time: " + durationMs + " ms");
            return;
        }

        // Track membership in the single circuit A
        int n = points.size();
        boolean[] inCircuit = new boolean[n];
        int inCount = 0;

        int step = 1;
        PairWithDist lastPair = null;
        while (inCount < n) {
            PairWithDist best = findClosestEligiblePair(points, inCircuit);
            lastPair = best;
            // add both endpoints to the circuit
            int idxA = best.a.id - 1;
            int idxB = best.b.id - 1;
            if (!inCircuit[idxA]) { inCircuit[idxA] = true; inCount++; }
            if (!inCircuit[idxB]) { inCircuit[idxB] = true; inCount++; }

            double d = Math.sqrt((double) best.sqDist);
            System.out.printf(
                    Locale.ROOT,
                    "Step %d: pair (%d,%d) = (%d,%d,%d) + (%d,%d,%d), distance = %.6f\n",
                    step,
                    best.a.id, best.b.id,
                    best.a.x, best.a.y, best.a.z,
                    best.b.x, best.b.y, best.b.z,
                    d
            );

            // Print circuits (only A exists)
            List<Integer> members = new ArrayList<>();
            for (int i = 0; i < n; i++) if (inCircuit[i]) members.add(i + 1);
            members.sort(Integer::compareTo);
            System.out.println("Circuits:");
            System.out.println("A = " + members);

            step++;
        }

        System.out.println("\nFinal circuit:");
        List<Integer> allMembers = new ArrayList<>();
        for (int i = 0; i < n; i++) allMembers.add(i + 1);
        System.out.println("A = " + allMembers);

        // Compute and print grand solution: product of X coordinates of the two boxes
        // connected in the last step
        if (lastPair != null) {
            long grand = (long) lastPair.a.x * (long) lastPair.b.x;
            System.out.println("grand solution: " + grand);
        }

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;
        System.out.println("\nExecution time: " + durationMs + " ms");
    }

    private static List<String> readInputFromFile(String resourcePath) {
        try (var is = Day8.class.getResourceAsStream(resourcePath);
             var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is)))) {

            return reader.lines().collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Failed to read input file: " + resourcePath, e);
        }
    }

    private static List<Point3D> parsePoints(List<String> lines) {
        List<Point3D> pts = new ArrayList<>();
        int id = 1; // 1-based id as printable id
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid coordinate line (expected x,y,z): '" + raw + "'");
            }
            try {
                // Ensure integer-only input; reject decimals explicitly
                String sx = parts[0].trim();
                String sy = parts[1].trim();
                String sz = parts[2].trim();

                if (sx.contains(".") || sy.contains(".") || sz.contains(".")) {
                    throw new NumberFormatException("Non-integer value detected");
                }

                int x = Integer.parseInt(sx);
                int y = Integer.parseInt(sy);
                int z = Integer.parseInt(sz);
                pts.add(new Point3D(id, x, y, z));
                id++;
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException("Invalid number in line: '" + raw + "'", nfe);
            }
        }
        return pts;
    }

    private static PairWithDist findClosestEligiblePair(List<Point3D> pts, boolean[] inCircuit) {
        PairWithDist best = null;
        long bestD2 = Long.MAX_VALUE;
        boolean tie = false;
        int n = pts.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                // Skip pairs where both are already in the circuit
                if (inCircuit[i] && inCircuit[j]) continue;
                Point3D a = pts.get(i);
                Point3D b = pts.get(j);
                long d2 = sqDist(a, b);
                if (d2 < bestD2) {
                    bestD2 = d2;
                    best = new PairWithDist(a, b, d2);
                    tie = false;
                } else if (d2 == bestD2) {
                    // Another eligible pair with the same minimal distance
                    tie = true;
                }
            }
        }
        if (best == null) {
            throw new IllegalStateException("No eligible pairs found while not all boxes are in the circuit.");
        }
        if (tie) {
            throw new RuntimeException("Multiple pairs share the minimal distance among eligible pairs.");
        }
        return best;
    }

    private static long sqDist(Point3D a, Point3D b) {
        long dx = (long) a.x - (long) b.x;
        long dy = (long) a.y - (long) b.y;
        long dz = (long) a.z - (long) b.z;
        return dx * dx + dy * dy + dz * dz;
    }

    // Data structures
    private record Point3D(int id, int x, int y, int z) {}

    private record PairWithDist(Point3D a, Point3D b, long sqDist) {}
}
