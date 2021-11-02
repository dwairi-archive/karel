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
        pattern = drawPattern(rows, columns);
        goToNearestBeeperPlace();
        fill();
        returnToOrigin();
    }

    private void fill() {

        int[] rowDirections = {0, 1, 0, -1};
        int[] columnDirections = {1, 0, -1, 0};

        if (pattern[getRowNumberInPattern(currentRow)][currentCol]) {
            putBeeper();
            pattern[getRowNumberInPattern(currentRow)][currentCol] = false;
        }

        for (int i = 0; i < 4; i++) {
            int newKarelPos = currentRow + rowDirections[i];
            int newRowPos = getRowNumberInPattern(currentRow + rowDirections[i]);
            int newColumnPos = currentCol + columnDirections[i];

//            if (pattern[getRowNumberInPattern(currentRow-1)][currentCol+1]) {
//                changeDirection(0);
//                move(dir);
//                changeDirection(1);
//                move(dir);
//                fill();
//            }
//            if (pattern[getRowNumberInPattern(currentRow-1)][currentCol-1]) {
//                changeDirection(2);
//                move(dir);
//                changeDirection(1);
//                move(dir);
//                fill();
//            }
//            if (pattern[getRowNumberInPattern(currentRow+1)][currentCol-1]) {
//                changeDirection(3);
//                move(dir);
//                changeDirection(2);
//                move(dir);
//                fill();
//            }
//            if (pattern[getRowNumberInPattern(currentRow+1)][currentCol+1]) {
//                changeDirection(3);
//                move(dir);
//                changeDirection(0);
//                move(dir);
//                fill();
//            }

            if (pattern[newRowPos][newColumnPos]) {
                changeDirection(i);
                int direction = dir;
                move(direction);
                fill();

                if (1000 + foundBeepers - getBeepersInBag() == 2 * rows + 2 * columns - 4) {
                    return;
                }

                currentRow = newKarelPos;
                currentCol = newColumnPos;

                System.out.println("KAREL ROW: " + currentRow + " " + "KAREL COLUMN: " + currentCol);
                changeDirection(direction + 2);
                move(direction);
            }
        }
    }

    private void goToNearestBeeperPlace() {
        while (frontIsClear() && !pattern[getRowNumberInPattern(currentRow)][currentCol]) {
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
                currentRow++;
                break;
            case 2:
                currentCol--;
                break;
            case 3:
                currentRow--;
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

    private int getRowNumberInPattern(int karelRowNumber) {
        return pattern.length - karelRowNumber - 1;
    }


    private void exploreAndClean() {
        boolean columnsCalculated = false;
        boolean rowsCalculated = false;

        changeDirection(0);
        while (true) {
            System.out.println("ROWS: " + rows + " " + "Columns: " + columns);
            if (rowsCalculated && columnsCalculated) {
                if (rows % 2 == 0) {
                    if (currentCol == 1 && currentRow == rows) {
                        break;
                    }
                } else {
                    if (currentCol == columns && currentRow == rows) {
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
                move(dir);
                rows++;
                changeDirection(2);
                continue;
            } else if (facingWest() && frontIsBlocked()) {
                changeDirection(1);
                move(dir);
                rows++;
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
        while (currentRow != 1) {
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