# Polynomial-Critical-Points-Local-Extrema-Finder

## About the project
 
This is my final project for Programming Logic and Design. It is a Java console program that finds the critical points of a polynomial and checks if they are local minimum or maximum points.
It can also evaluate the function and its derivatives and display them in a table.

## Java files

- Domain.java - stores the coefficients and does the calculations.
- Main.java - handles the menu, inputs, and displays the results.

The coefficients are private. The default constructor uses x^2, and the parameterized constructor uses the setter to check the coefficients. The getter returns a copy of the array.

## How it works

The user enters the degree and coefficients of the polynomial. The program uses the power rule to get the first and second derivatives.

It finds where f'(x) = 0 using a search range and bisection, which divides the interval until it gets close to a root. BigDecimal helps reduce rounding errors.

At a critical point:

- f''(x) > 0 means local minimum.
- f''(x) < 0 means local maximum.
- If f''(x) is zero or very close to zero, the program checks the signs of the first derivative on both sides.

The sweep option uses a loop and an array to calculate different x-values and displays the results using printf.

## Formula verification and testing

Example: f(x) = x^3 - 3x

Using the power rule:

    f'(x) = 3x^2 - 3
    f''(x) = 6x

Solving f'(x) = 0:

    3x^2 - 3 = 0
    x^2 = 1
    x = -1, 1

At x = -1, f(-1) = 2 and f''(-1) = -6, so it is a local maximum.

At x = 1, f(1) = -2 and f''(1) = 6, so it is a local minimum.

The program gave the same answers during testing.

Other examples checked:

| Function | Expected result |
|---|---|
| x^2 - 4x + 3 | Minimum at (2, -1) |
| x^3 | Neither at x = 0 |
| x^4 | Minimum at x = 0 |
| x^3 + x | No real critical points |
| 7 | Every real x is a critical point |

For the sweep, f(x) = x^3 - 3x was tested from -2 to 2 with 5 samples.

Step = (2 - (-2)) / (5 - 1) = 1

| x | f(x) | f'(x) | f''(x) |
|---|---|---|---|
| -2 | -2 | 9 | -12 |
| -1 | 2 | 0 | -6 |
| 0 | 0 | -3 | 0 |
| 1 | -2 | 0 | 6 |
| 2 | 2 | 9 | 12 |

The results matched the expected values. Invalid inputs such as letters, a zero leading coefficient, and a reversed range were also checked.
The AI-assisted tests passed 60 regular checks. An extra test found the small-number limitation mentioned below.

## Limitations

- Only degrees 0 to 10 are allowed.
- Nonzero coefficients must have a magnitude from 0.000001 to 1,000,000.
- Entered x-values must be between -1e13 and 1e13.
- Only real critical points are shown, and roots are approximate.
- Very small inputs like 1e-400 can round to zero.
- The sweep supports 2 to 1000 samples.

## AI assistance

I used ChatGPT for help with the initial code draft, OOP structure, syntax, derivative and root calculations, input validation, output formatting, comments, and testing. The formulas were checked using the example above and assisted program tests. I still need to repeat the tests myself and study the code for my oral defense.

