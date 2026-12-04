package Java;

import java.util.ArrayList;

public class Board {
    private Cell[][] cells;
    // Rows span left to right
    public static final int ROWS = 9;
    // Cols span top to bottom
    public static final int COLS = 9;
    private static final int DIG_BUDGET = 2000;
    private int clueCount;
    private Solver solver;

    public Board(){
        this.clueCount = 23;
    }

    public void setClueCount(int clueCount){
        if(clueCount < 17) clueCount = 23;
        this.clueCount = clueCount;
    }

    public int getClueCount(){
        return clueCount;
    }

    public void setSolver(){
        solver = new Solver();
    }

    public void generateBoard() {
        generatePuzzle(clueCount);
    }

    public void generatePuzzle(int targetClues) {
        if (solver == null) setSolver();
        do {
            buildFullBoard();
        } while (!setPuzzle(targetClues));
    }

    private void buildFullBoard() {
        int[][] full = new int[ROWS][COLS];
        solver.fillRandom(full);
        cells = new Cell[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Cell cell = new Cell(r + 1, c + 1, 0);
                cell.setButton(full[r][c]);
                cell.setVal(full[r][c]);
                cell.setCorrectVal(full[r][c]);
                cells[r][c] = cell;
            }
        }
    }

    public boolean validBoard(){
        int solutions = solver.getSolutions(this);
        return solutions == 1;
    }

    public boolean hasOneSolution(){
        validBoard();
        return solver.isValid();
    }

    /** Digs the board's solution down to targetClues; false means this board can't reach it. */
    public boolean setPuzzle(int targetClues) {
        int[][] grid = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                grid[r][c] = cells[r][c].getCorrectVal();

        if (!solver.dig(grid, targetClues, DIG_BUDGET)) return false;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Cell cell = cells[r][c];
                cell.setVal(grid[r][c]);
                if (cell.isClue() == (grid[r][c] == 0)) cell.toggleIsClue();
            }
        }
        return true;
    }

    public ArrayList<Integer> getCandidates(Cell curr){
        ArrayList<Integer> grid = gridValues(curr);
        ArrayList<Integer> rowVals = rowValues(curr);
        ArrayList<Integer> colVals = columnValues(curr);
        ArrayList<Integer> candidates = new ArrayList<>();

        for (int value = 1; value <= 9; value++) {
            if (!grid.contains(value)
                    && !rowVals.contains(value)
                    && !colVals.contains(value)) {
                candidates.add(value);
            }
        }

        curr.setCandidates(candidates);

        return candidates;
    }

    private ArrayList<Integer> rowValues(Cell c) {
        ArrayList<Integer> visited = new ArrayList<>();
        int row = c.getRow() - 1;

        for (int col = 0; col < COLS; col++) {
            Cell curr = cells[row][col];
            if (curr != null && curr.getVal() != 0) {
                visited.add(curr.getVal());
            }
        }

        return visited;
    }

    private ArrayList<Integer> columnValues(Cell c) {
        ArrayList<Integer> visited = new ArrayList<>();
        int col = c.getCol() - 1;

        for (int row = 0; row < ROWS; row++) {
            Cell curr = cells[row][col];
            if (curr != null && curr.getVal() != 0) {
                visited.add(curr.getVal());
            }
        }

        return visited;
    }

    private ArrayList<Integer> gridValues(Cell c) {
        ArrayList<Integer> visited = new ArrayList<>();

        int originRow = ((c.getRow() - 1) / 3) * 3;
        int originCol = ((c.getCol() - 1) / 3) * 3;

        for (int row = originRow; row < originRow + 3; row++) {
            for (int col = originCol; col < originCol + 3; col++) {
                Cell curr = cells[row][col];
                if (curr != null && curr.getVal() != 0) {
                    visited.add(curr.getVal());
                }
            }
        }

        return visited;
    }

    public String toString(){
        //if(isEmpty()) return "Java.Board is empty";
        StringBuilder ret = new StringBuilder();
        for(int row = 0; row < ROWS; row++){
            for(int column = 0; column < COLS; column++){
                Cell curr = cells[row][column];
                if(column % 3 == 0 && column != 0) ret.append(" | ");
                if(row % 3 == 0 && column == 0 && row != 0) ret.append("-".repeat(35)).append("\n");
                if(curr.getVal() != 0) ret.append("(").append(cells[row][column].getVal()).append(")");
                else ret.append("( )");
            }
            ret.append("\n");
        }
        return ret.toString();
    }

    public Cell[][] getBoard(){
        return cells;
    }

    public boolean isEmpty(){
        for(int i = 0; i < ROWS; i++){
            for(int k = 0; k < COLS; k++){
                if(cells[i][k].getVal() != 0) return false;
            }
        }
        return true;
    }
}
