import stanford.karel.SuperKarel;


public class Homework extends SuperKarel {

    private int rows = 1;
    private int columns = 1;
    private int currentRow = 1;
    private int currentCol = 1;
    private int dir = 0;
    private boolean[][] pattern;
    private int foundBeepers = 0;

    public void run() {
        setBeepersInBag(1000);
        exploreAndClean();
        returnToOrigin();
        System.out.println("ROW: " + currentRow + " " + "COLUMN: " + currentCol);

        pattern = drawPattern(rows, columns);
        goToNearestBeeperPlace();
        fill();
        returnToOrigin();
    }

    private void fill() {

        int[] rowDirections = {0, -1, 0, 1, -1, -1, 1, 1};
        int[] columnDirections = {1, 0, -1, 0, 1, -1, -1, 1};

        if (pattern[currentRow][currentCol]) {
            putBeeper();
            pattern[currentRow][currentCol] = false;
        }

        int to = (rows % 2 != 0 && columns % 2 != 0) && (rows == columns) ? 8 : 4;

        for (int i = 0; i < to; i++) {
            boolean isDiagonal = false;
            int newRowPos = currentRow + rowDirections[i];
            int newColumnPos = currentCol + columnDirections[i];

            if (pattern[newRowPos][newColumnPos]) {
                if (i >= 4) {
                    isDiagonal = true;
                }

                changeDirection(i);
                moveDiagonally(i, isDiagonal);
                fill();
                if (1000 - getBeepersInBag() == 2*rows + 2*columns - 9) {
                    return;
                }
                changeDirection(i + 2);
                moveDiagonally(i + 2, isDiagonal);
            }

        }

    }

    private void goToNearestBeeperPlace() {
        while (frontIsClear() && !pattern[currentRow][currentCol]) {
            move(dir);
        }
    }

    private void moveDiagonally(int x, boolean isDiagonal) {
        if (isDiagonal) {
            changeDirection(x);
            move(dir);
            changeDirection(x + 1);
            move(dir);
        } else {
            changeDirection(x);
            move(dir);
        }
    }

    private void changeDirection(int toDir) {
        toDir = toDir % 4;

        if (dir == toDir) {
            return;
        }

        if ((dir + toDir) % 2 == 0) {
            turnAround();
        } else if (dir - toDir == 1 || dir - toDir == -3) {
            turnRight();
        } else {
            turnLeft();
        }

        dir = toDir;
    }

    private void move(int dir) {
        switch (dir) {
            case 0:
                currentCol++;
                break;
            case 1:
                currentRow--;
                break;
            case 2:
                currentCol--;
                break;
            case 3:
                currentRow++;
                break;
        }
        move();
    }

    private boolean[][] drawPattern(int r, int c) {
        boolean[][] pattern = new boolean[r + 2][c + 2];
        final int ROWS_CENTER = pattern.length / 2;
        final int COLUMNS_CENTER = pattern[0].length / 2;
        final boolean isEvenRows = rows % 2 == 0;
        final boolean isEvenCols = columns % 2 == 0;

        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= columns; j++) {

                if (isEvenRows) {
                    if (i == ROWS_CENTER - 1 || i == ROWS_CENTER) {
                        pattern[i][j] = true;
                    }
                } else {
                    if (i == ROWS_CENTER) {
                        pattern[i][j] = true;
                    }
                }

                if (isEvenCols) {
                    if (j == COLUMNS_CENTER - 1 || j == COLUMNS_CENTER) {
                        pattern[i][j] = true;
                    }
                } else {
                    if (rows == columns) {
                        if (j == i) {
                            pattern[i][j] = true;
                            pattern[i][pattern[0].length - j - 1] = true;
                        }
                    }
                    if (j == COLUMNS_CENTER) {
                        pattern[i][j] = true;
                    }
                }
            }
        }

        for (int i = 0; i < pattern.length; i++) {
            for (int j = 0; j < pattern[0].length; j++) {
                System.out.print(pattern[i][j] + " \t");
            }
            System.out.println();
        }
        return pattern;
    }

    private void exploreAndClean() {
        boolean columnsCalculated = false;
        boolean rowsCalculated = false;

        changeDirection(0);
        while (true) {
            System.out.println("ROWS: " + rows + " " + "Columns: " + columns);
            System.out.println("C ROWS: " + currentRow + " " + "c Col: " + currentCol);
            if (rowsCalculated && columnsCalculated) {
                if (rows % 2 == 0) {
                    if (currentCol == 1 && currentRow == rows) {
                        currentRow = 1;
                        break;
                    }
                } else {
                    if (currentCol == columns && currentRow == rows) {
                        currentRow = 1;
                        break;
                    }
                }
            }
            if (beepersPresent()) {
                pickBeeper();
                foundBeepers++;
            }
            if (facingEast() && frontIsBlocked()) {
                columnsCalculated = true;
            }
            if (facingEast() && leftIsBlocked() || facingWest() && rightIsBlocked()) {
                rowsCalculated = true;
            }
            if (facingEast() && frontIsBlocked()) {
                changeDirection(1);
                move();
                rows++;
                currentRow++;
                changeDirection(2);
                continue;
            } else if (facingWest() && frontIsBlocked()) {
                changeDirection(1);
                move();
                rows++;
                currentRow++;
                changeDirection(0);
                continue;
            }

            if (!columnsCalculated) {
                columns++;
            }
            move(dir);
        }
    }


    private void returnToOrigin() {
        while (currentRow != rows) {
            changeDirection(3);
            move(dir);
        }
        while (currentCol != 1) {
            changeDirection(2);
            move(dir);
        }
        changeDirection(0);
        System.out.println("ROW : " + currentRow + " " + "Col: " + currentCol);
    }

}