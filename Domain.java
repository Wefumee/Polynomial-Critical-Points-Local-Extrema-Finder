
package main;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/*
- This Domain stores the current polynomial and does the calculations.
- The coefficients are stored from the highest to lowest power.
- This domain is used only for storing the information and it does not read any input from the user or prints
  anything to the console.
 */
public class Domain {

    // Keep the attributes private so they can't be directly changed outside this class.
    private double[] coefficients;
    private static final int MAX_DEGREE = 10;
    private static final double MAX_COEFFICIENT = 1e6;
    private static final double MIN_NONZERO_COEFFICIENT = 1e-6;
    private static final double MAX_X = 1e13;
    // The root finder uses 100 significant digits instead of working with double alone.
    // It still uses a tolerance, so the results are numerical approximations.
    private static final MathContext ROOT_PRECISION = new MathContext(100);
    private static final BigDecimal ZERO_TOLERANCE = new BigDecimal("1e-75");
    private static final BigDecimal TWO = BigDecimal.valueOf(2);
    private static final int MAX_BISECTION_STEPS = 500;
    private static final int MAX_SAMPLES = 1000;

    // Default constructor, the starting equation is x^2.
    public Domain() {
        this(new double[]{1, 0, 0});
    }

    // Constructor with parameters. The setter checks the coefficients first.
    public Domain(double[] coefficients) {
        setCoefficients(coefficients);
    }

    // Check if the given coefficients are valid before saving them.
    public final void setCoefficients(double[] values) {
        if (values == null || values.length == 0
                || values.length > MAX_DEGREE + 1) {
            throw new IllegalArgumentException("Degree must be between 0 and 10.");
        }
        if (values.length > 1 && values[0] == 0) {
            throw new IllegalArgumentException("Leading coefficient cannot be zero.");
        }
        for (double value : values) {
            if (!Double.isFinite(value) || Math.abs(value) > MAX_COEFFICIENT
                    || (value != 0 && Math.abs(value) < MIN_NONZERO_COEFFICIENT)) {
                throw new IllegalArgumentException(
                        "Coefficients must be zero or have magnitude from 1e-6 to 1e6.");
            }
        }
        coefficients = values.clone(); // Make a copy so the original array can't be changed from outside
    }

    // Returns a copy of the polynomial coefficients.
    public double[] getCoefficients() {
        return coefficients.clone();
    }

    public int getDegree() {
        return coefficients.length - 1;
    }

    public boolean isConstant() {
        return getDegree() == 0;
    }

    // Method 1: solve for the value of f(x) using Horner's method.
    public double evaluate(double x) {
        validateX(x);
        return evaluateDecimal(decimalCoefficients(), BigDecimal.valueOf(x)).doubleValue();
    }

    // Methods 2 and 3: get the derivatives using the power rule.
    public double[] firstDerivativeCoefficients() {
        return toDoubleArray(differentiate(decimalCoefficients()));
    }

    public double[] secondDerivativeCoefficients() {
        return toDoubleArray(differentiate(differentiate(decimalCoefficients())));
    }

    // Methods 4 and 5: calculate the derivatives for the given value of x.
    public double firstDerivativeAt(double x) {
        validateX(x);
        return evaluateDecimal(differentiate(decimalCoefficients()),
                BigDecimal.valueOf(x)).doubleValue();
    }

    public double secondDerivativeAt(double x) {
        validateX(x);
        return evaluateDecimal(differentiate(differentiate(decimalCoefficients())),
                BigDecimal.valueOf(x)).doubleValue();
    }

    // Method 6: find the critical points by solving f'(x) = 0.
    public CriticalPoint[] findCriticalPoints() {
        // Main handles constant functions separately. Linear functions have no critical points.
        if (isConstant() || getDegree() == 1) {
            return new CriticalPoint[0];
        }

        BigDecimal[] polynomial = decimalCoefficients();
        BigDecimal[] first = differentiate(polynomial);
        BigDecimal[] second = differentiate(first);
        BigDecimal bound = rootBound(first);
        List<BigDecimal> roots = realRoots(first, bound.negate(), bound);
        CriticalPoint[] points = new CriticalPoint[roots.size()];

        for (int i = 0; i < roots.size(); i++) {
            BigDecimal root = roots.get(i);
            double x = root.doubleValue();
            if (i > 0 && x <= points[i - 1].getX()) {
                throw new IllegalArgumentException(
                        "Critical points are too close to display separately with double precision.");
            }

            BigDecimal left = i == 0 ? bound.negate() : roots.get(i - 1);
            BigDecimal right = i == roots.size() - 1 ? bound : roots.get(i + 1);

            // Check between the critical points to see how the derivative behaves.
            String classification = classifyCriticalPoint(first, second, root,
                    midpoint(left, root), midpoint(root, right));

            // Calculate at the more precise root before converting the result to double.
            double y = evaluateDecimal(polynomial, root).doubleValue();
            double firstValue = signAt(first, root) == 0 ? 0.0
                    : evaluateDecimal(first, root).doubleValue();
            double secondValue = signAt(second, root) == 0 ? 0.0
                    : evaluateDecimal(second, root).doubleValue();
            points[i] = new CriticalPoint(x, y, firstValue, secondValue, classification);
        }
        return points;
    }

    // Method 7: make a table using different values of x.
    // Each row has x, f(x), f'(x), and f''(x).
    public double[][] createSweep(double start, double end, int samples) {
        validateX(start);
        validateX(end);
        if (start >= end) {
            throw new IllegalArgumentException("Start must be less than end.");
        }
        if (samples < 2 || samples > MAX_SAMPLES) {
            throw new IllegalArgumentException("Number of samples must be 2 to 1000.");
        }
        // loop through each sample and calculate the values needed for the table.
        double[][] rows = new double[samples][4];
        for (int i = 0; i < samples; i++) {
            double x = i == samples - 1 ? end
                    : start + (end - start) * i / (samples - 1);
            // A very narrow range can produce duplicate values because of rounding.
            if (i > 0 && x <= rows[i - 1][0]) {
                throw new IllegalArgumentException(
                        "Range is too narrow for this number of distinct samples. Use fewer samples or a wider range.");
            }
            rows[i][0] = x;
            rows[i][1] = evaluate(x);
            rows[i][2] = firstDerivativeAt(x);
            rows[i][3] = secondDerivativeAt(x);
        }
        return rows;
    }

    private static void validateX(double x) {
        if (!Double.isFinite(x) || Math.abs(x) > MAX_X) {
            throw new IllegalArgumentException("x must be finite and between -1e13 and 1e13.");
        }
    }

    // Convert to BigDecimal to reduce rounding errors in the calculations.
    private BigDecimal[] decimalCoefficients() {
        BigDecimal[] decimal = new BigDecimal[coefficients.length];
        for (int i = 0; i < coefficients.length; i++) {
            decimal[i] = BigDecimal.valueOf(coefficients[i]);
        }
        return decimal;
    }

    // The public methods still return double arrays for Main.
    private static double[] toDoubleArray(BigDecimal[] values) {
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i].doubleValue();
        }
        return result;
    }

    // Horner's method: multiply by x, then add the next coefficient.
    private static BigDecimal evaluateDecimal(BigDecimal[] polynomial, BigDecimal x) {
        BigDecimal result = BigDecimal.ZERO;
        for (BigDecimal coefficient : polynomial) {
            result = result.multiply(x).add(coefficient);
        }
        return result;
    }

    // Use the power rule by multiplying each coefficient by its exponent.
    private static BigDecimal[] differentiate(BigDecimal[] polynomial) {
        int degree = polynomial.length - 1;
        if (degree == 0) {
            return new BigDecimal[]{BigDecimal.ZERO};
        }
        BigDecimal[] derivative = new BigDecimal[degree];
        for (int i = 0; i < degree; i++) {
            derivative[i] = polynomial[i].multiply(BigDecimal.valueOf(degree - i));
        }
        return derivative;
    }

    // Use the Cauchy bound to find a range that contains all real roots.
    private static BigDecimal rootBound(BigDecimal[] polynomial) {
        BigDecimal largestRatio = BigDecimal.ZERO;
        for (int i = 1; i < polynomial.length; i++) {
            BigDecimal ratio = polynomial[i].divide(polynomial[0], ROOT_PRECISION).abs();
            largestRatio = largestRatio.max(ratio);
        }
        return largestRatio.add(TWO);
    }

    /*
     * Find the real roots by calling this method again with a smaller polynomial.
     * The roots of the derivative help divide the range into sections.
     * Bisection is used when the signs at both ends are different.
     * The dividing points are also checked for repeated roots.
     */
    private static List<BigDecimal> realRoots(BigDecimal[] polynomial,
            BigDecimal lower, BigDecimal upper) {
        List<BigDecimal> roots = new ArrayList<>();
        int degree = polynomial.length - 1;

        if (degree == 0) {
            return roots;
        }

        // Remove the factors of x and keep zero as a root when it is in the range.
        if (polynomial[degree].signum() == 0) {
            int last = degree;
            while (last > 0 && polynomial[last].signum() == 0) {
                last--;
            }
            roots.addAll(realRoots(Arrays.copyOf(polynomial, last + 1), lower, upper));
            if (lower.signum() <= 0 && upper.signum() >= 0) {
                roots.add(BigDecimal.ZERO);
            }
            Collections.sort(roots);
            return roots;
        }

        if (degree == 1) {
            BigDecimal root = polynomial[1].negate().divide(polynomial[0], ROOT_PRECISION);
            if (root.compareTo(lower) >= 0 && root.compareTo(upper) <= 0) {
                roots.add(root);
            }
            return roots;
        }

        List<BigDecimal> cuts = new ArrayList<>();
        cuts.add(lower);
        for (BigDecimal root : realRoots(differentiate(polynomial), lower, upper)) {
            if (root.compareTo(lower) > 0 && root.compareTo(upper) < 0) {
                cuts.add(root);
            }
        }
        cuts.add(upper);

        // Go through the points in order so the roots are already sorted.
        for (int i = 0; i < cuts.size(); i++) {
            BigDecimal a = cuts.get(i);
            int signA = signAt(polynomial, a);
            if (signA == 0) {
                roots.add(a);
            }
            if (i + 1 < cuts.size()) {
                BigDecimal b = cuts.get(i + 1);
                int signB = signAt(polynomial, b);
                if (signA * signB < 0) {
                    roots.add(bisect(polynomial, a, b));
                }
            }
        }
        return roots;
    }

    // Use more decimal places to tell apart small positive, negative, and zero values.
    // The tolerance is relative to the size of the polynomial's terms.
    private static int signAt(BigDecimal[] polynomial, BigDecimal x) {
        BigDecimal value = evaluateDecimal(polynomial, x);
        BigDecimal scale = BigDecimal.ZERO;
        for (BigDecimal coefficient : polynomial) {
            scale = scale.multiply(x.abs()).add(coefficient.abs());
        }
        if (value.abs().compareTo(ZERO_TOLERANCE.multiply(scale)) <= 0) {
            return 0;
        }
        return value.signum();
    }

    private static BigDecimal midpoint(BigDecimal a, BigDecimal b) {
        return a.add(b).divide(TWO, ROOT_PRECISION);
    }

    // Keep dividing the range in half to get closer to the root.
    private static BigDecimal bisect(BigDecimal[] polynomial, BigDecimal a, BigDecimal b) {
        int signA = evaluateDecimal(polynomial, a).signum();
        for (int i = 0; i < MAX_BISECTION_STEPS; i++) {
            BigDecimal middle = midpoint(a, b);
            int signMiddle = evaluateDecimal(polynomial, middle).signum();
            if (signMiddle == 0 || middle.compareTo(a) == 0 || middle.compareTo(b) == 0) {
                return middle;
            }
            if (signA == signMiddle) {
                a = middle;
                signA = signMiddle;
            } else {
                b = middle;
            }
        }
        return midpoint(a, b);
    }

    // Use the Second Derivative Test, then the First Derivative Test if needed.
    private static String classifyCriticalPoint(BigDecimal[] first, BigDecimal[] second,
            BigDecimal x, BigDecimal left, BigDecimal right) {
        int secondSign = signAt(second, x);
        if (secondSign > 0) {
            return "Local minimum (2nd test)";
        }
        if (secondSign < 0) {
            return "Local maximum (2nd test)";
        }

        // If the second derivative is zero, check the first derivative on both sides.
        int leftSign = signAt(first, left);
        int rightSign = signAt(first, right);
        if (leftSign < 0 && rightSign > 0) {
            return "Local minimum (1st test)";
        }
        if (leftSign > 0 && rightSign < 0) {
            return "Local maximum (1st test)";
        }
        if (leftSign != 0 && leftSign == rightSign) {
            return "Neither (1st test)";
        }
        return "Inconclusive (numerical)";
    }

    // This class stores the results for each critical point without changing them later.
    public static class CriticalPoint {

        private final double x;
        private final double y;
        private final double firstDerivative;
        private final double secondDerivative;
        private final String classification;

        private CriticalPoint(double x, double y, double firstDerivative,
                double secondDerivative, String classification) {
            this.x = x;
            this.y = y;
            this.firstDerivative = firstDerivative;
            this.secondDerivative = secondDerivative;
            this.classification = classification;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public double getFirstDerivative() {
            return firstDerivative;
        }

        public double getSecondDerivative() {
            return secondDerivative;
        }

        public String getClassification() {
            return classification;
        }
    }

}

