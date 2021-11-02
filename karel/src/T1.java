//import stanford.karel.SuperKarel;
//
//
//public class T1 extends SuperKarel {
//
//    private int rows = 1;
//    private int cols = 1;
//    private int currentRow = 1;
//    private int currentCol = 1;
//
//
//    public void run() {
//        setBeepersInBag(1000);
//        exploreDimensions();
//        while (true) {
//            System.out.println("Current Row: " + currentRow + '\t' + "Current Column: " + currentCol);
//            if (currentCol == 10 && currentRow == 1) {
//                break;
//            }
//            if (shouldPutBeeper(currentRow, currentCol)) {
//                putBeeper();
//            }
//            if (!shouldPutBeeper(currentRow, currentCol)) {
//                goRowDown();
//                continue;
//            }
//            else if (facingEast()) {
//                currentCol++;
//            }
//            else if (facingWest()) {
//                currentCol--;
//            }
//            move();
//        }
//        turnAround();
//        while (currentCol-- != 1) {
//            move();
//        }
//    }
//
//    private void exploreDimensions() {
//        while (frontIsClear()) {
//            move();
//            cols++;
//            currentCol++;
//        }
//        if (leftIsClear()) {
//            turnLeft();
//        }
//        while (frontIsClear()) {
//            move();
//            rows++;
//            currentRow++;
//        }
//        while (frontIsBlocked()) {
//            turnLeft();
//        }
//        System.out.println(rows + " " + cols);
//    }
//
//    private boolean shouldPutBeeper(int row, int col) {
//        if (this.rows % 2 == 0 && this.cols % 2 == 0) {
//            if (row == this.rows / 2 || row == (this.rows / 2) + 1) {
//                return true;
//            }
//            if (col == this.cols / 2 || col == (this.cols / 2) + 1) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    private void goRowDown() {
//        if (facingWest()) {
//            turnLeft();
//            move();
//            turnLeft();
//
//        } else if (facingEast()) {
//            turnRight();
//            move();
//            turnRight();
//        }
//        currentRow--;
//
//    }
//}
