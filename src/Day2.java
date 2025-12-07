public class Day2 {
    
    public static void main(String[] args) {
        long startTime = System.nanoTime();
        
        calculate();
        
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;
        
        System.out.println("Execution time: " + durationMs + " ms");
    }
    
    private static void calculate() {
        long sum = 0;
        
        try (java.io.InputStream is = Day2.class.getResourceAsStream("/day2.2.input");
             java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                String[] ranges = line.split(",");
                for (String range : ranges) {
                    String[] parts = range.trim().split("-");
                    if (parts.length == 2) {
                        long from = Long.parseLong(parts[0]);
                        long to = Long.parseLong(parts[1]);
                        
                        for (long num = from; num <= to; num++) {
                            if (hasRepeatingPattern(num)) {
                                System.out.println(num);
                                sum += num;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        System.out.println("Sum of numbers with repeating patterns: " + sum);
    }
    
    public static boolean hasRepeatingPattern(long number) {
        String digits = String.valueOf(Math.abs(number));
        int length = digits.length();
        
        for (int patternLength = 1; patternLength <= length / 2; patternLength++) {
            if (length % patternLength == 0) {
                String pattern = digits.substring(0, patternLength);
                boolean isRepeating = true;
                
                for (int i = patternLength; i < length; i += patternLength) {
                    String segment = digits.substring(i, i + patternLength);
                    if (!segment.equals(pattern)) {
                        isRepeating = false;
                        break;
                    }
                }
                
                if (isRepeating) {
                    return true;
                }
            }
        }
        
        return false;
    }
}
