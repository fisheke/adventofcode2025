public class Day4 {
    
    public static void main(String[] args) {
        long startTime = System.nanoTime();
        
        String gridInput = readGridFromFile("/day4.2.input");
        
        System.out.println("Original grid:");
        System.out.println(gridInput);
        
        String currentGrid = gridInput;
        int previousXCount = 0;
        int iteration = 0;
        
        while (true) {
            iteration++;
            String processedGrid = processGrid(currentGrid);
            int currentXCount = countXs(processedGrid);
            
            System.out.println("\nIteration " + iteration + ":");
            System.out.println(processedGrid);
            System.out.println("Number of X's: " + currentXCount);
            
            if (currentXCount == previousXCount) {
                System.out.println("\nNo new X's appeared. Processing complete.");
                break;
            }
            
            previousXCount = currentXCount;
            currentGrid = processedGrid;
        }
        
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;
        
        System.out.println("\nExecution time: " + durationMs + " ms");
    }
    
    private static String readGridFromFile(String resourcePath) {
        StringBuilder gridContent = new StringBuilder();
        try (java.io.InputStream is = Day4.class.getResourceAsStream(resourcePath);
             java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                if (gridContent.length() > 0) {
                    gridContent.append("\n");
                }
                gridContent.append(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return gridContent.toString();
    }
    
    public static String processGrid(String gridInput) {
        if (gridInput == null || gridInput.trim().isEmpty()) {
            return "";
        }
        
        String[] lines = gridInput.split("\n");
        char[][] grid = new char[lines.length][];
        
        for (int i = 0; i < lines.length; i++) {
            grid[i] = lines[i].toCharArray();
        }
        
        char[][] result = new char[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            result[i] = grid[i].clone();
        }
        
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                if (grid[row][col] == '@') {
                    int adjacentCount = countAdjacentAt(grid, row, col);
                    if (adjacentCount < 4) {
                        result[row][col] = 'X';
                    }
                }
            }
        }
        
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < result.length; i++) {
            output.append(result[i]);
            if (i < result.length - 1) {
                output.append("\n");
            }
        }
        
        return output.toString();
    }
    
    private static int countAdjacentAt(char[][] grid, int row, int col) {
        int count = 0;
        int[][] directions = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
        };
        
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            
            if (newRow >= 0 && newRow < grid.length && 
                newCol >= 0 && newCol < grid[newRow].length && 
                grid[newRow][newCol] == '@') {
                count++;
            }
        }
        
        return count;
    }
    
    private static int countXs(String result) {
        int count = 0;
        for (int i = 0; i < result.length(); i++) {
            if (result.charAt(i) == 'X') {
                count++;
            }
        }
        return count;
    }

}
