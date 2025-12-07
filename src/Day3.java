public class Day3 {
    
    public static void main(String[] args) {
        long startTime = System.nanoTime();
        
        calculate();
        
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;
        
        System.out.println("Execution time: " + durationMs + " ms");
    }
    
    private static void calculate() {
        long sum = 0;
        
        try (java.io.InputStream is = Day3.class.getResourceAsStream("/day3.2.input");
             java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                long largestNumber = findLargestTwelveDigitNumber(line);
                System.out.println(largestNumber);
                sum += largestNumber;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        System.out.println("Sum of all largest twelve-digit numbers: " + sum);
    }
    
    public static long findLargestTwelveDigitNumber(String input) {
        if (input == null || input.length() < 12) {
            throw new IllegalArgumentException("Input must contain at least 12 digits");
        }
        
        java.util.List<Character> digits = new java.util.ArrayList<>();
        for (int i = 0; i < input.length(); i++) {
            if (Character.isDigit(input.charAt(i))) {
                digits.add(input.charAt(i));
            }
        }
        
        if (digits.size() < 12) {
            throw new IllegalArgumentException("Input must contain at least 12 digits");
        }
        
        StringBuilder result = new StringBuilder();
        int startIndex = 0;
        
        for (int position = 0; position < 12; position++) {
            int remainingPositions = 12 - position - 1;
            int mustKeep = remainingPositions;
            
            char maxDigit = '0';
            int maxDigitIndex = startIndex;
            
            for (int i = startIndex; i <= digits.size() - 1 - mustKeep; i++) {
                if (digits.get(i) > maxDigit) {
                    maxDigit = digits.get(i);
                    maxDigitIndex = i;
                }
            }
            
            result.append(maxDigit);
            startIndex = maxDigitIndex + 1;
        }
        
        return Long.parseLong(result.toString());
    }
}
