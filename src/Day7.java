import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class Day7 {

    public static void main(String[] args) {
        long startTime = System.nanoTime();

        List<String> lines = readInputFromFile("/day7.2.input");

        System.out.println("Input:");
        lines.forEach(System.out::println);

        System.out.println("\nProcessed with beam propagation:");
        int[] splitCount = new int[1];
        Map<Integer, Long> finalBeamValues = new HashMap<>();
        List<String> processed = processLines(lines, splitCount, finalBeamValues);
        processed.forEach(System.out::println);

        // Display final beam values under the bottom row
        if (!finalBeamValues.isEmpty()) {
            int maxCol = lines.stream().mapToInt(String::length).max().orElse(0);
            StringBuilder valuesLine = new StringBuilder();
            for (int col = 0; col < maxCol; col++) {
                if (finalBeamValues.containsKey(col)) {
                    valuesLine.append(finalBeamValues.get(col));
                } else {
                    valuesLine.append(" ");
                }
            }
            System.out.println(valuesLine.toString().stripTrailing());
        }

        System.out.println("\nNumber of splits: " + splitCount[0]);

        long solution = finalBeamValues.values().stream().mapToLong(Long::longValue).sum();
        System.out.println("\nSolution (sum of all beam values on bottom): " + solution);

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;
        System.out.println("\nExecution time: " + durationMs + " ms");
    }

    private static List<String> processLines(List<String> lines, int[] splitCount, Map<Integer, Long> finalBeamValues) {
        if (lines.isEmpty()) {
            return lines;
        }

        List<String> result = new ArrayList<>();
        Map<Integer, Long> beamValues = new HashMap<>();
        splitCount[0] = 0;

        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            char[] chars = line.toCharArray();
            Map<Integer, Long> newBeamValues = new HashMap<>();

            for (int col = 0; col < chars.length; col++) {
                char c = chars[col];

                if (c == 'S') {
                    chars[col] = '|';
                    newBeamValues.merge(col, 1L, Long::sum);
                } else if (c == '^') {
                    if (beamValues.containsKey(col)) {
                        splitCount[0]++;
                        long value = beamValues.get(col);
                        if (col > 0) {
                            newBeamValues.merge(col - 1, value, Long::sum);
                        }
                        if (col < chars.length - 1) {
                            newBeamValues.merge(col + 1, value, Long::sum);
                        }
                    }
                } else if (c == '.') {
                    if (beamValues.containsKey(col)) {
                        chars[col] = '|';
                        newBeamValues.merge(col, beamValues.get(col), Long::sum);
                    }
                }
            }

            result.add(new String(chars));
            beamValues = newBeamValues;
        }

        finalBeamValues.putAll(beamValues);
        return result;
    }

    private static List<String> readInputFromFile(String resourcePath) {
        try (var is = Day7.class.getResourceAsStream(resourcePath);
             var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is)))) {

            return reader.lines().collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Failed to read input file: " + resourcePath, e);
        }
    }
}
