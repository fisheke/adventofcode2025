import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Day5 {
    
    static class Range {
        BigInteger start;
        BigInteger end;
        
        Range(BigInteger start, BigInteger end) {
            this.start = start.min(end);
            this.end = start.max(end);
        }
        
        boolean overlapsOrAdjoins(Range other) {
            return this.start.compareTo(other.end.add(BigInteger.ONE)) <= 0 
                && other.start.compareTo(this.end.add(BigInteger.ONE)) <= 0;
        }
        
        Range merge(Range other) {
            return new Range(this.start.min(other.start), this.end.max(other.end));
        }
        
        BigInteger size() {
            return end.subtract(start).add(BigInteger.ONE);
        }
    }
    
    public static void main(String[] args) {
        long startTime = System.nanoTime();
        
        String input = readInputFromFile("/day5.2.input");
        
        List<Range> ranges = parseRanges(input);
        
        System.out.println("Parsed ranges:");
        for (Range range : ranges) {
            System.out.println("  " + range.start + " - " + range.end);
        }
        
        List<Range> mergedRanges = mergeRanges(ranges);
        
        System.out.println("\nMerged ranges:");
        BigInteger totalSize = BigInteger.ZERO;
        for (Range range : mergedRanges) {
            BigInteger size = range.size();
            System.out.println("  " + range.start + " - " + range.end + " (size: " + size + ")");
            totalSize = totalSize.add(size);
        }
        
        System.out.println("\nSolution: " + totalSize);
        
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;
        
        System.out.println("\nExecution time: " + durationMs + " ms");
    }
    
    private static String readInputFromFile(String resourcePath) {
        StringBuilder content = new StringBuilder();
        try (java.io.InputStream is = Day5.class.getResourceAsStream(resourcePath);
             java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                if (content.length() > 0) {
                    content.append("\n");
                }
                content.append(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return content.toString();
    }
    
    private static List<Range> parseRanges(String rangesSection) {
        List<Range> ranges = new ArrayList<>();
        String[] lines = rangesSection.split("\n");
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            
            String[] parts = line.split("-");
            if (parts.length == 2) {
                try {
                    BigInteger start = new BigInteger(parts[0].trim());
                    BigInteger end = new BigInteger(parts[1].trim());
                    ranges.add(new Range(start, end));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid range format: " + line);
                }
            }
        }
        
        return ranges;
    }
    
    private static List<Range> mergeRanges(List<Range> ranges) {
        if (ranges.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Range> sorted = new ArrayList<>(ranges);
        sorted.sort(Comparator.comparing(r -> r.start));
        
        List<Range> merged = new ArrayList<>();
        Range current = sorted.get(0);
        
        for (int i = 1; i < sorted.size(); i++) {
            Range next = sorted.get(i);
            if (current.overlapsOrAdjoins(next)) {
                current = current.merge(next);
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);
        
        return merged;
    }

}
