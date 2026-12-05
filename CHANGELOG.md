## Release - Sudoku v0.0.3-alpha

## Board:
- Fixed the overall design to better reflect the intent behind puzzle generation. Previously, a valid board with the desired clue count would only be checked for once per board. Each failure resulted in a new candidate board being generated and so on. The new implementation fixes this by exhaustively checking all possible cell removals up to a certain threshold defined as the DIG_BUDGET. 
- The board owns the desired clue count variable so it's value can be updated between board generations.

## GUI:
- Added a 'solve puzzle' button which automatically fills in the correct value for every cell on the board. 
- Added a slider which controls the clue count for the next generated board.

## Solver:
- Implemented bitmasking techniques to avoid large object-oriented computational overhead involved in the creation of ArrayLists and their operations.

# Removed Interface SudokuCommons