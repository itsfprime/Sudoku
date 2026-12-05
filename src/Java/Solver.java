package Java;

public class Solver {
    private int[][] currentSolution;
    private boolean hasOneSolution = true;

    private final int[] rowMask = new int[9];
    private final int[] colMask = new int[9];
    private final int[] boxMask = new int[9];
    private int cap = 2;
    private int excludedRow = -1, excludedCol = -1, excludedBit = 0;
    private final java.util.Random rnd = new java.util.Random();
    private int budget;

    public Solver() {}

    public int getSolutions(Board board) {
        currentSolution = new int[Board.ROWS][Board.COLS];
        int[][] previousSolution = new int[Board.ROWS][Board.COLS];
        java.util.Arrays.fill(rowMask, 0);
        java.util.Arrays.fill(colMask, 0);
        java.util.Arrays.fill(boxMask, 0);

        Cell[][] cells = board.getBoard();
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                int v = cells[row][col].getVal();
                currentSolution[row][col] = v;
                if (v != 0) toggle(row, col, v);
            }
        }

        int solutions = recSolve(0);

        // Same write-back as before (once, not per step)
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                cells[row][col].setVal(currentSolution[row][col]);
            }
            previousSolution[row] = currentSolution[row].clone();
        }

        hasOneSolution = solutions == 1;
        return solutions;
    }

    public boolean isValid() {
        return hasOneSolution;
    }

    private void toggle(int row, int col, int v) {
        int bit = 1 << v;
        rowMask[row] ^= bit;
        colMask[col] ^= bit;
        boxMask[(row / 3) * 3 + col / 3] ^= bit;
    }

    private int recSolve(int solutions) {
        // Pick the empty cell with the fewest candidates (MRV)
        int bestR = -1, bestC = -1, bestMask = 0, bestCount = 10;
        search:
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (currentSolution[row][col] != 0) continue;
                int mask = ~(rowMask[row] | colMask[col] | boxMask[(row / 3) * 3 + col / 3]) & 0x3FE;
                if (row == excludedRow && col == excludedCol) mask &= ~excludedBit;
                int n = Integer.bitCount(mask);
                if (n == 0) return solutions;          // dead end
                if (n < bestCount) {
                    bestCount = n; bestMask = mask; bestR = row; bestC = col;
                    if (n == 1) break search;
                }
                if (solutions >= cap) return cap;
            }
        }
        if (bestR == -1) return solutions + 1;         // grid full: one solution found

        while (bestMask != 0) {
            int v = Integer.numberOfTrailingZeros(bestMask);
            bestMask &= bestMask - 1;
            currentSolution[bestR][bestC] = v;
            toggle(bestR, bestC, v);
            solutions = recSolve(solutions);
            toggle(bestR, bestC, v);
            currentSolution[bestR][bestC] = 0;
            if (solutions >= 2) return 2;
        }
        return solutions;
    }

    private void reset(int[][] g) {
        java.util.Arrays.fill(rowMask, 0);
        java.util.Arrays.fill(colMask, 0);
        java.util.Arrays.fill(boxMask, 0);
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++)
                if (g[row][col] != 0) toggle(row, col, g[row][col]);
    }

    /** Counts solutions of g, capped at 2. g is restored on return. */
    public int countSolutions(int[][] g) {
        cap = 2; excludedRow = excludedCol = -1; excludedBit = 0;
        currentSolution = g;
        reset(g);
        return recSolve(0);
    }

    /** g has (r,c) already zeroed. True if any solution has a digit other than v there. */
    public boolean hasAlternative(int[][] g, int r, int c, int v) {
        cap = 1; excludedRow = r; excludedCol = c; excludedBit = 1 << v;
        currentSolution = g;
        reset(g);
        int found = recSolve(0);
        excludedRow = excludedCol = -1; excludedBit = 0; cap = 2;
        return found >= 1;
    }

    /** Fills g (all zeros or partial) with a random valid full grid. Leaves g filled on success. */
    public void fillRandom(int[][] g) {
        currentSolution = g;
        reset(g);
        fill();
    }

    private boolean fill() {
        int bestR = -1, bestC = -1, bestMask = 0, bestCount = 10;
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++) {
                if (currentSolution[row][col] != 0) continue;
                int mask = ~(rowMask[row] | colMask[col] | boxMask[(row / 3) * 3 + col / 3]) & 0x3FE;
                int n = Integer.bitCount(mask);
                if (n == 0) return false;
                if (n < bestCount) { bestCount = n; bestMask = mask; bestR = row; bestC = col; }
            }
        if (bestR == -1) return true;

        int[] vals = new int[bestCount];
        for (int i = 0; bestMask != 0; i++) { vals[i] = Integer.numberOfTrailingZeros(bestMask); bestMask &= bestMask - 1; }
        // Fisher-Yates shuffle
        for (int i = vals.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int t = vals[i];
            vals[i] = vals[j];
            vals[j] = t;
        }
        for (int v : vals) {
            currentSolution[bestR][bestC] = v;
            toggle(bestR, bestC, v);
            if (fill()) return true;
            toggle(bestR, bestC, v);
            currentSolution[bestR][bestC] = 0;
        }
        return false;
    }

    /** Removes clues from full grid g until target remain, with backtracking.
     *  Returns false (and leaves g as the full grid) if impossible or budget exhausted. */
    public boolean dig(int[][] g, int target, int maxChecks) {
        int[] order = new int[81];
        for (int i = 0; i < 81; i++) order[i] = i;
        for (int i = 80; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int t = order[i];
            order[i] = order[j];
            order[j] = t;
        }
        budget = maxChecks;
        return dig(g, order, 0, 81, target);
    }

    private boolean dig(int[][] g, int[] order, int idx, int clues, int target) {
        if (clues == target) return true;
        if (idx == 81 || clues - (81 - idx) > target) return false;
        if (--budget < 0){
            return false;
        }

        int r = order[idx] / 9, c = order[idx] % 9, v = g[r][c];
        g[r][c] = 0;
        if (!hasAlternative(g, r, c, v) && dig(g, order, idx + 1, clues - 1, target)) return true;
        g[r][c] = v;                                   // keep this clue, try the rest
        return dig(g, order, idx + 1, clues, target);
    }
}