import stanford.karel.SuperKarel;

import java.util.Scanner;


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
        System.out.println("Clean Map ? [y, n]");
        char mode = new Scanner(System.in).next().charAt(0);
        setBeepersInBag(BEEPERS_IN_BAG);
        exploreDimensions();
        numberOfMovements = (rows % 2 != 0 && columns % 2 != 0) && (rows == columns) ? 8 : 4;
        divideMap(mode == 'y'); // pass true for Part 1 (clean the map)
        goToPoint(rows, 1);
        changeDirection(0);
    }

    private void divideMap(boolean clean) {
        boolean isSpecial = rows < 3 || columns < 3;
        boolean isVertical = columns < 3;
        pattern = isSpecial ? drawSpecialPattern(isVertical) : drawPattern();
        if (clean) {
            cleanAndFill();
        } else if (isSpecial) {
            fillSpecialMap();
        } else {
            goToBeeperPlace();
            fill(true);
        }
    }

    private boolean isFillCompleted() {
        int usedBeepers;
        if (rows % 2 != 0 && columns % 2 != 0 && rows == columns) usedBeepers = 4 * rows - 3;
        else if (rows % 2 != 0 && columns % 2 != 0) usedBeepers = rows + columns - 1;
        else if (rows % 2 == 0 && columns % 2 == 0) usedBeepers = 2 * rows + 2 * columns - 4;
        else if (rows % 2 == 0) usedBeepers = 2 * columns + rows - 2;
        else usedBeepers = 2 * rows + columns - 2;
        return (BEEPERS_IN_BAG == getBeepersInBag() + usedBeepers - foundBeepers);
    }

    private void fill(boolean backtrack) {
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
                superMove(i, isDiagonal);
                fill(backtrack);
                if (isFillCompleted()) {
                    return;
                }
                if (backtrack) {
                    changeDirection(i + 2);
                    superMove(i + 2, isDiagonal);
                }
            }
        }
    }

    private void fillSpecialMap() {
        int returnDir = rows == 1 || rows == 2 ? 2 : 3;
        do {
            if (currentRow == rows && currentCol - 1 == 1 && returnDir == 3) {
                changeDirectionAndMove(2);
            }
            while (frontIsBlocked()) {
                changeDirection(dir + 1);
            }
            fill(false);
            changeDirection(returnDir);
            if (frontIsClear()) {
                move(dir);
            }
        } while (currentCol != 1 || currentRow != rows);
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

    private void cleanAndFill() {
        if (rows == 1 && columns == 1)
            return;
        changeDirection(2);
        int stopPoint = rows % 2 == 0 ? columns : 1;
        do {
            tryPickBeeper();
            if (pattern[currentRow][currentCol]) {
                putBeeper();
            }
            if (frontIsBlocked()) {
                int temp = dir;
                changeDirectionAndMove(3);
                changeDirection(temp + 2);
                continue;
            }
            move(dir);
        } while (currentRow != rows || currentCol != stopPoint);
        if (pattern[currentRow][currentCol]) {
            putBeeper();
        }
    }

    private void tryPickBeeper() {
        if (beepersPresent()) {
            pickBeeper();
            foundBeepers++;
        }
    }

    private void goToBeeperPlace() {
        while (frontIsBlocked())
            changeDirection(dir + 1);
        while (frontIsClear()) {
            if (pattern[currentRow][currentCol]) {
                return;
            }
            move(dir);
        }
    }

    private void superMove(int x, boolean isDiagonal) {
        if (isDiagonal) {
            changeDirectionAndMove(x);
            changeDirectionAndMove(x + 1);
        } else {
            changeDirectionAndMove(x);
        }
    }

    private void changeDirectionAndMove(int direction) {
        changeDirection(direction);
        move(dir);
    }

    private void changeDirection(int toDir) {
        toDir = toDir % 4;
        if (dir == toDir) return;
        if ((dir + toDir) % 2 == 0) turnAround();
        else if (dir - toDir == 1 || dir - toDir == -3) turnRight();
        else turnLeft();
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

    private boolean[][] drawSpecialPattern(boolean isVertical) {
        boolean[][] specialPattern = new boolean[rows + 2][columns + 2];

        if (isVertical)
            specialPattern = rotate(specialPattern);

        int height = specialPattern.length - 2;
        int length = specialPattern[0].length - 2;

        boolean[] part = divideArray(new boolean[length], 0, length);

        if (part.length >= 7) {
            if (part.length % 2 == 0) {
                divideArray(part, 0, length / 2 - 1);
            } else {
                divideArray(part, 0, length / 2);
            }
            divideArray(part, length / 2 + 1, length);
        }

        for (int i = 1; i <= height; i++) {
            if (part.length - 1 >= 0) System.arraycopy(part, 0, specialPattern[i], 1, part.length - 1);
        }
        return isVertical ? rotate(specialPattern) : specialPattern;
    }

    private boolean[][] rotate(boolean[][] arr) {
        boolean[][] temp = new boolean[arr[0].length][arr.length];
        for (int i = 0; i < arr.length; i++) {
            for (int j = 0; j < arr[0].length; j++) {
                temp[j][i] = arr[i][j];
            }
        }
        return temp;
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

    private void goToPoint(int row, int col) {
        while (currentRow != row)
            changeDirectionAndMove(currentRow < row ? 3 : 1);
        while (currentCol != col)
            changeDirectionAndMove(currentCol < col ? 0 : 2);
    }
}