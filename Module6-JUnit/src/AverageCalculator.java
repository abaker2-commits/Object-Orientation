import java.util.List;
import java.util.Scanner;

/**
 * Module 6 Assignment 1: JUnit Testing
 * Author: Andrea Baker
 *
 * AverageCalculator finds the average (mean) of N numbers.
 * The average is the sum of the numbers divided by how many there are.
 *
 * There are three versions of the average method (method overloading):
 *   1. average(double...)  for decimal numbers
 *   2. average(int...)     for whole numbers, still returns a double
 *   3. average(List)       for numbers stored in a list
 *
 * Every version refuses bad input (no numbers, or a missing list) by throwing
 * IllegalArgumentException. An average of zero numbers has no answer, so it is
 * better to stop with a clear message than to return a wrong value.
 */
public class AverageCalculator {

    // ---------- Version 1: decimal numbers ----------
    // "double..." is a varargs parameter. The caller can pass any count of numbers,
    // like average(2.5, 3.5) or average(1, 2, 3, 4), or pass an array.
    public static double average(double... numbers) {
        // Guard: stop early if there is nothing to average.
        if (numbers == null || numbers.length == 0) {
            throw new IllegalArgumentException("Enter at least one number to average.");
        }

        // Add the numbers up. NaN (not a number) would quietly ruin the sum, so reject it.
        double sum = 0.0;
        for (double n : numbers) {
            if (Double.isNaN(n) || Double.isInfinite(n)) {
                throw new IllegalArgumentException("Every value must be a real, finite number.");
            }
            sum += n;
        }

        // Divide by how many numbers there were.
        return sum / numbers.length;
    }

    // ---------- Version 2: whole numbers ----------
    // If we divided two ints, Java would drop the decimal (3 / 2 = 1).
    // Adding into a long and dividing as a double keeps the right answer (3 / 2 = 1.5).
    // A long also keeps very large int sums from overflowing.
    public static double average(int... numbers) {
        if (numbers == null || numbers.length == 0) {
            throw new IllegalArgumentException("Enter at least one number to average.");
        }
        long sum = 0;
        for (int n : numbers) {
            sum += n;
        }
        return (double) sum / numbers.length;
    }

    // ---------- Version 3: a list of numbers ----------
    // "List<? extends Number>" accepts a List of Integer, Double, Long, and so on.
    // Each value is copied into an array, then Version 1 does the math.
    // Reusing Version 1 means the rules live in one place.
    public static double average(List<? extends Number> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one number to average.");
        }
        double[] values = new double[numbers.size()];
        for (int i = 0; i < numbers.size(); i++) {
            Number n = numbers.get(i);
            if (n == null) {
                throw new IllegalArgumentException("The list has an empty spot at position " + i + ".");
            }
            values[i] = n.doubleValue();
        }
        return average(values);
    }

    // ---------- Program: ask the user for N numbers and print the average ----------
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        // Step 1: ask how many numbers. Keep asking until the answer is a whole number above 0.
        int count = 0;
        while (count < 1) {
            System.out.print("How many numbers do you want to average? ");
            if (in.hasNextInt()) {
                count = in.nextInt();
                if (count < 1) System.out.println("Please enter 1 or more.");
            } else {
                System.out.println("Please enter a whole number.");
                in.next();                              // throw away the bad input
            }
        }

        // Step 2: read each number into an array. Skip anything that isn't a number.
        double[] numbers = new double[count];
        for (int i = 0; i < count; i++) {
            System.out.print("Number " + (i + 1) + ": ");
            while (!in.hasNextDouble()) {
                System.out.print("That isn't a number. Try again: ");
                in.next();
            }
            numbers[i] = in.nextDouble();
        }

        // Step 3: calculate and show the result, rounded to 2 decimal places for display.
        System.out.printf("The average of %d numbers is %.2f%n", count, average(numbers));
        in.close();
    }
}
