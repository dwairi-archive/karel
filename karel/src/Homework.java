import stanford.karel.SuperKarel;

import java.util.Arrays;


public class Homework extends SuperKarel {

    public static final int BEEPERS_IN_BAG = 1000;
    private int rows = 1;
    private int columns = 1;
    private int currentRow = 1;
    private int currentCol = 1;
    private int dir = 0;
    private boolean[][] pattern;
    private int foundBeepers = 0;
    private int steps = 0;
    private int numberOfMovements = 4;

    public void run() {
       // oneDimensionalPattern(9);
        exploreDimensions();
        numberOfMovements = (rows % 2 != 0 && columns % 2 != 0) && (rows == columns) ? 8 : 4;
        //cleanMap();
        setBeepersInBag(BEEPERS_IN_BAG);
        if (rows == 1) {
            pattern = oneDimensionalPattern(columns);
            fillSpecial(columns);
        }
        else if (columns == 1) {
            pattern = oneDimensionalPattern(rows);
            fillSpecial(rows);
        }
        else {
            pattern = drawPattern();
            goToNearestBeeperPlace();
            fill();

        }
        returnToOrigin();
    }

    private boolean shouldBacktrack() { // has bug
        int usedBeepers;
        if (rows % 2 != 0 && columns % 2 != 0 && rows == columns) usedBeepers = 4 * rows - 3;
        else if (rows % 2 != 0 && columns % 2 != 0) usedBeepers = rows + columns - 1;
        else if (rows % 2 == 0 && columns % 2 == 0) usedBeepers = 2 * rows + 2 * columns - 4;
        else if (rows % 2 == 0) usedBeepers = 2 * rows + columns - 2;
        else usedBeepers = 2 * columns + rows - 2;
        return (BEEPERS_IN_BAG - getBeepersInBag() + foundBeepers != usedBeepers);
    }

    private void fill() {
        int[] rowDirections = {0, -1, 0, 1, -1, -1, 1, 1};
        int[] columnDirections = {1, 0, -1, 0, 1, -1, -1, 1};
        if (pattern[currentRow][currentCol]) {
            putBeeper();
            pattern[currentRow][currentCol] = false;
        }
        for (int i = 0; i < numberOfMovements; i++) {
            boolean isDiagonal = false;
            if (pattern[currentRow + rowDirections[i]][currentCol + columnDirections[i]]) {
                if (i >= 4) {
                    isDiagonal = true;
                }
                changeDirection(i);
                moveDiagonally(i, isDiagonal);
                fill();
                if (!shouldBacktrack()) {
                    return;
                }
                changeDirection(i + 2);
                moveDiagonally(i + 2, isDiagonal);
            }
        }
    }

    private void fillSpecial(int x) {
        changeDirection(dir+2);
        for (int i = 1; i < x; i++) {
            if (pattern[1][i]) {
                putBeeper();
            }
            move(dir);
        }
    }

    private void exploreDimensions() {
        changeDirection(0);
        columns = moveUntilBlocked(dir);
        changeDirection(1);
        rows = moveUntilBlocked(dir);
        currentRow = 1;
    }

    private int moveUntilBlocked(int direction) {
        int moves = 1;
        changeDirection(direction);
        while (frontIsClear()) {
            tryPickBeeper();
            move(dir);
            moves++;
        }
        tryPickBeeper();
        return moves;
    }

    private void cleanMap() {
        if (rows == 1 && columns == 1)
            return;
        changeDirection(2);
        do {
            tryPickBeeper();
            if (facingEast() && (currentCol + 1 == columns) || frontIsBlocked()) {
                int temp = dir;
                changeDirection(3);
                move(dir);
                changeDirection(temp + 2);
                continue;
            }
            move(dir);
        } while (currentRow != rows || currentCol != 1);
        changeDirection(0);
    }

    private void tryPickBeeper() {
        if (beepersPresent()) {
            pickBeeper();
            foundBeepers++;
        }
    }

    private void goToNearestBeeperPlace() {
        while (frontIsBlocked()) {
            changeDirection(dir + 1);
        }
        while (frontIsClear()) {
            if (pattern[currentRow][currentCol]) {
                return;
            }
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
        if (dir == 0) currentCol++;
        else if (dir == 1) currentRow--;
        else if (dir == 2) currentCol--;
        else if (dir == 3) currentRow++;
        move();
        System.out.println("STEPS: " + ++steps);
    }

    private boolean[][] oneDimensionalPattern(int x) {
        boolean[][] special = new boolean[3][x + 2];
        boolean[] part = divideArray(new boolean[x], 0, x);
        if (part.length >= 7) {
            if (part.length % 2 == 0) {
                divideArray(part, 0, x / 2 - 1);
            } else {
                divideArray(part, 0, x / 2);
            }
            divideArray(part, x / 2 + 1, x);
        }
        System.out.println(Arrays.toString(part));
        for (int i = 1; i < part.length; i++) {
            special[1][i] = part[i - 1];
        }

        for (int i = 0; i < special.length; i++) {
            for (int j = 0; j < special[0].length; j++) {
                System.out.print(special[i][j] + " ");
            }
            System.out.println();
        }
        return special;
    }

    private boolean[][] drawPattern() {
        boolean[][] pattern = new boolean[rows + 2][columns + 2];
        final int ROWS_CENTER = pattern.length / 2;
        final int COLUMNS_CENTER = pattern[0].length / 2;
        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= columns; j++) {
                if (rows % 2 == 0 && i == ROWS_CENTER - 1 || i == ROWS_CENTER) {
                    pattern[i][j] = true;
                }
                if (columns % 2 == 0 && j == COLUMNS_CENTER - 1 || j == COLUMNS_CENTER) {
                    pattern[i][j] = true;
                }
                if (rows % 2 != 0 && columns % 2 != 0 && rows == columns && j == i) {
                    pattern[i][j] = true;
                    pattern[i][pattern[0].length - j - 1] = true;
                }
            }
        }
        return pattern;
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
    }

    private boolean[] divideArray(boolean[] a, int from, int to) {
        int range = to - from;
        if (range % 2 == 0) {
            a[from + range / 2] = true;
            a[from + range / 2 - 1] = true;
        } else {
            a[from + range / 2] = true;
        }
        return a;
    }

}