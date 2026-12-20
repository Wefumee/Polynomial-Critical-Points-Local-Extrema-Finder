

package main;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/*
  This is the main class where the program starts.
  It handles the menu, user input, and displays the results.
  The math calculations are done in the Domain class.
 */

public class Main {

    public static void main(String[] args) {

        Domain solver = new Domain();

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("POLYNOMIAL CRITICAL POINTS & LOCAL EXTREMA FINDER");

            // Keep showing the menu until the user chooses to exit/enters 0.
            while (true) {
                System.out.println("Current f(x) = "
                        + formatPolynomial(solver.getCoefficients()));
                printMenu();
                int choice = readInt(scanner, "Enter choice: ", 0, 4);

                try {
                    switch (choice) {
                        case 1:
                            enterPolynomial(scanner, solver);
                            break;
                        case 2:
                            showCriticalPoints(solver);
                            break;
                        case 3:
                            evaluatePoint(scanner, solver);
                            break;
                        case 4:
                            showSweep(scanner, solver);
                            break;
                        case 0:
                            System.out.println("Thank you for using the solver.");
                            return;
                        default:
                            break;
                    }
                } catch (IllegalArgumentException error) {
                    // Showing an error message instead of letting the program crash.
                    System.out.println("Error: " + error.getMessage());
                    System.out.println("Returning to the main menu.");
                }
            }
        } catch (NoSuchElementException error) {
            System.out.println("Input ended. Exiting safely.");
        }
    }

    private static void printMenu() {
        System.out.println("1. Enter or change polynomial");
        System.out.println("2. Find and classify critical points");
        System.out.println("3. Evaluate f(x), f'(x), and f''(x)");
        System.out.println("4. Generate parametric sweep table");
        System.out.println("0. Exit");
    }

    // Ask for each coefficient starting from the highest power.
    private static void enterPolynomial(Scanner scanner, Domain solver) {
        int degree = readInt(scanner, "Enter degree (0-10): ", 0, 10);
        double[] coefficients = new double[degree + 1];

        System.out.println("Enter coefficients from highest to lowest power.");
        for (int i = 0; i < coefficients.length; i++) {
            coefficients[i] = readDouble(scanner, "Coefficient of x^"
                    + (degree - i) + ": ");
        }
        solver.setCoefficients(coefficients);
        System.out.println("Polynomial updated successfully.");
    }

    private static void showCriticalPoints(Domain solver) {
        System.out.println("f(x)   = " + formatPolynomial(solver.getCoefficients()));
        System.out.println("f'(x)  = " + formatPolynomial(solver.firstDerivativeCoefficients()));
        System.out.println("f''(x) = " + formatPolynomial(solver.secondDerivativeCoefficients()));
        System.out.println("Solving f'(x) = 0 ...");

        // A constant function has infinitely many critical points.
        if (solver.isConstant()) {
            System.out.println("Every real x is a critical point.");
            System.out.println("The function is constant: no strict or isolated extrema.");
            System.out.println("Every point is both a non-strict local minimum and maximum.");
            return;
        }

        Domain.CriticalPoint[] points = solver.findCriticalPoints();
        if (points.length == 0) {
            System.out.println("No real critical points or local extrema.");
            return;
        }

        System.out.printf(Locale.US, "%-4s %24s %24s %24s %24s  %s%n",
                "#", "x", "f(x)", "f'(x)", "f''(x)", "Classification");

        // Display each critical point and its classification.
        for (int i = 0; i < points.length; i++) {
            Domain.CriticalPoint point = points[i];
            System.out.printf(Locale.US, "%-4d %24s %24s %24s %24s  %s%n",
                    i + 1, formatNumber(point.getX()), formatNumber(point.getY()),
                    formatNumber(point.getFirstDerivative()), formatNumber(point.getSecondDerivative()),
                    point.getClassification());
        }
        System.out.println("Critical points are numerical approximations.");
        System.out.println("If f'' is numerically zero, the first derivative test is used.");
    }
    // Evaluate the function and derivatives at the chosen x.
    private static void evaluatePoint(Scanner scanner, Domain solver) {
        double x = readDouble(scanner, "Enter x: ");
        System.out.printf(Locale.US, "f(x)   = %s%n", formatNumber(solver.evaluate(x)));
        System.out.printf(Locale.US, "f'(x)  = %s%n", formatNumber(solver.firstDerivativeAt(x)));
        System.out.printf(Locale.US, "f''(x) = %s%n", formatNumber(solver.secondDerivativeAt(x)));
    }

    private static void showSweep(Scanner scanner, Domain solver) {
        double start = readDouble(scanner, "Start x: ");
        double end = readDouble(scanner, "End x: ");
        int samples = readInt(scanner, "Number of samples (2-1000): ", 2, 1000);
        double[][] rows = solver.createSweep(start, end, samples);

        System.out.println("PARAMETRIC SWEEP");
        System.out.printf(Locale.US, "%-4s %24s %24s %24s %24s%n",
                "#", "x", "f(x)", "f'(x)", "f''(x)");
        // Print each row of the simulation table.
        for (int i = 0; i < rows.length; i++) {
            System.out.printf(Locale.US, "%-4d %24s %24s %24s %24s%n",
                    i + 1, formatNumber(rows[i][0]), formatNumber(rows[i][1]),
                    formatNumber(rows[i][2]), formatNumber(rows[i][3]));
        }
    }

    // Arrange the coefficients so the polynomial is easier to read.
    private static String formatPolynomial(double[] coefficients) {
        StringBuilder expression = new StringBuilder();
        for (int i = 0; i < coefficients.length; i++) {
            double coefficient = coefficients[i];
            int power = coefficients.length - 1 - i;
            if (coefficient == 0) {
                continue;
            }
            if (expression.length() == 0) {
                if (coefficient < 0) {
                    expression.append("-");
                }
            } else {
                expression.append(coefficient < 0 ? " - " : " + ");
            }
            double magnitude = Math.abs(coefficient);

            if (power == 0 || magnitude != 1) {
                expression.append(BigDecimal.valueOf(magnitude)
                        .stripTrailingZeros().toPlainString());
            }
            if (power > 0) {
                expression.append("x");
                if (power > 1) {
                    expression.append("^").append(power);
                }
            }
        }
        return expression.length() == 0 ? "0" : expression.toString();
    }

    // Keep enough digits to tell different double values apart in the table.
    private static String formatNumber(double value) {
        if (value == 0) {
            return "0";
        }
        String plain = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
        // Keep normal numbers in plain notation, and use scientific notation for long values.
        return plain.length() <= 24 ? plain : Double.toString(value);
    }

    // Read a whole line, so invalid input can be handled safely.
    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine().trim();
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(scanner, prompt));
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException error) {
                // If the input is not a valid integer, ask the user to try again.
            }
            System.out.printf("Error: Enter an integer from %d to %d.%n", min, max);
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(scanner, prompt));
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException error) {
                // Ask for another input if the value is not a valid number.
            }
            System.out.println("Error: Enter a finite numeric value.");
        }

    }

}

