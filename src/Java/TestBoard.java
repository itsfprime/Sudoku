package Java;

public class TestBoard {
    /*
    Average execution time: Ryzen 7 7700X: n=350
    clueCount = 21: 1337.27ms	    [1195.92ms - 1478.62ms]
    clueCount = 22: 108.86ms	    [96.44ms - 121.28ms]
    clueCount = 23: 19.27ms		    [16.76ms - 21.79ms]
    clueCount = 24: 4.48ms		    [3.52ms - 5.45ms]
    clueCount = 25: 0.85ms		    [0.69ms - 1.02ms]
    clueCount = 26: 0.49ms		    [0.38ms - 0.59ms]
    clueCount = 27: 0.36ms		    [0.31ms - 0.42ms]
    clueCount = 28: 0.36ms		    [0.30ms - 0.41ms]
    clueCount = 29: 0.30ms		    [0.24ms - 0.35ms]
    clueCount = 30: 0.31ms		    [0.26ms - 0.37ms]
     */

    public static void main(String[] args) {
        Board board = new Board();
        StringBuilder results = new StringBuilder();
        for(int i = 21; i <= 40; i++){
            if(i == 31) {
                i = 40;
                continue;
            }
            board.setClueCount(i);
            board.generateBoard();
            results.append(testCreationTime(board, 350));
        }
        System.out.println(results);
    }

    private static String testCreationTime(Board board, int n){
        long[] times = new long[n];

        // Run test
        long testStartTime = System.currentTimeMillis();
        for(int i = 0; i < n; i++){
            long execStartTime = System.currentTimeMillis();
            board.generatePuzzle(board.getClueCount());
            long execEndTime = System.currentTimeMillis();
            System.out.printf("Exec %d: %dms\n", i+1, (execEndTime - execStartTime));
            times[i] = execStartTime - execEndTime;
        }

        // Calculate stats
        long executionTime = System.currentTimeMillis() - testStartTime;
        double meanTime = executionTime / (double)n;
        double standardDeviation = getStandardDeviationCreationTest(times);
        double[] confidenceInterval = getConfidentIntervalCreationTest(n, meanTime, standardDeviation);

        // Print results
        System.out.println("Total execution time: " + executionTime / 1000.0  + "s");
        System.out.printf("Standard deviation: %.2fms\n", standardDeviation);
        System.out.printf("Average execution time: %.2fms [%.2fms - %.2fms]\n", executionTime / (double)n, confidenceInterval[0], confidenceInterval[1]);

        String avgTime = String.format("%.2fms", executionTime / (double)n);
        String conf1Time = String.format("%.2fms", confidenceInterval[0]);
        String conf2Time = String.format("%.2fms", confidenceInterval[1]);

        return String.format(board.getClueCount() + ": " + avgTime + "\t\t[" + conf1Time + " - " + conf2Time + "]\n");
    }

    private static double getStandardDeviationCreationTest(long[] times){
        double timesMean = 0;
        for (long time : times) timesMean += time;
        timesMean /= times.length;
        double deviationMean = 0;
        for (long time : times) deviationMean += Math.pow(time - timesMean, 2);
        deviationMean /= times.length;
        deviationMean = Math.sqrt(deviationMean);
        return deviationMean;
    }

    // 95% Confidence Interval
    private static double[] getConfidentIntervalCreationTest(int n, double mean, double standardDeviation){
        double z = 1.96;
        double variance = z * (standardDeviation / Math.sqrt(n));
        double lowEnd = mean - variance;
        double highEnd = mean + variance;
        return new double[]{lowEnd, highEnd};
    }
}