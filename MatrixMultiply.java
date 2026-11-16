/*
 * CS 3700 EOL 31, Object Orientation, Instructor: Dr. Femi Ojo, Indiana Tech
 * Andrea Baker | Module 5 Assignment: Arrays and the Enhanced For Loop
 *
 * MatrixMultiply.java
 *   Defines two input matrices.
 *   The multiply method creates an empty result matrix and fills it using enhanced for loops.
 *   Displays the resulting matrix after all calculations are done.
 */

public class MatrixMultiply {

    public static void main(String[] args) {

        // Define the two input matrices
        // Matrix A has 2 rows and 3 columns (2 x 3).

        int[][] matrixA = {
            {1, 2, 3},
            {4, 5, 6}
        };

        // Matrix B has 3 rows and 2 columns (3 x 2).
        // To multiply A x B, the columns in A (3) must equal the rows in B (3).

        int[][] matrixB = {
            {7, 8},
            {9, 10},
            {11, 12}
        };

        // Multiply the matrices
        // The multiply method below checks the sizes, creates the empty
        // result matrix, and fills it using enhanced for loops.

        int[][] result;
        try {
            result = multiply(matrixA, matrixB);
        } catch (IllegalArgumentException e) {

            // The sizes did not line up, so print the reason and stop.

            System.out.println(e.getMessage());
            return;
        }

        //  Display the matrices
        // Show both inputs first so the result is easy to check.

        System.out.println("Matrix A (2 x 3):");
        printMatrix(matrixA);

        System.out.println("Matrix B (3 x 2):");
        printMatrix(matrixB);

        System.out.println("Result of A x B (2 x 2):");
        printMatrix(result);
    }

    // Multiply method: returns A x B
    // Kept separate from main so JUnit tests can check the math.

    public static int[][] multiply(int[][] matrixA, int[][] matrixB) {

        // Check that the matrices can be multiplied.
        // Columns in A must equal rows in B, or we throw an error.

        if (matrixA.length == 0 || matrixB.length == 0
                || matrixA[0].length != matrixB.length) {
            throw new IllegalArgumentException(
                "These matrices cannot be multiplied. Columns in A must equal rows in B.");
        }

        // Create the empty result matrix.
        // It has the rows of A and the columns of B.
        // Java fills a new int array with zeros, so it starts out empty.

        int[][] result = new int[matrixA.length][matrixB[0].length];

        // Multiply using enhanced for loops.
        // Each result cell is: result[i][j] = sum of A[i][k] * B[k][j].
        // An enhanced for loop gives us the values but not their positions,
        // simple counters (i, k, j) to know where we are.

        int i = 0;                              // row in A and in result
        for (int[] rowA : matrixA) {            // visit each row of A

            int k = 0;                          // column in A, and row in B
            for (int valueA : rowA) {           // visit each number in that row of A

                int j = 0;                      // column in B and in result
                for (int valueB : matrixB[k]) { // visit each number in row k of B
                    // Add this product to the matching result cell.

                    result[i][j] += valueA * valueB;
                    j++;
                }
                k++;
            }
            i++;
        }
        return result;
    }

    // Helper method: print any 2D int matrix
    // Uses enhanced for loops to print one row per line.
    // printf with %5d lines the numbers up in neat columns.

    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int value : row) {
                System.out.printf("%5d", value);
            }
            System.out.println();
        }
        System.out.println();
    }
}
