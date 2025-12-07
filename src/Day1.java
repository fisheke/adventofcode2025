import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;


public class Day1 {

    static void main(String[] args) {
        // Start timer
        long startTime = System.nanoTime();
        
        // Initialize SafeDial with start position 50
        SafeDial dial = new SafeDial(50);
        System.out.println("Starting position: " + dial.getCurrentPosition());
        
        // Set up counter for zero clicks
        final int[] zeroCount = {0};
        dial.setZeroClickListener(() -> zeroCount[0]++);
        
        // Read and process day1.1.input file
        try (InputStream inputStream = Day1.class.getResourceAsStream("/day1.2.input");
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            
            String line;
            int permutationCount = 0;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // Parse command: L or R followed by number
                char direction = line.charAt(0);
                int steps = Integer.parseInt(line.substring(1));
                
                Direction dir = (direction == 'L') ? Direction.DOWN : Direction.UP;
                dial.turn(dir, steps);
                
                permutationCount++;
                System.out.println("After permutation " + permutationCount + " (" + line + "): " + dial.getCurrentPosition());
            }
            
            System.out.println("\nFinal position after " + permutationCount + " permutations: " + dial.getCurrentPosition());
            System.out.println("Number of times dial landed on 0: " + zeroCount[0]);
            
        } catch (Exception e) {
            System.err.println("Error reading input file: " + e.getMessage());
            e.printStackTrace();
        }
        
        // End timer and display elapsed time
        long endTime = System.nanoTime();
        long durationNanos = endTime - startTime;
        double durationMillis = durationNanos / 1_000_000.0;
        System.out.println("\nExecution time: " + durationMillis + " ms");
    }

    // Safe dial structure with numbers 0-99 (circular: 99 connects to 0)
    enum Direction {
        UP, DOWN
    }

    static class SafeDial {
        private int currentPosition;
        private static final int MIN = 0;
        private static final int MAX = 99;
        private Runnable zeroClickListener;

        public SafeDial() {
            this.currentPosition = 0;
        }

        public SafeDial(int startPosition) {
            this.currentPosition = normalize(startPosition);
        }

        public int getCurrentPosition() {
            return currentPosition;
        }

        public void setZeroClickListener(Runnable listener) {
            this.zeroClickListener = listener;
        }

        public void turn(Direction direction) {
            turn(direction, 1);
        }

        public void turn(Direction direction, int steps) {
            // Apply one click at a time to detect each time we land on 0
            for (int i = 0; i < steps; i++) {
                if (direction == Direction.UP) {
                    currentPosition = normalize(currentPosition + 1);
                } else {
                    currentPosition = normalize(currentPosition - 1);
                }
                
                // Check if we landed on 0 after this single click
                if (currentPosition == 0 && zeroClickListener != null) {
                    zeroClickListener.run();
                }
            }
        }

        private int normalize(int position) {
            int range = MAX - MIN + 1;
            position = position % range;
            if (position < 0) {
                position += range;
            }
            return position;
        }

        @Override
        public String toString() {
            return "SafeDial[position=" + currentPosition + "]";
        }
    }

}
