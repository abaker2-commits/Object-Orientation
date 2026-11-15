# Module 6 Assignment 1: JUnit Testing

Andrea Baker, CS 3700 EOL 31, Dr. Femi Ojo

## What it does

`AverageCalculator` finds the average of N numbers. It has three overloaded versions of `average`:

| Method | Takes | Notes |
| --- | --- | --- |
| `average(double...)` | any count of decimals, or a `double[]` | refuses no numbers, NaN, and infinity |
| `average(int...)` | any count of whole numbers | returns a `double`, so 1 and 2 average to 1.5, not 1 |
| `average(List<? extends Number>)` | a list of any number type | refuses an empty list or a list with a gap |

Running `main` asks how many numbers to average, reads them, and prints the result.

## Tests

`test/AverageCalculatorTest.java` has 26 JUnit 5 tests in four groups:

- **Normal cases:** typical inputs, decimal answers, arrays, and a table of 5 known answers
- **Edge cases:** one number, all zeros, all negatives, 1,000 repeats, very large and small values, and a check that the average falls between the smallest and largest value
- **Bad input:** empty, null, NaN, infinity, empty or null lists, and a list with a gap
- **Other versions:** the int version keeps decimals and avoids overflow, the list version handles mixed types, and all three versions give the same answer

All 26 tests pass.

## How to run

From the repo root: `ant test`

In IntelliJ: mark `src` as Sources Root and `test` as Test Sources Root, add JUnit 5 when prompted, then right-click the test file and choose Run.
