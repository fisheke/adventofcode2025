import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Day8 {

    public static void main(String[] args) {
        long startTime = System.nanoTime();

        // Read inputs (currently empty scaffolding files)
        List<String> part1 = readInputFromFile("/day8.1.input");
        List<String> part2 = readInputFromFile("/day8.2.input");

        System.out.println("Day 8 scaffolding ready.");
        System.out.println("Part 1 lines: " + part1.size());
        System.out.println("Part 2 lines: " + part2.size());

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
}
