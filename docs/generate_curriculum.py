#!/usr/bin/env python3
"""Generates app/src/main/assets/curriculum.json (lessons + quiz questions for all four tracks).
Edit this file and re-run to extend the curriculum:  python3 docs/generate_curriculum.py"""
import json, os

BASE = {"python": 100, "java": 200, "cpp": 300, "javascript": 400}

def L(lang, n, title, objectives, explanation, syntax, practical, note, qs):
    return {"id": BASE[lang] + n, "language": lang, "order": n, "title": title,
            "objectives": objectives, "explanation": explanation, "syntax": syntax,
            "practical": practical, "note": note, "questions": qs}

def Q(t, prompt, code, options, answer, expl):
    return {"type": t, "prompt": prompt, "code": code, "options": options, "answer": answer, "explanation": expl}

lessons = []

# ------------------------------------------------------------------ PYTHON
lessons += [
L("python", 1, "Hello, Python",
  ["Print text to the screen", "Understand what a program is", "Write comments"],
  "A program is a list of instructions the computer follows from top to bottom. Python is known for its readable syntax. The print() function displays text or values in the console. Text must be wrapped in quotes, and comments start with #.",
  '''print("Hello, World!")  # a comment''',
  '''print("Welcome to CodeQuest")
print(2026)''',
  "Python is case-sensitive: Print() is not the same as print().",
  [Q("MCQ", "Which function displays output in Python?", "", ["echo()", "print()", "display()", "console.log()"], "print()", "print() writes values to the console in Python."),
   Q("OUTPUT", "What does this program print?", '''print("Code" + "Quest")''', [], "CodeQuest", "The + operator joins two strings together without adding a space."),
   Q("FILL", "Complete the code so it prints Hello.", '''____("Hello")''', [], "print", "print is the built-in function used to display output.")]),
L("python", 2, "Variables and Data Types",
  ["Create variables with =", "Know int, float, str and bool", "Convert between types"],
  "A variable is a named container for a value. In Python you create one by assigning with =. You do not declare a type; Python infers it. Common types are int (whole numbers), float (decimals), str (text) and bool (True/False). Use int(), float() and str() to convert values.",
  '''name = "Ava"
age = 12
price = 9.99
is_ready = True''',
  '''score = 10
score = score + 5
print(score)''',
  "Variable names cannot start with a digit or contain spaces. Use snake_case.",
  [Q("MCQ", "Which value is a float?", "", ["42", "3.14", "\"7\"", "True"], "3.14", "A float has a decimal point."),
   Q("DEBUG", "What is wrong with this code?", '''2nd_place = "Bob"
print(2nd_place)''', ["Variable names cannot start with a digit", "print needs two arguments", "Strings need single quotes", "Nothing is wrong"], "Variable names cannot start with a digit", "Identifiers must begin with a letter or underscore."),
   Q("FILL", "Convert the text to a whole number.", '''age = ____("12")
print(age + 1)''', [], "int", "int() converts the string \"12\" to the number 12, so the program prints 13.")]),
L("python", 3, "Operators",
  ["Use arithmetic operators", "Understand // and %", "Tell = from =="],
  "Operators perform actions on values. Arithmetic: + - * / (true division), // (floor division), % (remainder) and ** (power). Comparison operators (==, !=, <, >, <=, >=) produce a bool. Logical operators are and, or, not.",
  '''total = 7 + 3 * 2
remainder = 17 % 5
power = 2 ** 3''',
  '''a = 17
print(a // 5)
print(a % 5)''',
  "= assigns a value; == compares two values.",
  [Q("OUTPUT", "What does this print?", '''print(7 // 2)''', [], "3", "// is floor division: 7 divided by 2 is 3.5, rounded down to 3."),
   Q("MCQ", "What is 2 ** 3?", "", ["6", "8", "9", "5"], "8", "** is the power operator: 2 x 2 x 2 = 8."),
   Q("FILL", "Fill in the operator that gives the remainder so the output is 1.", '''print(10 ____ 3)''', [], "%", "10 divided by 3 is 3 remainder 1.")]),
L("python", 4, "Conditional Statements",
  ["Use if / elif / else", "Understand indentation", "Combine conditions"],
  "if runs a block only when its condition is True. elif adds more conditions and else is the fallback. Python marks blocks with a colon and 4-space indentation.",
  '''if score >= 90:
    print("A")
elif score >= 80:
    print("B")
else:
    print("Keep going")''',
  '''age = 16
if age >= 18:
    print("Adult")
else:
    print("Minor")''',
  "Indentation is part of Python's syntax, not just style.",
  [Q("MCQ", "Which keyword handles 'otherwise'?", "", ["otherwise", "else", "elseif", "default"], "else", "else runs when no earlier condition matched."),
   Q("ARRANGE", "Arrange the lines to form a valid if statement.", "", ["x = 5", "if x > 3:", "    print(\"big\")"], "", "Define x, then test it, then indent the body under the if."),
   Q("DEBUG", "Find the problem.", '''x = 5
if x == 5
    print("five")''', ["Missing colon after the condition", "Should use = instead of ==", "print is misspelled", "x must be a string"], "Missing colon after the condition", "Every if line must end with a colon.")]),
L("python", 5, "Loops",
  ["Repeat code with for", "Use range()", "Avoid infinite while loops"],
  "A for loop repeats code for each item in a sequence. range(n) produces 0 up to n-1. A while loop repeats while its condition stays True, so make sure something inside the loop changes the condition.",
  '''for i in range(3):
    print(i)

count = 0
while count < 3:
    count += 1''',
  '''total = 0
for n in range(1, 4):
    total += n
print(total)''',
  "range(5) gives 0,1,2,3,4 - the end value is excluded.",
  [Q("OUTPUT", "What does this print?", '''total = 0
for n in range(1, 4):
    total += n
print(total)''', [], "6", "1 + 2 + 3 = 6."),
   Q("ARRANGE", "Arrange the code so it prints 0,1,2 and then done.", "", ["for i in range(3):", "    print(i)", "print(\"done\")"], "", "The loop body is indented; the final print runs after the loop."),
   Q("FILL", "Complete the loop.", '''for i in ____(3):
    print(i)''', [], "range", "range(3) generates 0, 1, 2.")]),
L("python", 6, "Functions",
  ["Define functions with def", "Use parameters and return", "Call functions"],
  "A function is a reusable block of code defined with def. It can take parameters and send a result back with return. Call it by writing its name followed by parentheses.",
  '''def greet(name):
    return "Hi " + name

print(greet("Ava"))''',
  '''def square(n):
    return n * n

print(square(4))''',
  "return ends the function and hands back a value; print only displays it.",
  [Q("MCQ", "Which keyword defines a function?", "", ["func", "def", "function", "fun"], "def", "Python functions start with def."),
   Q("DEBUG", "What is wrong?", '''def add(a, b):
return a + b''', ["The function body is not indented", "add is a reserved word", "Missing semicolon", "Parameters need types"], "The function body is not indented", "The body of a function must be indented."),
   Q("ARRANGE", "Arrange to define double() and print double(4).", "", ["def double(n):", "    return n * 2", "print(double(4))"], "", "Define first, then call.")]),
]

# ------------------------------------------------------------------ JAVA
lessons += [
L("java", 1, "Hello, Java",
  ["Understand classes and main", "Print with System.out", "End statements with semicolons"],
  "Java programs live inside classes. Execution starts at the main method. System.out.println prints a line of text. Every statement ends with a semicolon and blocks use curly braces.",
  '''public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}''',
  '''System.out.println("Welcome");
System.out.print("No newline");''',
  "Java is case-sensitive: system.out is invalid, it must be System.out.",
  [Q("MCQ", "Where does Java execution begin?", "", ["The first class", "The main method", "The constructor", "The package statement"], "The main method", "The JVM calls public static void main(String[] args)."),
   Q("OUTPUT", "Predict the output.", '''int x = 5;
int y = 10;
System.out.println(x + y);''', [], "15", "x + y adds two ints: 5 + 10 = 15."),
   Q("FILL", "Print Hi and move to a new line.", '''System.out.____("Hi");''', [], "println", "println prints text followed by a line break.")]),
L("java", 2, "Variables and Data Types",
  ["Declare typed variables", "Know int, double, boolean, char, String", "Avoid type mismatches"],
  "Java is statically typed: you must declare a variable's type. Primitive types include int, double, boolean and char. String is a class for text and uses double quotes; char uses single quotes.",
  '''int age = 12;
double price = 9.99;
boolean ready = true;
char grade = 'A';
String name = "Ava";''',
  '''int lives = 3;
lives = lives - 1;
System.out.println(lives);''',
  "int cannot store decimals; use double.",
  [Q("MCQ", "Which type stores true or false?", "", ["int", "boolean", "String", "char"], "boolean", "boolean holds true or false."),
   Q("DEBUG", "Find the problem.", '''int count = "five";''', ["A String cannot be assigned to an int", "Missing semicolon", "int must be capitalized", "count is reserved"], "A String cannot be assigned to an int", "The types do not match."),
   Q("FILL", "Declare a text variable.", '''____ name = "Ava";''', [], "String", "Text values use the String class.")]),
L("java", 3, "Operators",
  ["Use arithmetic operators", "Understand integer division", "Compare values"],
  "Arithmetic operators are + - * / and %. Integer division drops the decimal part: 7 / 2 is 3. Comparison operators return boolean. Logical operators are && (and), || (or) and ! (not). ++ and -- add or subtract one.",
  '''int a = 7 / 2;   // 3
int r = 7 % 2;   // 1
boolean ok = a > 2 && r == 1;''',
  '''int x = 10;
x++;
System.out.println(x);''',
  "Use == for numbers but .equals() to compare String contents.",
  [Q("OUTPUT", "What is printed?", '''System.out.println(7 / 2);''', [], "3", "Both operands are int, so the result is the int 3."),
   Q("MCQ", "How do you compare the contents of two Strings?", "", ["a == b", "a.equals(b)", "a = b", "a.compare(b)"], "a.equals(b)", "== compares references; equals compares text."),
   Q("FILL", "Increase x by one so the output is 5.", '''int x = 4;
x____;
System.out.println(x);''', [], "++", "x++ increments x by 1.")]),
L("java", 4, "Conditional Statements",
  ["Write if / else if / else", "Use boolean conditions", "Avoid = vs == mistakes"],
  "if / else if / else choose a path. The condition must be boolean and wrapped in parentheses. switch handles many fixed values. Use braces to group statements.",
  '''if (score >= 90) {
    System.out.println("A");
} else if (score >= 80) {
    System.out.println("B");
} else {
    System.out.println("Keep going");
}''',
  '''int age = 20;
if (age >= 18) {
    System.out.println("Adult");
}''',
  "if (x = 5) is a compile error; use ==.",
  [Q("MCQ", "Which condition is valid Java?", "", ["if (x = 5)", "if (x == 5)", "if x == 5", "if [x == 5]"], "if (x == 5)", "Conditions need parentheses and a boolean expression."),
   Q("ARRANGE", "Build a valid if statement.", "", ["int x = 5;", "if (x > 3) {", "    System.out.println(\"big\");", "}"], "", "Declare, test, body, close brace."),
   Q("DEBUG", "What is wrong?", '''int x = 5;
if (x > 3)
    System.out.println("big")''', ["Missing semicolon after println", "Missing class", "x must be double", "if needs else"], "Missing semicolon after println", "Each statement must end with ;.")]),
L("java", 5, "Loops",
  ["Use for and while", "Know break and continue", "Avoid off-by-one errors"],
  "for loops are ideal when you know the count: initialization; condition; update. while loops repeat while a condition is true. do-while runs at least once. break exits a loop and continue skips to the next iteration.",
  '''for (int i = 0; i < 3; i++) {
    System.out.println(i);
}

int n = 0;
while (n < 3) {
    n++;
}''',
  '''int sum = 0;
for (int i = 1; i <= 3; i++) {
    sum += i;
}
System.out.println(sum);''',
  "i < 3 starting at 0 runs exactly 3 times.",
  [Q("OUTPUT", "What is printed?", '''int sum = 0;
for (int i = 1; i <= 3; i++) {
    sum += i;
}
System.out.println(sum);''', [], "6", "1 + 2 + 3 = 6."),
   Q("ARRANGE", "Arrange a for loop that prints 0,1,2.", "", ["for (int i = 0; i < 3; i++) {", "    System.out.println(i);", "}"], "", "Header, body, closing brace."),
   Q("FILL", "Make the loop run while i is less than 5.", '''for (int i = 0; i ____ 5; i++) {''', [], "<", "The condition i < 5 is true for 0..4.")]),
L("java", 6, "Methods",
  ["Declare methods", "Return values", "Understand void"],
  "Methods group reusable code. Declare a return type, a name and parameters. void means nothing is returned. A non-void method must return a value on every path. static methods belong to the class.",
  '''static int add(int a, int b) {
    return a + b;
}

int result = add(2, 3);''',
  '''static int square(int n) {
    return n * n;
}''',
  "A method with a non-void return type must return a value on every path.",
  [Q("MCQ", "What does a void method return?", "", ["0", "null", "Nothing", "An empty String"], "Nothing", "void means no value is returned."),
   Q("DEBUG", "What is wrong?", '''static int add(int a, int b) {
    int sum = a + b;
}''', ["The method never returns an int", "add is not allowed", "Parameters need defaults", "static must be removed"], "The method never returns an int", "Add return sum; before the closing brace."),
   Q("ARRANGE", "Arrange the method.", "", ["static int twice(int n) {", "    return n * 2;", "}"], "", "Signature, body, closing brace.")]),
]

# ------------------------------------------------------------------ C++
lessons += [
L("cpp", 1, "Hello, C++",
  ["Include headers", "Write main()", "Print with std::cout"],
  "C++ programs start at main(). #include <iostream> gives access to std::cout, which prints to the console with the << operator. std::endl ends a line. Statements end with semicolons.",
  '''#include <iostream>

int main() {
    std::cout << "Hello, World!" << std::endl;
    return 0;
}''',
  '''std::cout << "Score: " << 10 << std::endl;''',
  "Forgetting #include <iostream> causes a 'cout was not declared' error.",
  [Q("MCQ", "Which header provides std::cout?", "", ["<stdio.h>", "<iostream>", "<string>", "<cmath>"], "<iostream>", "iostream declares the standard input/output streams."),
   Q("OUTPUT", "What is printed?", '''std::cout << 2 + 3;''', [], "5", "+ binds tighter than <<, so 2 + 3 = 5 is printed."),
   Q("FILL", "Complete the output statement.", '''std::____ << "Hi";''', [], "cout", "std::cout is the standard output stream.")]),
L("cpp", 2, "Variables and Data Types",
  ["Declare typed variables", "Use const", "Know common types"],
  "C++ is statically typed. Common types: int, double, bool, char and std::string (from <string>). Declare with a type, then assign. Use const for values that must not change.",
  '''int age = 12;
double price = 9.99;
bool ready = true;
char grade = 'A';
std::string name = "Ava";''',
  '''const int MAX_LIVES = 3;
int lives = MAX_LIVES - 1;''',
  "Uninitialized local variables hold garbage values - always initialize.",
  [Q("MCQ", "Which keyword makes a variable unchangeable?", "", ["static", "const", "final", "fixed"], "const", "const prevents modification after initialization."),
   Q("DEBUG", "Find the problem.", '''int x = 5
std::cout << x;''', ["Missing semicolon after 5", "cout needs endl", "int must be uppercase", "x must be double"], "Missing semicolon after 5", "Statements end with ;."),
   Q("FILL", "Declare a decimal variable.", '''____ price = 9.99;''', [], "double", "double stores floating-point numbers.")]),
L("cpp", 3, "Operators",
  ["Use arithmetic operators", "Understand integer division", "Use compound assignment"],
  "Arithmetic: + - * / %. Dividing two ints gives an int (7 / 2 is 3). Use a double operand for decimals. Compound assignment such as += changes a variable in place. Logical operators are && || !.",
  '''int a = 7 / 2;      // 3
double b = 7 / 2.0; // 3.5
int r = 7 % 2;      // 1''',
  '''int x = 9;
x += 3;
std::cout << x;''',
  "% only works with integers.",
  [Q("OUTPUT", "What is printed?", '''std::cout << 7 / 2;''', [], "3", "Integer division truncates the decimal part."),
   Q("MCQ", "What is 7 / 2.0?", "", ["3", "3.5", "4", "Error"], "3.5", "One operand is double so the result is 3.5."),
   Q("FILL", "Add 5 to x so the output is 15.", '''int x = 10;
x ____ 5;
std::cout << x;''', [], "+=", "x += 5 means x = x + 5.")]),
L("cpp", 4, "Conditional Statements",
  ["Write if / else", "Know truthy values", "Recognise switch fall-through"],
  "if, else if and else select code paths. Conditions go in parentheses. Non-zero numbers count as true. switch compares one value against many cases - remember break or execution falls through.",
  '''if (score >= 90) {
    std::cout << "A";
} else if (score >= 80) {
    std::cout << "B";
} else {
    std::cout << "Keep going";
}''',
  '''int n = 4;
if (n % 2 == 0) {
    std::cout << "even";
}''',
  "A missing break in a switch case causes fall-through.",
  [Q("MCQ", "What does if (0) do?", "", ["Runs the block", "Skips the block", "Compile error", "Runs only the else"], "Skips the block", "0 is false in a condition."),
   Q("ARRANGE", "Build a valid if statement.", "", ["int x = 5;", "if (x > 3) {", "    std::cout << \"big\";", "}"], "", "Declare, test, body, close."),
   Q("DEBUG", "What is wrong?", '''int x = 5;
if (x > 3) {
    std::cout << "big";''', ["The closing brace is missing", "cout must be lowercase", "x must be const", "if needs a colon"], "The closing brace is missing", "Every { needs a matching }.")]),
L("cpp", 5, "Loops",
  ["Use for and while", "Accumulate totals", "Avoid infinite loops"],
  "for loops repeat a counted number of times; while loops repeat while a condition holds. Range-based for loops iterate containers. break and continue control the flow.",
  '''for (int i = 0; i < 3; i++) {
    std::cout << i;
}''',
  '''int sum = 0;
for (int i = 1; i <= 4; i++) {
    sum += i;
}
std::cout << sum;''',
  "An infinite loop happens when the condition never becomes false.",
  [Q("OUTPUT", "What is printed?", '''int sum = 0;
for (int i = 1; i <= 4; i++) {
    sum += i;
}
std::cout << sum;''', [], "10", "1 + 2 + 3 + 4 = 10."),
   Q("ARRANGE", "Arrange a while loop that counts to 3.", "", ["int i = 0;", "while (i < 3) {", "    i++;", "}"], "", "Initialize, loop header, update, close."),
   Q("FILL", "Complete the update step.", '''for (int i = 0; i < 5; ____) {''', [], "i++~++i~i += 1", "i++ increments i after each iteration.")]),
L("cpp", 6, "Functions",
  ["Declare functions", "Return values", "Pass by reference"],
  "Functions are declared with a return type, a name and parameters. Declare or define a function before using it. Pass by value copies the argument; pass by reference (int& x) lets the function change the original.",
  '''int add(int a, int b) {
    return a + b;
}

int main() {
    std::cout << add(2, 3);
}''',
  '''void addOne(int& n) {
    n++;
}''',
  "main() must return int.",
  [Q("MCQ", "What does int& n mean in a parameter list?", "", ["A pointer to n", "A reference to the caller's variable", "A copy of n", "An array"], "A reference to the caller's variable", "& makes n an alias of the argument."),
   Q("DEBUG", "What is wrong?", '''int add(int a, int b) {
    a + b;
}''', ["No return statement", "add is reserved", "Missing semicolon", "Parameters need const"], "No return statement", "The computed value is discarded; use return a + b;"),
   Q("ARRANGE", "Arrange the function.", "", ["int twice(int n) {", "    return n * 2;", "}"], "", "Signature, body, close.")]),
]

# ------------------------------------------------------------------ JAVASCRIPT
lessons += [
L("javascript", 1, "Hello, JavaScript",
  ["Print with console.log", "Write comments", "Know where JS runs"],
  "JavaScript runs in browsers and on servers (Node.js). console.log() prints values to the console. Statements may end with semicolons. Comments use // or /* */.",
  '''console.log("Hello, World!"); // a comment''',
  '''console.log("Welcome");
console.log(2 + 3);''',
  "JavaScript is case-sensitive: Console.log fails.",
  [Q("MCQ", "Which prints to the console?", "", ["print()", "console.log()", "System.out.println()", "echo()"], "console.log()", "console.log writes to the JavaScript console."),
   Q("OUTPUT", "What is printed?", '''console.log("Code" + "Quest");''', [], "CodeQuest", "+ concatenates strings."),
   Q("FILL", "Complete the statement.", '''console.____("Hi");''', [], "log", "console.log prints a value.")]),
L("javascript", 2, "Variables and Data Types",
  ["Use let and const", "Know primitive types", "Avoid var"],
  "Declare variables with let (can change) or const (cannot be reassigned). Avoid var in modern code. Types are dynamic: number, string, boolean, null, undefined and object. typeof shows a value's type.",
  '''let score = 0;
const name = "Ava";
let ready = true;''',
  '''let lives = 3;
lives = lives - 1;
console.log(lives);''',
  "Reassigning a const variable throws a TypeError.",
  [Q("MCQ", "Which keyword declares a constant?", "", ["let", "var", "const", "final"], "const", "const creates a binding that cannot be reassigned."),
   Q("DEBUG", "What is wrong?", '''const x = 1;
x = 2;''', ["A const cannot be reassigned", "x must be a string", "Missing let", "Semicolons are required"], "A const cannot be reassigned", "Use let if the value must change."),
   Q("FILL", "Declare a variable that can be reassigned.", '''____ count = 0;
count = 1;''', [], "let", "let allows reassignment.")]),
L("javascript", 3, "Operators",
  ["Use arithmetic operators", "Prefer ===", "Understand string concatenation"],
  "Arithmetic: + - * / % **. The + operator also joins strings. Use === for strict equality (value and type); == converts types and surprises people. Logical operators: && || !.",
  '''let a = 7 / 2;          // 3.5
let r = 7 % 2;          // 1
let same = 5 === "5";   // false''',
  '''console.log("5" + 2);
console.log("5" - 2);''',
  "Prefer === over == to avoid type-coercion bugs.",
  [Q("OUTPUT", "What is printed?", '''console.log(7 / 2);''', [], "3.5", "JavaScript numbers are floating point; 7 / 2 is 3.5."),
   Q("MCQ", "What does \"5\" + 2 produce?", "", ["7", "52", "NaN", "Error"], "52", "With a string operand, + concatenates."),
   Q("FILL", "Use strict equality so the result is false.", '''console.log(5 ____ "5");''', [], "===", "=== does not convert types, so 5 and \"5\" differ.")]),
L("javascript", 4, "Conditional Statements",
  ["Use if / else", "Know falsy values", "Use the ternary operator"],
  "if / else if / else choose branches. Falsy values are false, 0, \"\", null, undefined and NaN. The ternary operator condition ? a : b is a compact if/else expression. switch compares one value with many cases.",
  '''if (score >= 90) {
  console.log("A");
} else if (score >= 80) {
  console.log("B");
} else {
  console.log("Keep going");
}''',
  '''const age = 20;
console.log(age >= 18 ? "Adult" : "Minor");''',
  "An empty array [] is truthy even though it has no items.",
  [Q("MCQ", "Which value is falsy?", "", ["'false'", "[]", "0", "{}"], "0", "0 is falsy; non-empty strings, arrays and objects are truthy."),
   Q("ARRANGE", "Build a valid if statement.", "", ["const x = 5;", "if (x > 3) {", "  console.log(\"big\");", "}"], "", "Declare, test, body, close."),
   Q("DEBUG", "What is wrong?", '''let x = 5;
if (x = 3) {
  console.log("three");
}''', ["= assigns instead of comparing; use ===", "console.log is misspelled", "let must be const", "Braces are not allowed"], "= assigns instead of comparing; use ===", "A single = assigns; it does not compare.")]),
L("javascript", 5, "Loops",
  ["Use for and while", "Iterate arrays with for...of", "Accumulate values"],
  "for loops repeat a counted number of times; while loops repeat while a condition is true. for...of iterates the values of an array. forEach is a popular alternative.",
  '''for (let i = 0; i < 3; i++) {
  console.log(i);
}

for (const n of [1, 2, 3]) {
  console.log(n);
}''',
  '''let sum = 0;
for (let i = 1; i <= 4; i++) {
  sum += i;
}
console.log(sum);''',
  "Use let in the loop header so each iteration gets its own i.",
  [Q("OUTPUT", "What is printed?", '''let sum = 0;
for (let i = 1; i <= 4; i++) {
  sum += i;
}
console.log(sum);''', [], "10", "1 + 2 + 3 + 4 = 10."),
   Q("ARRANGE", "Arrange a while loop.", "", ["let i = 0;", "while (i < 3) {", "  i++;", "}"], "", "Initialize, header, update, close."),
   Q("FILL", "Iterate over the values of the array.", '''for (const n ____ [1, 2, 3]) {''', [], "of", "for...of gives each value; for...in gives indexes.")]),
L("javascript", 6, "Functions",
  ["Declare functions", "Use arrow functions", "Return values"],
  "Functions can be declared with the function keyword or as arrow functions. Parameters receive arguments and return sends a value back. Functions are values: you can store them in variables and pass them around.",
  '''function add(a, b) {
  return a + b;
}

const mul = (a, b) => a * b;''',
  '''const square = (n) => n * n;
console.log(square(4));''',
  "A function without return gives back undefined.",
  [Q("MCQ", "What does a function without return give back?", "", ["0", "null", "undefined", "an empty string"], "undefined", "Missing return yields undefined."),
   Q("DEBUG", "What is wrong?", '''function add(a, b) {
  a + b;
}
console.log(add(1, 2));''', ["Nothing is returned, so it prints undefined", "add is reserved", "Arrow syntax is required", "Parameters need types"], "Nothing is returned, so it prints undefined", "Use return a + b;"),
   Q("ARRANGE", "Arrange the function.", "", ["function twice(n) {", "  return n * 2;", "}"], "", "Signature, body, close.")]),
]

# sanity checks
for l in lessons:
    for q in l["questions"]:
        if q["type"] in ("MCQ", "DEBUG"):
            assert q["answer"] in q["options"], (l["id"], q["prompt"])
            assert len(q["options"]) == 4
        if q["type"] == "ARRANGE":
            assert len(q["options"]) >= 3
        if q["type"] in ("OUTPUT", "FILL"):
            assert q["answer"]

out = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "curriculum.json")
with open(out, "w", encoding="utf-8") as f:
    json.dump({"lessons": lessons}, f, indent=1, ensure_ascii=False)
print("lessons:", len(lessons), "questions:", sum(len(l["questions"]) for l in lessons))
