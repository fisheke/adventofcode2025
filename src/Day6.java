import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Day6 {

    record ColumnRange(int start, int end) {}

    record Column(List<String> rows, String operand) {
        
        List<Long> readNumbersVertically() {
            int maxWidth = rows.stream()
                    .mapToInt(String::length)
                    .max()
                    .orElse(0);

            return IntStream.range(0, maxWidth)
                    .mapToObj(this::readDigitsAtPosition)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
        }

        private String readDigitsAtPosition(int position) {
            return rows.stream()
                    .filter(row -> position < row.length())
                    .map(row -> row.charAt(position))
                    .filter(Character::isDigit)
                    .map(String::valueOf)
                    .collect(Collectors.joining());
        }

        long computeResult() {
            List<Long> numbers = readNumbersVertically();
            if (numbers.isEmpty()) {
                return 0;
            }

            BinaryOperator<Long> operation = switch (operand) {
                case "*" -> (a, b) -> a * b;
                case "+" -> Long::sum;
                default -> throw new IllegalArgumentException("Unknown operand: " + operand);
            };

            long identity = operand.equals("*") ? 1L : 0L;
            return numbers.stream().reduce(identity, operation);
        }
    }

    public static void main(String[] args) {
        long startTime = System.nanoTime();

        String input = readInputFromFile("/day6.2.input");

        System.out.println("Input:");
        System.out.println(input);

        List<Column> columns = parseColumns(input);

        printColumns(columns);

        long grandTotal = IntStream.range(0, columns.size())
                .mapToLong(i -> solveColumn(columns.get(i), i + 1))
                .sum();

        System.out.println("\nGrand total: " + grandTotal);

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;
        System.out.println("\nExecution time: " + durationMs + " ms");
    }

    private static void printColumns(List<Column> columns) {
        System.out.println("\nColumns:");
        IntStream.range(0, columns.size()).forEach(i -> {
            System.out.println("Column " + (i + 1) + ":");
            columns.get(i).rows().forEach(value -> System.out.println("  " + value));
        });
    }

    private static long solveColumn(Column column, int columnIndex) {
        System.out.println("\nColumn " + columnIndex + " read vertically:");

        List<Long> numbers = column.readNumbersVertically();
        numbers.forEach(num -> System.out.println("  " + num));

        long result = column.computeResult();

        System.out.println("  Operand: " + column.operand());
        System.out.println("  Result: " + result);

        return result;
    }

    private static List<Column> parseColumns(String input) {
        List<String> lines = Arrays.asList(input.split("\n"));
        if (lines.isEmpty()) {
            return List.of();
        }

        int maxLength = lines.stream().mapToInt(String::length).max().orElse(0);

        List<ColumnRange> columnRanges = findColumnRanges(lines, maxLength);

        return columnRanges.stream()
                .map(range -> extractColumn(lines, range))
                .toList();
    }

    private static List<ColumnRange> findColumnRanges(List<String> lines, int maxLength) {
        boolean[] isSeparator = findSeparatorColumns(lines, maxLength);
        return buildColumnRanges(isSeparator);
    }

    private static boolean[] findSeparatorColumns(List<String> lines, int maxLength) {
        boolean[] isSeparator = new boolean[maxLength];
        Arrays.fill(isSeparator, true);

        IntStream.range(0, maxLength).forEach(col ->
                isSeparator[col] = lines.stream()
                        .allMatch(line -> col >= line.length() || line.charAt(col) == ' ')
        );

        return isSeparator;
    }

    private static List<ColumnRange> buildColumnRanges(boolean[] isSeparator) {
        return IntStream.range(0, isSeparator.length)
                .filter(i -> !isSeparator[i])
                .boxed()
                .collect(Collectors.groupingBy(
                        i -> countPrecedingSeparatorGroups(isSeparator, i),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                indices -> new ColumnRange(indices.getFirst(), indices.getLast())
                        )
                ))
                .values()
                .stream()
                .sorted((a, b) -> Integer.compare(a.start(), b.start()))
                .toList();
    }

    private static int countPrecedingSeparatorGroups(boolean[] isSeparator, int index) {
        int groups = 0;
        boolean inSeparator = true;
        for (int i = 0; i <= index; i++) {
            if (isSeparator[i] && !inSeparator) {
                groups++;
                inSeparator = true;
            } else if (!isSeparator[i]) {
                inSeparator = false;
            }
        }
        return groups;
    }

    private static Column extractColumn(List<String> lines, ColumnRange range) {
        List<String> allRows = lines.stream()
                .map(line -> extractSubstring(line, range))
                .filter(s -> !s.isEmpty())
                .toList();

        if (allRows.isEmpty()) {
            return new Column(List.of(), "+");
        }

        List<String> dataRows = allRows.subList(0, allRows.size() - 1);
        String operand = allRows.getLast().replace("_", "").trim();

        return new Column(dataRows, operand);
    }

    private static String extractSubstring(String line, ColumnRange range) {
        if (line.length() <= range.start()) {
            return "";
        }
        int end = Math.min(range.end() + 1, line.length());
        return line.substring(range.start(), end).replace(' ', '_');
    }

    private static String readInputFromFile(String resourcePath) {
        try (var is = Day6.class.getResourceAsStream(resourcePath);
             var reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is)))) {

            return reader.lines().collect(Collectors.joining("\n"));

        } catch (Exception e) {
            throw new RuntimeException("Failed to read input file: " + resourcePath, e);
        }
    }
}
