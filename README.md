POLYNOMIAL CRITICAL POINTS & LOCAN EXTREMA FINDER

This is my final project for Programming Logic and Design. It is a Java console program that finds the critical points of a polynomial and checks if they are local minimum or maximum points. It can also evaluate the function and its derivatives and display them in a table.

JAVA FILE NAMES:
- Domain.java - stores the coefficients and does the calculations.
- Main.java - handles the menu, inputs, and displays the results.

The coefficients are private. The default constructor uses x^2, and the parameterized constructor uses the setter to check the coefficients. The getter returns a copy of the array.

OVERVIEW OF THE CODE/ LOGIC OF THE CODE:
The user enters the degree and coefficients of the polynomial. The program uses the power rule to get the first and second derivatives.

It finds where f'(x) = 0 using a search range and bisection, which divides the interval until it gets close to a root. BigDecimal helps reduce rounding errors.

At a critical point:

 - f''(x) > 0 means local minimum.
 - f''(x) < 0 means local maximum.
 - If f''(x) is zero or very close to zero, the program checks the signs of the first derivative on both sides.

The sweep option uses a loop and an array to calculate different x-values and displays the results using printf.

FORMULA VERIFICATION :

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

 Function        –      Expected result 

 x^2 - 4x + 3   –       Minimum at (2, -1) 
 x^3            –       Neither at x = 0 
 x^4            –       Minimum at x = 0 
 x^3 + x         –      No real critical points 
 7               –      Every real x is a critical point 


LIMITATIONS:
- Only degrees 0 to 10 are allowed.
- Nonzero coefficients must have a magnitude from 0.000001 to 1,000,000.
- Entered x-values must be between -1e13 and 1e13.
- Only real critical points are shown, and roots are approximate.
- Very small inputs like 1e-400 can round to zero.
- The sweep supports 2 to 1000 samples.

AI ASSISTANCE DISCLOSURE:

I used ChatGPT and Claude for help with the initial code draft, OOP structure, syntax, derivative and root calculations, input validation, output formatting, comments, and testing. The formulas were checked using the example above and assisted program tests.


