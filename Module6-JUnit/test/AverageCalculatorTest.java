import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * JUnit 5 tests for AverageCalculator.
 *
 * Tests are grouped with @Nested classes:
 *   - NormalCases:   everyday inputs that should work
 *   - EdgeCases:     unusual but valid inputs
 *   - BadInput:      inputs that must be refused
 *   - OtherVersions: the int and List versions of the method
 *
 * DELTA is the allowed rounding error when comparing decimals.
 * Computers store some decimals (like 0.1) with tiny errors, so we never compare
 * doubles for exact equality. We check that they are within DELTA of each other.
 */
@DisplayName("AverageCalculator")
class AverageCalculatorTest {

    private static final double DELTA = 1e-9;

    // =====================================================================
    @Nested
    @DisplayName("Normal cases")
    class NormalCases {

        @Test
        @DisplayName("average of three whole-valued doubles")
        void threeNumbers() {
            assertEquals(20.0, AverageCalculator.average(10.0, 20.0, 30.0), DELTA);
        }

        @Test
        @DisplayName("average with a decimal answer")
        void decimalAnswer() {
            assertEquals(2.5, AverageCalculator.average(1.0, 2.0, 3.0, 4.0), DELTA);
        }

        @Test
        @DisplayName("average of decimal inputs")
        void decimalInputs() {
            // 0.1 + 0.2 is famously 0.30000000000000004 in Java. DELTA handles that.
            assertEquals(0.15, AverageCalculator.average(0.1, 0.2), DELTA);
        }

        @Test
        @DisplayName("an array can be passed in place of separate values")
        void arrayInput() {
            double[] grades = {88.0, 92.5, 79.0, 95.5};
            assertEquals(88.75, AverageCalculator.average(grades), DELTA);
        }

        // One test method, many cases. Each row is: expected average, then the numbers.
        @ParameterizedTest(name = "average of {1} is {0}")
        @CsvSource({
            "5.0,   '5'",
            "3.0,   '1 2 3 4 5'",
            "0.0,   '-2 2'",
            "-4.0,  '-1 -4 -7'",
            "50.5,  '1 100'"
        })
        @DisplayName("table of known answers")
        void knownAnswers(double expected, String values) {
            double[] numbers = Arrays.stream(values.trim().split("\\s+"))
                                     .mapToDouble(Double::parseDouble)
                                     .toArray();
            assertEquals(expected, AverageCalculator.average(numbers), DELTA);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("Edge cases")
    class EdgeCases {

        @Test
        @DisplayName("a single number is its own average")
        void singleNumber() {
            assertEquals(42.0, AverageCalculator.average(42.0), DELTA);
        }

        @Test
        @DisplayName("all zeros average to zero")
        void allZeros() {
            assertEquals(0.0, AverageCalculator.average(0.0, 0.0, 0.0), DELTA);
        }

        @Test
        @DisplayName("all negative numbers give a negative average")
        void allNegative() {
            assertEquals(-20.0, AverageCalculator.average(-10.0, -20.0, -30.0), DELTA);
        }

        @Test
        @DisplayName("the same number repeated averages to that number")
        void allSame() {
            double[] sevens = new double[1000];
            Arrays.fill(sevens, 7.0);
            assertEquals(7.0, AverageCalculator.average(sevens), DELTA);
        }

        @Test
        @DisplayName("average always falls between the smallest and largest value")
        void betweenMinAndMax() {
            double[] values = {3.2, -8.1, 15.7, 0.4, 9.9};
            double avg = AverageCalculator.average(values);
            double min = Arrays.stream(values).min().getAsDouble();
            double max = Arrays.stream(values).max().getAsDouble();
            assertTrue(avg >= min && avg <= max, "average " + avg + " is outside " + min + " to " + max);
        }

        @Test
        @DisplayName("very large and very small values")
        void extremeValues() {
            assertAll(
                () -> assertEquals(1e300, AverageCalculator.average(1e300, 1e300), 1e285),
                () -> assertEquals(1e-300, AverageCalculator.average(1e-300, 1e-300), 1e-310)
            );
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("Bad input is refused")
    class BadInput {

        @Test
        @DisplayName("no numbers at all")
        void noNumbers() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> AverageCalculator.average(new double[0]));
            assertEquals("Enter at least one number to average.", ex.getMessage());
        }

        @Test
        @DisplayName("a null array")
        void nullArray() {
            assertThrows(IllegalArgumentException.class,
                () -> AverageCalculator.average((double[]) null));
        }

        @Test
        @DisplayName("NaN or infinity in the input")
        void notANumber() {
            assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> AverageCalculator.average(1.0, Double.NaN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> AverageCalculator.average(1.0, Double.POSITIVE_INFINITY))
            );
        }

        @Test
        @DisplayName("an empty or null list")
        void emptyOrNullList() {
            assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> AverageCalculator.average(Collections.<Double>emptyList())),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> AverageCalculator.average((List<Double>) null))
            );
        }

        @Test
        @DisplayName("a list with an empty spot")
        void listWithNull() {
            List<Integer> withGap = Arrays.asList(1, null, 3);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> AverageCalculator.average(withGap));
            assertTrue(ex.getMessage().contains("position 1"));
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("int and List versions")
    class OtherVersions {

        @Test
        @DisplayName("int version keeps the decimal (no integer division)")
        void intKeepsDecimal() {
            // Plain int math would give 3 / 2 = 1. The method must return 1.5.
            assertEquals(1.5, AverageCalculator.average(1, 2), DELTA);
        }

        @Test
        @DisplayName("int version does not overflow on large values")
        void intNoOverflow() {
            // Two Integer.MAX_VALUE values would overflow an int sum. A long sum handles it.
            assertEquals(Integer.MAX_VALUE, AverageCalculator.average(Integer.MAX_VALUE, Integer.MAX_VALUE), DELTA);
        }

        @Test
        @DisplayName("int version refuses an empty array")
        void intEmpty() {
            assertThrows(IllegalArgumentException.class, () -> AverageCalculator.average(new int[0]));
        }

        @Test
        @DisplayName("List of Integer")
        void listOfIntegers() {
            assertEquals(4.0, AverageCalculator.average(Arrays.asList(2, 4, 6)), DELTA);
        }

        @Test
        @DisplayName("List of mixed number types")
        void listOfMixedTypes() {
            List<Number> mixed = Arrays.asList(1, 2.5, 3L, 4.5f);
            assertEquals(2.75, AverageCalculator.average(mixed), DELTA);
        }

        @Test
        @DisplayName("all three versions agree on the same numbers")
        void versionsAgree() {
            double fromDoubles = AverageCalculator.average(3.0, 6.0, 9.0, 12.0);
            double fromInts = AverageCalculator.average(3, 6, 9, 12);
            double fromList = AverageCalculator.average(Arrays.asList(3, 6, 9, 12));
            assertAll(
                () -> assertEquals(fromDoubles, fromInts, DELTA),
                () -> assertEquals(fromDoubles, fromList, DELTA)
            );
        }
    }
}
