/*
 * MatrixMultiply.java
 * CS 3700 - Module 5 Assignment: Arrays and Enhanced For Loops
 * Author: Andrea Baker
 *
 * This program multiplies two matrices (2D arrays) and prints the result.
 * Every loop in the program is an enhanced for loop.
 *
 * Rule: A (r1 x c1) times B (r2 x c2) only works when c1 equals r2.
 * The result has r1 rows and c2 columns.
 */
public class MatrixMultiply {

    public static void main(String[] args) {

        // ----- Step 1: define the two input matrices -----
        // Matrix A is 2 x 3 (2 rows, 3 columns).
        int[][] matrixA = {
            {1, 2, 3},
            {4, 5, 6}
        };

        // Matrix B is 3 x 2 (3 rows, 2 columns).
        int[][] matrixB = {
            {7, 8},
            {9, 10},
            {11, 12}
        };

        // ----- Step 2: check that the matrices can be multiplied -----
        // The columns in A must equal the rows in B.
        if (matrixA[0].length != matrixB.length) {
            System.out.println("These matrices cannot be multiplied.");
            return;
        }

        // ----- Step 3: create the empty result matrix -----
        // It has A's row count and B's column count (2 x 2).
        // Java fills a new int array with zeros.
        int[][] result = new int[matrixA.length][matrixB[0].length];

        // ----- Step 4: multiply using enhanced for loops -----
        // An enhanced for loop has no built-in index, so small counters
        // track which row of the result and which row of B we are on.
        //
        // Each result row is an array, so resultRow points to the real row
        // inside result. Changing resultRow[col] changes the result matrix.
        int rowIndex = 0;
        for (int[] rowA : matrixA) {                 // each row of A
            int[] resultRow = result[rowIndex];

            int bRowIndex = 0;
            for (int valueA : rowA) {                // each number in that row of A
                int[] rowB = matrixB[bRowIndex];     // matching row of B

                int col = 0;
                for (int valueB : rowB) {            // each number in that row of B
                    // Add this product to the running total for this spot.
                    resultRow[col] += valueA * valueB;
                    col++;
                }
                bRowIndex++;
            }
            rowIndex++;
        }

        // ----- Step 5: display all three matrices -----
        System.out.println("Matrix A:");
        printMatrix(matrixA);

        System.out.println("\nMatrix B:");
        printMatrix(matrixB);

        System.out.println("\nResult (A x B):");
        printMatrix(result);
    }

    // ----- Helper method: print a matrix row by row -----
    // An enhanced for loop works well here because we only read the values.
    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int value : row) {
                System.out.printf("%5d", value);
            }
            System.out.println();
        }
    }
}
