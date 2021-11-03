import stanford.karel.SuperKarel;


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
        exploreDimensions();
        numberOfMovements = (rows % 2 != 0 && columns % 2 != 0) && (rows == columns) ? 8 : 4;
        cleanMap();
        setBeepersInBag(BEEPERS_IN_BAG);
        pattern = drawPattern(rows, columns);
        goToNearestBeeperPlace();
        fill();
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

    private boolean[][] drawPattern(int r, int c) {
        boolean[][] pattern = new boolean[r + 2][c + 2];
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

}